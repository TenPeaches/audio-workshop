package com.audio.workshop.config;

import com.audio.workshop.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 拦截器配置类
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {
    
    @Autowired
    private AuthInterceptor authInterceptor;
    
    // 应用启动时就会调用该方法，注册认证拦截器
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor) // 注册认证拦截器
                .addPathPatterns("/**") // 拦截所有路径
                .excludePathPatterns( //排除不需要拦截的路径
                        "/api/user/register",
                        "/api/user/login",
                        "/error",
                        "/favicon.ico"
                );
    }
}
