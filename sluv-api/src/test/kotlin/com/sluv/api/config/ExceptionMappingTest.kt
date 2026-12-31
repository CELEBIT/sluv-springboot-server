package com.sluv.api.config

import com.sluv.api.common.exception.GlobalExceptionHandler
import com.sluv.common.exception.ErrorCode
import com.sluv.domain.notice.exception.NoticeNotFoundException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.mock.http.MockHttpInputMessage

class ExceptionMappingTest {
    private val handler = GlobalExceptionHandler()

    @Test
    fun preservesApplicationError() {
        // given
        val error = NoticeNotFoundException()
        // when
        val response = handler.applicationException(error)
        // then
        assertEquals(400, response.statusCode.value())
        assertEquals(2024, response.body?.code)
    }

    @Test
    fun preservesUnreadableBodyError() {
        // given
        val error = HttpMessageNotReadableException("bad", MockHttpInputMessage(byteArrayOf()))
        // when
        val response = handler.handleMethodArgumentTypeMismatch(error)
        // then
        assertEquals(400, response.statusCode.value())
        assertEquals(ErrorCode.ENUM_ERROR.code, response.body?.code)
    }

    @Test
    fun preservesDatabaseError() {
        // given
        val error = DataIntegrityViolationException("bad")
        // when
        val response = handler.dataAccessException(error)
        // then
        assertEquals(400, response.statusCode.value())
        assertEquals(ErrorCode.DB_ACCESS_ERROR.code, response.body?.code)
    }

    @Test
    fun preservesCheckedError() {
        // given
        val error = Exception("bad")
        // when
        val response = handler.handleException(error)
        // then
        assertEquals(500, response.statusCode.value())
        assertEquals(5000, response.body?.code)
    }
}
