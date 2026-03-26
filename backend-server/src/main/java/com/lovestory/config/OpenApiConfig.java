package com.lovestory.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
/**
 * OpenAPI 文档配置。
 *
 * 用于定义 Swagger 页面展示的项目标题、简介与版本号。
 */
public class OpenApiConfig {

    /**
     * 注册 OpenAPI 基础信息。
     *
     * @return OpenAPI 配置对象
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("Love Story API")
                .description("Love Story 2.0 接口文档")
                .version("v2.0.0"));
    }
}
