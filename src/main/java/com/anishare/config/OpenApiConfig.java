package com.anishare.config;


import com.anishare.util.ApiScan;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;


import java.util.List;

@Configuration
@SecurityScheme(
        name = "BearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "使用 JWT Bearer Token 授权"
)
public class OpenApiConfig {
    /*
    @Bean
    public OpenAPI baseOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addResponses("BadRequest", new ApiResponse().description("请求参数校验失败"))
                        .addResponses("Unauthorized", new ApiResponse().description("未授权访问"))
                        .addResponses("ServerError", new ApiResponse().description("服务器内部错误")));
    }

    @Bean
    public OpenApiCustomizer globalResponsesOpenApiCustomizer() {
        return openApi -> openApi.getPaths().values().forEach(pathItem -> {
            pathItem.readOperations().forEach(op -> {
                ApiResponses rs = op.getResponses();
                rs.addApiResponse("400", rs.get("BadRequest"));
                rs.addApiResponse("401", rs.get("Unauthorized"));
                rs.addApiResponse("500", rs.get("ServerError"));
            });
        });
    }
*/




    @Bean
    public OpenApiCustomizer globalResponseCustomiser() {
        return openApi -> openApi.getPaths().forEach((path, pathItem) -> {
            pathItem.readOperations().forEach(op -> {
                boolean skip = false;
                String operationId = op.getOperationId();
                // 通过反射查找对应方法是否有@NoAuth注解
                List<Class<?>> controllerClasses = null;
                try {
                    controllerClasses = ApiScan.getClasses("com.anishare.controller");
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                for (Class<?> controller : controllerClasses) {
                    for (java.lang.reflect.Method method : controller.getDeclaredMethods()) {
                        if (method.getName().equals(operationId)
                                && method.isAnnotationPresent(NoAutoApi.class)) {
                            skip = true;
                            break;
                        }
                    }
                    if (skip) break;
                }
                if (skip) return;

                // 添加通用请求头参数
                if (op.getParameters() == null) {
                    op.setParameters(new java.util.ArrayList<>());
                }



                io.swagger.v3.oas.models.parameters.Parameter myheadParam = new io.swagger.v3.oas.models.parameters.Parameter()
                        .name("Authorization")
                        .in("header")
                        .description("测试用令牌")
                        .required(false)
                        .schema(new StringSchema()
                        .example("eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwidXNlcm5hbWUiOiJhZG1pbiIsInJvbGUiOiJST0xFX0FETUlOIiwiZXhwIjoxNzU3Mjk3NTE0fQ.wOy7xY1NdF-vA422Ahic1O0lQTEzufss0hz06kFGYLY"));
                op.addParametersItem(myheadParam);


                ApiResponses rs = op.getResponses();

                Schema<?> unauthorizedSchema = new Schema<>()
                        .type("object")
                        .addProperties("code", new IntegerSchema().description("业务状态码").example(401))
                        .addProperties("message", new StringSchema().description("提示消息").example("未授权"))
                        .addProperties("data", new ObjectSchema().description("无数据").example(null));

                Schema<?> errorSchema = new Schema<>()
                        .type("object")
                        .addProperties("code", new IntegerSchema().description("业务状态码").example(500))
                        .addProperties("message", new StringSchema().description("提示消息").example("系统内部错误"))
                        .addProperties("data", new ObjectSchema().description("无数据").example(null));

                rs.addApiResponse("401", new ApiResponse()
                        .description("未授权")
                        .content(new Content().addMediaType("application/json",
                                new MediaType().schema(unauthorizedSchema)
                        ))
                );
                rs.addApiResponse("500", new ApiResponse()
                        .description("系统内部错误")
                        .content(new Content().addMediaType("application/json",
                                new MediaType().schema(errorSchema)
                        ))
                );
            });
        });
    }






    public Info getApiInfo() {
        return new Info()
                .title("AniShare API")
                .version("1.0.0")
                .description("AniShare 是一个开源的二次元资源分享平台.");
    }
}

