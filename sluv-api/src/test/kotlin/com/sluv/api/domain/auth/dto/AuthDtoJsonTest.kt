package com.sluv.api.domain.auth.dto

import com.sluv.api.auth.dto.request.AuthRequest
import com.sluv.api.auth.dto.request.AutoLoginRequest
import com.sluv.api.auth.dto.response.AuthResponse
import com.sluv.api.auth.dto.response.AutoLoginResponse
import com.sluv.domain.user.enums.UserStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class AuthDtoJsonTest {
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
                "AuthRequest",
                AuthRequest(accessToken = "accessToken-value", snsType = "snsType-value", fcm = "fcm-value"),
                """{"accessToken":"accessToken-value","fcm":"fcm-value","snsType":"snsType-value"}""",
                AuthRequest(null, null, null),
                """{"accessToken":null,"fcm":null,"snsType":null}""",
            ),
            Arguments.of(
                "AutoLoginRequest",
                AutoLoginRequest(fcm = "fcm-value"),
                """{"fcm":"fcm-value"}""",
                AutoLoginRequest(null),
                """{"fcm":null}""",
            ),
        )

        private val responseCases = listOf(
            Arguments.of(
                "AuthResponse",
                AuthResponse(token = "token-value", userStatus = UserStatus.ACTIVE),
                """{"token":"token-value","userStatus":"ACTIVE"}""",
                AuthResponse(null, null),
                """{"token":null,"userStatus":null}""",
            ),
            Arguments.of(
                "AutoLoginResponse",
                AutoLoginResponse(userStatus = UserStatus.ACTIVE, fcm = "fcm-value"),
                """{"userStatus":"ACTIVE","fcm":"fcm-value"}""",
                AutoLoginResponse(null, null),
                """{"userStatus":null,"fcm":null}""",
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = requestCases + responseCases

        @JvmStatic
        fun requestExamples(): List<Arguments> = requestCases
    }
}
