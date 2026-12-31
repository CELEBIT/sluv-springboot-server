package com.sluv.api.domain.admin.dto

import com.sluv.api.admin.dto.request.AdminRequest
import com.sluv.api.admin.dto.request.AdminUserTokenRequest
import com.sluv.api.admin.dto.response.AdminResponse
import com.sluv.api.admin.dto.response.AdminUserTokenResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class AdminDtoJsonTest {
    private val mapper = JsonMapper.builder().addModule(KotlinModule.Builder().build()).build()

    @ParameterizedTest(name = "{0}: JSON 필드·값·null")
    @MethodSource("serializationExamples")
    fun writesJson(name: String, sample: Any, expectedJson: String, empty: Any, expectedEmptyJson: String) {
        // given: 도메인 DTO와 명시적인 HTTP JSON 기대값
        val expected = mapper.readTree(expectedJson)
        val expectedEmpty = mapper.readTree(expectedEmptyJson)
        // when
        val actual = mapper.readTree(mapper.writeValueAsString(sample))
        val actualEmpty = mapper.readTree(mapper.writeValueAsString(empty))
        // then
        assertEquals(expected, actual, "$name JSON")
        assertEquals(expectedEmpty, actualEmpty, "$name null JSON")
    }

    @ParameterizedTest(name = "{0}: 요청 값·누락·명시적 null")
    @MethodSource("requestExamples")
    fun readsRequestJson(name: String, expected: Any, json: String, empty: Any, emptyJson: String) {
        // given: 값이 있는 입력, 필드가 누락된 입력, 명시적 null 입력
        val type = expected.javaClass
        // when
        val actual = mapper.readValue(json, type)
        val missing = mapper.readValue("{}", type)
        val explicitNull = mapper.readValue(emptyJson, type)
        // then
        assertEquals(expected, actual, "$name request values")
        assertEquals(empty, missing, "$name missing optional fields")
        assertEquals(empty, explicitNull, "$name explicit null fields")
    }

    companion object {
        private val requestCases = listOf(
            Arguments.of(
                "AdminRequest",
                AdminRequest(email = "email-value", password = "password-value"),
                """{"email":"email-value","password":"password-value"}""",
                AdminRequest(null, null),
                """{"email":null,"password":null}""",
            ),
            Arguments.of(
                "AdminUserTokenRequest",
                AdminUserTokenRequest(email = "email-value", password = "password-value", userId = 17L),
                """{"email":"email-value","password":"password-value","userId":17}""",
                AdminUserTokenRequest(null, null, null),
                """{"email":null,"password":null,"userId":null}""",
            ),
        )

        private val responseCases = listOf(
            Arguments.of(
                "AdminResponse",
                AdminResponse(email = "email-value", encodesPassword = "encodesPassword-value"),
                """{"email":"email-value","encodesPassword":"encodesPassword-value"}""",
                AdminResponse(null, null),
                """{"email":null,"encodesPassword":null}""",
            ),
            Arguments.of(
                "AdminUserTokenResponse",
                AdminUserTokenResponse(token = "token-value"),
                """{"token":"token-value"}""",
                AdminUserTokenResponse(null),
                """{"token":null}""",
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = requestCases + responseCases

        @JvmStatic
        fun requestExamples(): List<Arguments> = requestCases
    }
}
