package com.sluv.api.common.contract

import com.sluv.api.common.response.ErrorResponse
import com.sluv.common.exception.ErrorCode
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import tools.jackson.databind.ObjectMapper

class ErrorResponseContractTest {
    private val mapper = ObjectMapper()

    @Test
    fun writesStableErrorEnvelopeWithoutKotlinModule() {
        // given
        val response = ErrorResponse(4000, "message")
        // when
        val json = mapper.writeValueAsString(response)
        // then
        assertEquals("""{"isSuccess":false,"code":4000,"message":"message"}""", json)
    }

    @Test
    fun usesErrorCodeValues() {
        // given
        val error = ErrorCode.INTERNAL_SERVER_ERROR
        // when
        val response = ErrorResponse(error)
        // then
        assertEquals(false, response.isSuccess)
        assertEquals(5000, response.code)
        assertEquals(error.message, response.message)
    }

    @Test
    fun keepsEmptyConstructorValues() {
        // given
        val response = ErrorResponse()
        // when
        val json = mapper.writeValueAsString(response)
        // then
        assertEquals("""{"isSuccess":null,"code":0,"message":null}""", json)
    }

    @Test
    fun includesNullMessage() {
        // given
        val response = ErrorResponse(42, null)
        // when
        val json = mapper.writeValueAsString(response)
        // then
        assertEquals("""{"isSuccess":false,"code":42,"message":null}""", json)
    }
}
