package com.zwnsyw.zwwwspringbootbasetemplate.security.config;

import com.zwnsyw.zwwwspringbootbasetemplate.security.interceptor.AuthorizationInterceptor;
import com.zwnsyw.zwwwspringbootbasetemplate.security.interceptor.SessionRefreshInterceptor;
import com.zwnsyw.zwwwspringbootbasetemplate.security.jwt.JwtTokenFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 安全配置 - 注册 Filter 和 Interceptor
 *
 * ==================== 执行顺序 ====================
 *
 * 1. JwtTokenFilter（order=0）         ← 最先执行，提取 JWT Token
 * 2. SessionRefreshInterceptor(order=0) ← 刷新 Session
 * 3. AuthorizationInterceptor(order=1)  ← 权限检查
 * 4. Controller 业务逻辑
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig implements WebMvcConfigurer {

    private final AuthorizationInterceptor authorizationInterceptor;
    private final SessionRefreshInterceptor sessionRefreshInterceptor;
    private final JwtTokenFilter jwtTokenFilter;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Session 刷新拦截器
        // 每次请求刷新 Session 过期时间，实现滑动窗口
        registry.addInterceptor(sessionRefreshInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/static/**", "/favicon.ico",
                        "/doc.html", "/swagger-resources/**", "/webjars/**", "/v3/api-docs/**",
                        "/health", "/error"
                )
                .order(0);

        // 权限验证拦截器
        registry.addInterceptor(authorizationInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/static/**", "/favicon.ico",
                        "/doc.html", "/swagger-resources/**", "/webjars/**", "/v3/api-docs/**",
                        "/health", "/error"
                )
                .order(1);
    }

    /**
     * 注册 JWT Token Filter
     * 在所有拦截器之前执行
     */
    @Bean
    public FilterRegistrationBean<JwtTokenFilter> jwtTokenFilterRegistration(JwtTokenFilter jwtTokenFilter) {
        FilterRegistrationBean<JwtTokenFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(jwtTokenFilter);
        registration.addUrlPatterns("/*");
        registration.setOrder(0);  // 最高优先级
        registration.setName("jwtTokenFilter");
        return registration;
    }
}