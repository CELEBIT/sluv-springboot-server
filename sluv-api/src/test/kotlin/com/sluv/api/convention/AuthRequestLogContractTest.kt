package com.sluv.api.convention

import com.sluv.api.auth.dto.request.AuthRequest
import com.sluv.api.auth.dto.request.AutoLoginRequest
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class AuthRequestLogContractTest {
    private val mapper = JsonMapper.builder().addModule(KotlinModule.Builder().build()).build()

    @Test
    fun socialCredentialsAreNotIncludedInRequestText() {
        // given
        val json = """{"accessToken":"test-access-token","snsType":"KAKAO","fcm":"test-fcm-token"}"""
        val request = mapper.readValue(json, AuthRequest::class.java)

        // when
        val text = request.toString()

        // then
        assertFalse(text.contains("test-access-token"))
        assertFalse(text.contains("test-fcm-token"))
    }

    @Test
    fun autoLoginTokenIsNotIncludedInRequestText() {
        // given
        val request = mapper.readValue("""{"fcm":"test-fcm-token"}""", AutoLoginRequest::class.java)

        // when
        val text = request.toString()

        // then
        assertFalse(text.contains("test-fcm-token"))
    }
}
