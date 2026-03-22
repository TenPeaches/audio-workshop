package com.audio.workshop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    /**
     * 跨域配置
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") //对所有路径开启跨域配置
                .allowedOriginPatterns("*") //允许所有来源的请求
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") //允许所有HTTP方法
                .allowedHeaders("*") //允许所有请求头
                .allowCredentials(true) //允许携带凭证
                .maxAge(3600); //最大缓存时间，单位秒
    }
}
