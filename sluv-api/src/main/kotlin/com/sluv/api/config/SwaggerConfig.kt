package com.sluv.api.config

import com.sluv.common.annotation.CurrentUserId
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.servers.Server
import org.springdoc.core.customizers.GlobalOperationCustomizer
import org.springdoc.core.models.GroupedOpenApi
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SwaggerConfig {
    @Bean
    fun api(): OpenAPI {
        val info = Info().version("v1.0.0").title("Sluv").description("Sluv Swagger")
        val schemeName = "AccessToken"
        val requirement = SecurityRequirement().addList(schemeName)
        val components = Components().addSecuritySchemes(schemeName, bearerScheme(schemeName))

        return OpenAPI().info(info).addServersItem(Server().url("/"))
            .addSecurityItem(requirement).components(components)
    }

    private fun bearerScheme(name: String): SecurityScheme {
        return SecurityScheme().name(name).type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
    }

    @Bean
    fun customize(): GlobalOperationCustomizer {
        return GlobalOperationCustomizer { operation, handler ->
            val parameters = handler.methodParameters
            parameters.asSequence().filter { it.hasParameterAnnotation(CurrentUserId::class.java) }
                .forEach { operation.parameters.removeAt(it.parameterIndex) }
            operation
        }
    }

    @Bean
    fun allGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("All").pathsToMatch("/**").build()
    }

    @Bean
    fun appGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("App").pathsToMatch("/app/**").build()
    }

    @Bean
    fun authGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("Auth").pathsToMatch("/app/auth/**").build()
    }

    @Bean
    fun brandGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("Brand").pathsToMatch("/app/brand/**").build()
    }

    @Bean
    fun celebGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("Celeb").pathsToMatch("/app/celeb/**").build()
    }

    @Bean
    fun closetGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("Closet").pathsToMatch("/app/closet/**").build()
    }

    @Bean
    fun commentGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("Comment").pathsToMatch("/app/comment/**").build()
    }

    @Bean
    fun itemGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("Item").pathsToMatch("/app/item/**").build()
    }

    @Bean
    fun questionGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("Question").pathsToMatch("/app/question/**").build()
    }

    @Bean
    fun searchGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("Search").pathsToMatch("/app/search/**").build()
    }

    @Bean
    fun userGroup(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("User").pathsToMatch("/app/user/**").build()
    }

    @Bean
    fun s3Group(): GroupedOpenApi {
        return GroupedOpenApi.builder().group("S3").pathsToMatch("/app/s3/**").build()
    }
}
