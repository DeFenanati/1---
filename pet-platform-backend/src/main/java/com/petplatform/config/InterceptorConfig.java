package com.petplatform.config;

import com.petplatform.interceptor.AdminInterceptor;
import com.petplatform.interceptor.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 拦截器注册配置
 */
@Configuration
@RequiredArgsConstructor
public class InterceptorConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 认证拦截器 - 拦截需要登录的接口
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/service/list",
                        "/api/service/categories",
                        "/api/service/{id}",
                        "/api/product/list",
                        "/api/product/{id}",
                        "/api/adoption/list",
                        "/api/adoption/{id}",
                        "/api/community/post/list",
                        "/api/community/post/{id}",
                        "/api/community/post/{id}/comments",
                        "/api/review/target",
                        "/api/file/uploads/**"
                );

        // 管理员拦截器 - 拦截管理后台接口
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/api/admin/**");
    }
}
