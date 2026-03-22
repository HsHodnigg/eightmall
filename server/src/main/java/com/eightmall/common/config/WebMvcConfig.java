package com.eightmall.common.config;

import com.eightmall.common.security.AdminAuthInterceptor;
import com.eightmall.common.security.AppAuthInterceptor;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
/**
 * Web MVC 基础配置。
 *
 * 当前负责注册用户端/管理端鉴权拦截器，以及上传目录的静态资源映射。
 */
public class WebMvcConfig implements WebMvcConfigurer {

    private final AppAuthInterceptor appAuthInterceptor;
    private final AdminAuthInterceptor adminAuthInterceptor;
    private final EightMallUploadProperties uploadProperties;

    public WebMvcConfig(
            AppAuthInterceptor appAuthInterceptor,
            AdminAuthInterceptor adminAuthInterceptor,
            EightMallUploadProperties uploadProperties
    ) {
        this.appAuthInterceptor = appAuthInterceptor;
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.uploadProperties = uploadProperties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(appAuthInterceptor).addPathPatterns("/api/app/**");
        registry.addInterceptor(adminAuthInterceptor).addPathPatterns("/api/admin/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get(uploadProperties.getDir()).toAbsolutePath().normalize();
        registry.addResourceHandler(uploadProperties.getPublicPath() + "/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
