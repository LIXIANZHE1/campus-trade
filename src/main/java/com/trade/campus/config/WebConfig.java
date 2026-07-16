package com.trade.campus.config;

import com.trade.campus.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置 —— 注册拦截器
 *
 * addPathPatterns("/api/**")    → 所有 /api/ 开头的接口都需要登录
 * excludePathPatterns(...)      → 但这些接口不需要登录（白名单）
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/api/**")           // 拦截所有 /api/ 请求
                .excludePathPatterns(                  // 白名单：不需要登录的接口
                        "/api/user/register",          // 注册
                        "/api/user/login",             // 登录
                        "/api/product/list",           // 浏览商品
                        "/api/product/search",         // 搜索商品
                        "/hello",                      // 测试接口
                        "/doc.html",                   // Knife4j 文档
                        "/v3/**",                      // OpenAPI 接口
                        "/webjars/**"                  // Knife4j 静态资源
                );
    }
}
