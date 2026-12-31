package com.sluv.api.config

import com.sluv.api.config.security.filter.ExceptionHandlerFilter
import com.sluv.common.jwt.exception.NoAuthorizationTokenException
import jakarta.servlet.FilterChain
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import tools.jackson.databind.ObjectMapper

class ExceptionHandlerFilterTest {
    @Test
    fun serializesTokenError() {
        // given
        val response = MockHttpServletResponse()
        val chain = FilterChain { _, _ -> throw NoAuthorizationTokenException() }
        // when
        ExceptionHandlerFilter().doFilter(MockHttpServletRequest(), response, chain)
        // then
        val json = ObjectMapper().readTree(response.contentAsString)
        assertEquals(401, response.status)
        assertEquals("application/json;charset=utf-8", response.contentType)
        assertEquals(4000, json.get("code").asInt())
        assertFalse(json.get("isSuccess").asBoolean())
    }

    @Test
    fun propagatesOtherFailures() {
        // given
        val error = IllegalStateException("test failure")
        val chain = FilterChain { _, _ -> throw error }
        // when
        val actual = assertThrows(IllegalStateException::class.java) {
            ExceptionHandlerFilter().doFilter(MockHttpServletRequest(), MockHttpServletResponse(), chain)
        }
        // then
        assertSame(error, actual)
    }

    @Test
    fun passesThroughNormally() {
        // given
        val request = MockHttpServletRequest()
        val response = MockHttpServletResponse()
        val chain = mock(FilterChain::class.java)
        // when
        ExceptionHandlerFilter().doFilter(request, response, chain)
        // then
        verify(chain).doFilter(request, response)
    }
}
