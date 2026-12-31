package com.sluv.api.common.contract

import com.sluv.api.common.exception.GlobalExceptionHandler
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ErrorEnvelopeContractTest {
    @Test
    fun errorsKeepExisting500And5000() {
        // given
        val handler = GlobalExceptionHandler()
        // when
        val response = handler.runtimeException(IllegalStateException("bad"))
        // then
        assertEquals(500, response.statusCode.value())
        assertEquals(5000, response.body?.code)
        assertEquals(false, response.body?.isSuccess)
    }
}
