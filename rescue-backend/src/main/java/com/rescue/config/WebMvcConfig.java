package com.rescue.config;

import com.rescue.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * WebMVC配置类
 * 配置静态资源映射（文件上传访问路径）和登录拦截器
 *
 * @author rescue
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 文件上传保存路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    @Resource
    private LoginInterceptor loginInterceptor;

    /**
     * 配置静态资源映射
     * 将 /api/file/ 路径映射到D盘上传目录
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/api/file/**")
                .addResourceLocations("file:" + uploadPath);
    }

    /**
     * 配置拦截器
     * 排除登录、注册、文件访问等不需要鉴权的接口
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/file/**",
                        "/api/notice/published",
                        "/api/animal/latest",
                        "/api/animal/list",
                        "/api/animal/*",
                        "/api/help/latest",
                        "/api/help/list",
                        "/api/donation/public",
                        "/api/category/list",
                        "/api/category/all"
                );
    }
}
