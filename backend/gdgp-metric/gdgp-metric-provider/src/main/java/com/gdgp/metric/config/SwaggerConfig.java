package com.gdgp.metric.config;

import com.github.xiaoymin.knife4j.spring.annotations.EnableKnife4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.*;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.service.contexts.SecurityContext;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.ArrayList;
import java.util.List;

/**
 * Swagger API文档配置
 * 访问地址: http://localhost:${SERVER_PORT:21050}/doc.html
 * 生产环境请使用实际服务器地址
 */
@Configuration
@EnableSwagger2
@EnableKnife4j
public class SwaggerConfig {

    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.gdgp.metric.controller"))
                .paths(PathSelectors.any())
                .build()
                .securitySchemes(securitySchemes())
                .securityContexts(securityContexts());
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("PRS指标定义系统 API文档")
                .description("PRS指标定义系统 RESTful API接口文档\n\n" +
                        "系统简介：\n" +
                        "- 基础指标（L0）：从事实表直接聚合计算\n" +
                        "- 复合指标（L1+）：基于其他指标组合计算\n" +
                        "- 维度管理：支持时间、机构、客户等多维度分析\n" +
                        "- SQL自动生成：根据指标定义自动生成查询SQL\n\n" +
                        "架构说明（2026-03-10重构）：\n" +
                        "- Controller层：使用DTO接收请求，返回VO响应，统一Result包装\n" +
                        "- Service层：继承BaseService自动填充字段，消除代码重复\n" +
                        "- 数据传输：Entity（数据库）→ DTO（传输）→ VO（视图）三层分离\n\n" +
                        "响应格式：\n" +
                        "code=0（成功）、code=-1（业务错误）、code=500（服务器错误）\n\n" +
                        "版本：2.0.0（重构版本）")
                .contact(new Contact("PRS开发团队", "", ""))
                .version("2.0.0")
                .build();
    }

    /**
     * 设置认证方式（暂未启用，预留）
     */
    private List<SecurityScheme> securitySchemes() {
        List<SecurityScheme> securitySchemes = new ArrayList<>();
        // API Key认证
        securitySchemes.add(new ApiKey("Authorization", "Authorization", "header"));
        return securitySchemes;
    }

    /**
     * 设置需要认证的接口（暂未启用，预留）
     */
    private List<SecurityContext> securityContexts() {
        List<SecurityContext> securityContexts = new ArrayList<>();
        securityContexts.add(SecurityContext.builder()
                .securityReferences(defaultAuth())
                .forPaths(PathSelectors.regex("^(?!auth).*$"))
                .build());
        return securityContexts;
    }

    private List<SecurityReference> defaultAuth() {
        AuthorizationScope authorizationScope = new AuthorizationScope("global", "accessEverything");
        AuthorizationScope[] authorizationScopes = new AuthorizationScope[1];
        authorizationScopes[0] = authorizationScope;
        List<SecurityReference> securityReferences = new ArrayList<>();
        securityReferences.add(new SecurityReference("Authorization", authorizationScopes));
        return securityReferences;
    }
}
