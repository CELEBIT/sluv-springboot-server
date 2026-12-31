package com.sluv.api.config

import com.sluv.api.config.security.filter.JwtAuthenticationFilter
import com.sluv.common.jwt.JwtProvider
import jakarta.servlet.FilterChain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails

class JwtAuthenticationFilterTest {
    private val provider = mock(JwtProvider::class.java)
    private val chain = mock(FilterChain::class.java)
    private val filter = JwtAuthenticationFilter(provider)

    @AfterEach
    fun clearContext() {
        SecurityContextHolder.clearContext()
    }

    @Test
    fun authenticatesValidatedHeader() {
        // given
        val request = request("Bearer access")
        val response = MockHttpServletResponse()
        `when`(provider.validateToken("Bearer access")).thenReturn(true)
        `when`(provider.getUserId("access")).thenReturn(7L)
        // when
        filter.doFilter(request, response, chain)
        // then
        val authentication = SecurityContextHolder.getContext().authentication ?: fail("authentication missing")
        assertTrue(authentication.isAuthenticated)
        assertEquals("7", (authentication.principal as UserDetails).username)
        verify(chain).doFilter(request, response)
    }

    @Test
    fun missingHeaderPassesWithoutAuthentication() {
        // given
        val request = request(null)
        val response = MockHttpServletResponse()
        // when
        filter.doFilter(request, response, chain)
        // then
        assertNull(SecurityContextHolder.getContext().authentication)
        verifyNoInteractions(provider)
        verify(chain).doFilter(request, response)
    }

    @Test
    fun invalidHeaderPassesWithoutAuthentication() {
        // given
        val request = request("Bearer invalid")
        val response = MockHttpServletResponse()
        `when`(provider.validateToken("Bearer invalid")).thenReturn(false)
        // when
        filter.doFilter(request, response, chain)
        // then
        assertNull(SecurityContextHolder.getContext().authentication)
        verify(chain).doFilter(request, response)
    }

    @Test
    fun malformedValidatedHeaderKeepsSplitFailure() {
        // given
        val request = request("malformed")
        `when`(provider.validateToken("malformed")).thenReturn(true)
        // when
        val error = assertThrows(ArrayIndexOutOfBoundsException::class.java) {
            filter.doFilter(request, MockHttpServletResponse(), chain)
        }
        // then
        assertNotNull(error)
        verifyNoInteractions(chain)
    }

    private fun request(header: String?): MockHttpServletRequest {
        val request = MockHttpServletRequest()
        if (header != null) {
            request.addHeader("Authorization", header)
        }

        return request
    }
}
