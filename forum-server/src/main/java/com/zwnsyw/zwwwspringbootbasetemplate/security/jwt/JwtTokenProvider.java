package com.zwnsyw.zwwwspringbootbasetemplate.security.jwt;

import com.zwnsyw.zwwwspringbootbasetemplate.config.AppProperties;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.BusinessException;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * JWT Token 工具类
 *
 * ==================== 功能说明 ====================
 *
 * 负责 JWT Token 的：
 * 1. 生成 Access Token（generateAccessToken）
 * 2. 生成 Refresh Token（generateRefreshToken）
 * 3. 验证 Token（validateToken）
 * 4. 解析 Token（getClaimsFromToken）
 * 5. 提取用户信息（getUserIdFromToken、isTokenExpired）
 *
 * ==================== Token 结构 ====================
 *
 * JWT 格式：header.payload.signature
 *
 * Access Token Payload 示例：
 * {
 *   "sub": "1001",                    // userId
 *   "account": "admin",               // userAccount
 *   "name": "管理员",                  // userName
 *   "avatar": "http://...",          // userAvatar
 *   "roles": ["admin"],              // 角色列表
 *   "permissions": ["user:add", ...],// 权限列表
 *   "iat": 1701779400,               // 签发时间（秒）
 *   "exp": 1701783000                // 过期时间（秒）= iat + 3600
 * }
 *
 * Refresh Token Payload 示例：
 * {
 *   "sub": "1001",
 *   "type": "refresh",
 *   "iat": 1701779400,
 *   "exp": 1709382600                // 7天后过期
 * }
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final AppProperties appProperties;

    // ==================== 生成 Token ====================

    /**
     * 生成 Access Token
     *
     * 特点：
     * - 包含完整的用户信息（角色、权限）
     * - 过期时间较短（默认 1 小时）
     * - 用于访问受保护资源
     *
     * @param user 登录用户信息
     * @return Access Token 字符串
     */
    public String generateAccessToken(LoginUserVO user) {
        if (user == null || user.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户信息不能为空");
        }

        long expirationMs = appProperties.getJwt().getExpirationMs();

        Map<String, Object> claims = new HashMap<>();
        claims.put("account", user.getUserAccount());
        claims.put("name", user.getUserName());
        claims.put("avatar", user.getUserAvatar());
        claims.put("roles", user.getRoles() != null ? new ArrayList<>(user.getRoles()) : new ArrayList<>());
        claims.put("permissions", user.getPermissions() != null ? new ArrayList<>(user.getPermissions()) : new ArrayList<>());
        claims.put("type", "access");

        return createToken(claims, String.valueOf(user.getId()), expirationMs);
    }

    /**
     * 生成 Refresh Token
     *
     * 特点：
     * - 包含最少信息（仅用户 ID）
     * - 过期时间较长（默认 7 天）
     * - 用于刷新 Access Token
     *
     * @param user 登录用户信息
     * @return Refresh Token 字符串
     */
    public String generateRefreshToken(LoginUserVO user) {
        if (user == null || user.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户信息不能为空");
        }
        long refreshExpirationMs = appProperties.getJwt().getRefreshExpirationMs();

        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");
        claims.put("jti", java.util.UUID.randomUUID().toString());

        return createToken(claims, String.valueOf(user.getId()), refreshExpirationMs);
    }

    // ==================== 验证 Token ====================

    /**
     * 验证 Token 有效性
     *
     * 检查项目：
     * 1. 签名是否有效
     * 2. Token 是否已过期
     * 3. Token 格式是否正确
     *
     * @param token Token 字符串
     * @return true Token 有效，false Token 无效或已过期
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSecretKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (SecurityException e) {
            log.warn("JWT signature validation failed: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT format is invalid: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.warn("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT token is empty: {}", e.getMessage());
        } catch (Exception e) {
            log.warn("JWT token validation error: {}", e.getMessage());
        }
        return false;
    }

    // ==================== 解析 Token ====================

    /**
     * 从 Token 中提取所有声明（Claims）
     *
     * @param token Token 字符串
     * @return Claims 对象（包含所有声明信息）
     * @throws JwtException Token 无效或解析失败时抛出
     */
    public Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从 Token 中提取 userId
     *
     * @param token Token 字符串
     * @return userId，提取失败返回 null
     */
    public Long getUserIdFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            String subject = claims.getSubject();
            return Long.valueOf(subject);
        } catch (Exception e) {
            log.warn("Failed to extract userId from token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取 Token 的签发时间
     *
     * @param token Token 字符串
     * @return 签发时间
     */
    public Date getIssuedAtFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.getIssuedAt();
        } catch (Exception e) {
            log.warn("Failed to extract issued at from token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取 Token 的过期时间
     *
     * @param token Token 字符串
     * @return 过期时间
     */
    public Date getExpirationFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.getExpiration();
        } catch (Exception e) {
            log.warn("Failed to extract expiration from token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取 Token 的剩余有效期（秒）
     *
     * 用途：将 Token 加入黑名单时使用此值作为 TTL
     *
     * @param token Token 字符串
     * @return 剩余秒数，-1 表示已过期或无法获取
     */
    public long getTokenRemainingSeconds(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            Date expiration = claims.getExpiration();
            long remainingMs = expiration.getTime() - System.currentTimeMillis();
            return remainingMs > 0 ? remainingMs / 1000 : -1;
        } catch (Exception e) {
            log.warn("Failed to get remaining seconds from token: {}", e.getMessage());
            return -1;
        }
    }

    /**
     * 检查 Token 是否已过期
     *
     * @param token Token 字符串
     * @return true 已过期，false 未过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        } catch (Exception e) {
            log.warn("Failed to check token expiration: {}", e.getMessage());
            return true;
        }
    }

    /**
     * 检查 Token 是否即将过期（5 分钟内）
     *
     * 用途：前端可根据此判断是否需要刷新 Token
     *
     * @param token Token 字符串
     * @return true 即将过期，false 仍然有效
     */
    public boolean isTokenAboutToExpire(String token) {
        long remainingSeconds = getTokenRemainingSeconds(token);
        return remainingSeconds >= 0 && remainingSeconds < 300;  // 5 分钟
    }

    // ==================== 内部方法 ====================

    /**
     * 创建 Token
     *
     * @param claims 声明信息
     * @param subject Token 主体（通常是 userId）
     * @param expirationMs 过期时间（毫秒）
     * @return Token 字符串
     */
    private String createToken(Map<String, Object> claims, String subject, long expirationMs) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        String token = Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();

        log.debug("Token created: subject={}, expiresIn={}ms", subject, expirationMs);

        return token;
    }

    /**
     * 获取签名密钥
     *
     * 密钥要求：
     * - 长度 ≥ 32 位（256 bit）
     * - 使用 HMAC256 算法
     *
     * @return SecretKey 用于签名和验证
     * @throws BusinessException 密钥不满足要求时抛出
     */
    private SecretKey getSecretKey() {
        String secret = appProperties.getJwt().getSecret();

        if (secret == null || secret.isEmpty()) {
            throw new BusinessException(ErrorCode.USER_INVALID_TOKEN,
                    "JWT 密钥未配置");
        }

        if (secret.length() < 32) {
            throw new BusinessException(ErrorCode.USER_INVALID_TOKEN,
                    "JWT 密钥长度必须至少 32 位，当前: " + secret.length());
        }

        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
