package com.fruitsales.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类
 * 配置静态资源映射，使上传的文件可以通过URL访问
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 文件上传存储路径 */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 添加静态资源处理器
     * 将 /uploads/** 路径映射到实际的文件存储目录
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath);
    }
}
