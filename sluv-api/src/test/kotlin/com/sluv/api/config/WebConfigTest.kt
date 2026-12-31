package com.sluv.api.config

import com.sluv.api.auth.utils.AuthUserIdArgumentResolver
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.springframework.web.method.support.HandlerMethodArgumentResolver

class WebConfigTest {
    @Test
    fun appendsCurrentUserResolver() {
        // given
        val resolver = mock(AuthUserIdArgumentResolver::class.java)
        val config = WebConfig(resolver)
        val resolvers = mutableListOf<HandlerMethodArgumentResolver>()
        // when
        config.addArgumentResolvers(resolvers)
        // then
        assertEquals(1, resolvers.size)
        assertSame(resolver, resolvers[0])
    }
}
