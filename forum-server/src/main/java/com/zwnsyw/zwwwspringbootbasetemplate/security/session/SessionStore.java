package com.zwnsyw.zwwwspringbootbasetemplate.security.session;

import com.zwnsyw.zwwwspringbootbasetemplate.model.vo.LoginUserVO;

/**
 * Session 存储接口
 * <p>
 * 抽象 Session 的存储逻辑，支持多种实现：
 * - 内存存储（开发环境）
 * - Redis 存储（生产环境）
 * - 未来可扩展：数据库、MongoDB 等
 * </p>
 *
 * ==================== 设计思想 ====================
 *
 * 1. 接口抽象：不关心具体存储方式
 * 2. 策略模式：运行时根据配置选择实现
 * 3. 可扩展：新增存储方式只需实现此接口
 *
 * ==================== 使用示例 ====================
 *
 * @Autowired
 * private SessionStore sessionStore;
 *
 * // 创建 Session
 * String sessionId = sessionStore.createSession(loginUserVO);
 *
 * // 获取 Session
 * LoginUserVO user = sessionStore.getSession(sessionId);
 *
 * // 删除 Session
 * sessionStore.removeSession(sessionId);
 */
public interface SessionStore {

    /**
     * 创建 Session
     *
     * @param user 登录用户信息
     * @return 生成的 Session ID
     */
    String createSession(LoginUserVO user);

    /**
     * 获取 Session 中的用户信息
     * <p>
     * 如果启用了滑动窗口，每次获取都会刷新过期时间
     * </p>
     *
     * @param sessionId Session ID
     * @return 用户信息，不存在或已过期返回 null
     */
    LoginUserVO getSession(String sessionId);

    /**
     * 更新 Session 中的用户信息
     * <p>
     * 用于用户信息变更后同步更新 Session
     * </p>
     *
     * @param sessionId Session ID
     * @param user      新的用户信息
     * @return true 更新成功，false Session 不存在
     */
    boolean updateSession(String sessionId, LoginUserVO user);

    /**
     * 删除 Session
     *
     * @param sessionId Session ID
     */
    void removeSession(String sessionId);

    /**
     * 检查 Session 是否存在且有效
     *
     * @param sessionId Session ID
     * @return true 存在且有效，false 不存在或已过期
     */
    boolean existsSession(String sessionId);

    /**
     * 获取 Session 剩余生存时间（秒）
     *
     * @param sessionId Session ID
     * @return 剩余秒数，-1 表示不存在，-2 表示永不过期
     */
    long getSessionTTL(String sessionId);

    /**
     * 刷新 Session 过期时间
     * <p>
     * 手动刷新，用于"保持登录"等场景
     * </p>
     *
     * @param sessionId Session ID
     * @return true 刷新成功，false Session 不存在
     */
    boolean refreshSession(String sessionId);

    /**
     * 删除用户的所有 Session（用于强制下线）
     *
     * @param userId 用户 ID
     * @return 删除的 Session 数量
     */
    int removeAllSessionsByUserId(Long userId);
}