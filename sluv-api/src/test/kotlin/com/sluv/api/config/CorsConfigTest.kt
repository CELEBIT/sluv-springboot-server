package com.sluv.api.config

import com.sluv.api.config.security.CorsConfig
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.web.cors.CorsConfiguration

class CorsConfigTest {
    @Test
    fun retainsAllowedOriginHeadersAndCredentials() {
        // given
        val config = configuration()
        // when
        val origin = config.checkOrigin("http://localhost:3000")
        // then
        assertEquals("http://localhost:3000", origin)
        assertEquals(listOf("Authorization", "Content-Type"), config.allowedHeaders)
        assertEquals(listOf("*"), config.allowedMethods)
        assertEquals(true, config.allowCredentials)
        assertEquals(3600L, config.maxAge)
    }

    @Test
    fun rejectsUnlistedOrigin() {
        // given
        val config = configuration()
        // when
        val origin = config.checkOrigin("https://unlisted.example.test")
        // then
        assertNull(origin)
    }

    private fun configuration(): CorsConfiguration {
        val request = MockHttpServletRequest("GET", "/app/brand/search")

        return CorsConfig().corsConfigurationSource().getCorsConfiguration(request) ?: fail("CORS policy missing")
    }
}
