package com.zwnsyw.zwwwspringbootbasetemplate.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Knife4j / OpenAPI 3.0 接口文档配置
 * <p>
 * 访问地址：http://localhost:8080/api/doc.html
 * </p>
 * <p>
 * 基于 Knife4j 4.4.0 (OpenAPI 3.0)
 * 特点：
 * - 无需 Springfox 依赖
 * - 自动扫描所有 @RestController 接口
 * - 支持 @Tag、@Operation 等 OpenAPI 3.0 注解
 * - 生产环境通过 knife4j.enable=false 禁用
 * </p>
 *
 * @author zwww
 */
@Configuration
@Profile({"dev", "test"}) // 仅在开发和测试环境启用
public class Knife4jConfig {

    /**
     * 配置 OpenAPI 3.0 文档信息
     * <p>
     * 注意：Knife4j OpenAPI 3.0 会自动扫描所有 Controller
     * 无需手动配置 Docket 或路径选择器
     * </p>
     *
     * @return OpenAPI 文档对象
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // ==================== 基本信息 ====================
                .info(new Info()
                        .title("项目接口文档")
                        .version("1.0.0")
                        .description("RESTful API 接口说明文档")
                        // 联系人信息
                        .contact(new Contact()
                                .name("zwww")
                                .url("https://zwnsyw.top")
                                .email("2446796988@qq.com"))
                        // 许可证信息
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://www.apache.org/licenses/LICENSE-2.0")))

                // ==================== JWT 安全认证配置 ====================
                .addSecurityItem(new SecurityRequirement().addList("Bearer Token"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("Bearer Token",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT Token")));
    }

    // ==================== 配置说明 ====================

    /**
     * 在 Controller 中使用注解：
     *
     * @RestController
     * @RequestMapping("/api/users")
     * @Tag(name = "用户管理", description = "用户相关接口")
     * public class UserController {
     *
     *     @GetMapping("/{id}")
     *     @Operation(summary = "获取用户", description = "根据ID获取用户详情")
     *     @Parameter(name = "id", description = "用户ID", required = true)
     *     @ApiResponse(responseCode = "200", description = "成功")
     *     public UserDTO getUser(@PathVariable Long id) {
     *         return new UserDTO();
     *     }
     *
     *     @PostMapping
     *     @Operation(summary = "创建用户")
     *     public UserDTO createUser(@RequestBody UserDTO user) {
     *         return user;
     *     }
     * }
     *
     * @Schema 用于 DTO 字段：
     *
     * public class UserDTO {
     *     @Schema(description = "用户ID", example = "1")
     *     private Long id;
     *
     *     @Schema(description = "用户名", example = "张三")
     *     private String name;
     *
     *     @Schema(description = "邮箱", example = "test@example.com")
     *     private String email;
     * }
     */
}