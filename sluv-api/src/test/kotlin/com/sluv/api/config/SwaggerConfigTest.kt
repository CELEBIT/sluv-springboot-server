package com.sluv.api.config

import io.swagger.v3.oas.models.Operation
import io.swagger.v3.oas.models.parameters.Parameter
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springdoc.core.models.GroupedOpenApi
import org.springframework.web.method.HandlerMethod

class SwaggerConfigTest {
    private val config = SwaggerConfig()

    @Test
    fun apiMetadataAndBearerScheme() {
        // given
        val schemeName = "AccessToken"
        // when
        val api = config.api()
        // then
        assertEquals("Sluv", api.info.title)
        assertEquals("v1.0.0", api.info.version)
        assertEquals("/", api.servers[0].url)
        assertEquals("bearer", api.components.securitySchemes[schemeName]?.scheme)
        assertTrue(api.security[0].containsKey(schemeName))
    }

    @ParameterizedTest
    @CsvSource("allGroup,All,/**", "appGroup,App,/app/**", "authGroup,Auth,/app/auth/**", "brandGroup,Brand,/app/brand/**",
        "celebGroup,Celeb,/app/celeb/**", "closetGroup,Closet,/app/closet/**", "commentGroup,Comment,/app/comment/**",
        "itemGroup,Item,/app/item/**", "questionGroup,Question,/app/question/**", "searchGroup,Search,/app/search/**",
        "userGroup,User,/app/user/**", "s3Group,S3,/app/s3/**")
    fun groupPaths(methodName: String, groupName: String, path: String) {
        // given
        val method = SwaggerConfig::class.java.getMethod(methodName)
        // when
        val group = method.invoke(config) as GroupedOpenApi
        // then
        assertEquals(groupName, group.group)
        assertEquals(listOf(path), group.pathsToMatch)
    }

    @Test
    fun hidesCurrentUserParameter() {
        // given
        val method = SwaggerHandlerFixture::class.java.getMethod("call", Long::class.javaObjectType, String::class.java)
        val handler = HandlerMethod(SwaggerHandlerFixture(), method)
        val parameters = mutableListOf(Parameter().name("userId"), Parameter().name("query"))
        val operation = Operation().parameters(parameters)
        // when
        val result = config.customize().customize(operation, handler)
        // then
        assertSame(operation, result)
        assertEquals(1, result.parameters.size)
        assertEquals("query", result.parameters[0].name)
    }
}
