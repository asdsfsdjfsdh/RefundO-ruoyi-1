package com.refund.framework.config;

import com.refund.framework.interceptor.SqlInjectionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 安全拦截器配置
 */
@Configuration
public class SecurityInterceptorConfig implements WebMvcConfigurer {

    @Autowired
    private SqlInjectionInterceptor sqlInjectionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 添加SQL注入拦截器
        registry.addInterceptor(sqlInjectionInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                    "/swagger-ui.html",
                    "/swagger-resources/**",
                    "/webjars/**",
                    "/v2/api-docs",
                    "/druid/**",
                    "/favicon.ico",
                    "/error"
                );
    }
}
