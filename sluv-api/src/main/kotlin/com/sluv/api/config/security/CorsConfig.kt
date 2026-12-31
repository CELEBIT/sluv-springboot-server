package com.sluv.api.config.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
class CorsConfig {
    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", allowedPolicy())

        return source
    }

    private fun allowedPolicy(): CorsConfiguration {
        val configuration = CorsConfiguration()
        configuration.allowedOrigins = listOf(
            "https://www.sluv.co.kr", "http://localhost:3000", "https://sluv-server.co.kr", "https://dev.sluv.co.kr"
        )
        configuration.addAllowedHeader("Authorization")
        configuration.addAllowedHeader("Content-Type")
        configuration.addAllowedMethod("*")
        configuration.allowCredentials = true
        configuration.maxAge = 3600L

        return configuration
    }
}
