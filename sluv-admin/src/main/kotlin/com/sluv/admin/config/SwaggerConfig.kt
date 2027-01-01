package com.sluv.admin.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springdoc.core.models.GroupedOpenApi
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SwaggerConfig {
    @Bean
    fun api(): OpenAPI {
        val info = Info().version("v1.0.0").title("Sluv Back-Office").description("Sluv Back-Office Swagger")
        val jwtSchemeName = "AccessToken"
        val requirement = SecurityRequirement().addList(jwtSchemeName)
        val scheme = SecurityScheme().name(jwtSchemeName).type(SecurityScheme.Type.HTTP)
            .scheme("bearer").bearerFormat("JWT")
        val components = Components().addSecuritySchemes(jwtSchemeName, scheme)
        return OpenAPI().info(info).addSecurityItem(requirement).components(components)
    }

    @Bean
    fun allGroup(): GroupedOpenApi = GroupedOpenApi.builder().group("All").pathsToMatch("/**").build()
}
