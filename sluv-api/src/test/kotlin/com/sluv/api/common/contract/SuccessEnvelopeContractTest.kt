package com.sluv.api.common.contract

import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import tools.jackson.databind.ObjectMapper

class SuccessEnvelopeContractTest {
    private val mapper = ObjectMapper()

    @Test
    fun successHasStableEnvelope() {
        // given
        val response = SuccessResponse.create()
        // when
        val json = mapper.writeValueAsString(response)
        // then
        assertEquals("""{"isSuccess":true,"code":1000,"message":"요청성공."}""", json)
    }

    @Test
    fun successDataIncludesNullResult() {
        // given
        val response = SuccessDataResponse.from<Any>(null)
        // when
        val json = mapper.writeValueAsString(response)
        // then
        assertEquals("""{"isSuccess":true,"code":1000,"message":"요청성공.","result":null}""", json)
    }
}
