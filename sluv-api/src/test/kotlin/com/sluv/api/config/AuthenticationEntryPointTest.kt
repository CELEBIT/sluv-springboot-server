package com.sluv.api.config

import com.sluv.api.config.security.filter.CustomAuthenticationEntryPoint
import com.sluv.common.jwt.exception.NoAuthorizationTokenException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.authentication.BadCredentialsException

class AuthenticationEntryPointTest {
    @Test
    fun missingHeaderThrowsExistingTokenError() {
        // given
        val request = MockHttpServletRequest()
        val entry = CustomAuthenticationEntryPoint()
        // when
        val error = assertThrows(NoAuthorizationTokenException::class.java) {
            entry.commence(request, MockHttpServletResponse(), BadCredentialsException("test"))
        }
        // then
        assertEquals(4000, error.errorCode)
    }

    @Test
    fun existingHeaderKeepsLegacyNoOp() {
        // given
        val request = MockHttpServletRequest()
        request.addHeader("Authorization", "Bearer invalid")
        val response = MockHttpServletResponse()
        // when
        assertDoesNotThrow { CustomAuthenticationEntryPoint().commence(request, response, BadCredentialsException("test")) }
        // then
        assertEquals(200, response.status)
    }
}
