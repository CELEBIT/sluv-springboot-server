package com.sluv.admin.common.exception

import com.sluv.admin.common.response.ErrorResponse
import com.sluv.common.exception.ApplicationException
import com.sluv.common.exception.ErrorCode
import org.slf4j.LoggerFactory
import org.springframework.dao.DataAccessException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(ApplicationException::class)
    fun applicationException(exception: ApplicationException): ResponseEntity<ErrorResponse> {
        logApplicationError(exception)
        val status = HttpStatus.valueOf(exception.httpStatusCode.code)
        val response = ErrorResponse(exception.errorCode, exception.message)

        return ResponseEntity.status(status).body(response)
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleMethodArgumentTypeMismatch(exception: HttpMessageNotReadableException): ResponseEntity<ErrorResponse> {
        logError("HttpMessageNotReadableException", exception)
        val response = ErrorResponse(ErrorCode.ENUM_ERROR)

        return ResponseEntity.badRequest().body(response)
    }

    @ExceptionHandler(RuntimeException::class)
    fun runtimeException(exception: RuntimeException): ResponseEntity<ErrorResponse> {
        logError("RuntimeException", exception)
        val response = ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR)

        return ResponseEntity.internalServerError().body(response)
    }

    @ExceptionHandler(DataAccessException::class)
    fun dataAccessException(exception: DataAccessException): ResponseEntity<ErrorResponse> {
        logError("DataAccessException", exception)
        val response = ErrorResponse(ErrorCode.DB_ACCESS_ERROR)

        return ResponseEntity.badRequest().body(response)
    }

    @ExceptionHandler(Exception::class)
    fun handleException(exception: Exception): ResponseEntity<ErrorResponse> {
        logError("Exception", exception)
        val response = ErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR)

        return ResponseEntity.internalServerError().body(response)
    }

    private fun logError(type: String, exception: Exception) {
        log.error(LOG_FORMAT, type, exception.javaClass.simpleName, exception.message, exception.stackTrace)
    }

    private fun logApplicationError(exception: ApplicationException) {
        log.error(LOG_CODE_FORMAT, "ApplicationException", exception.javaClass.simpleName,
            exception.errorCode, exception.message, exception.stackTrace)
    }

    companion object {
        private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
        private const val LOG_FORMAT = "Error: {}, Class : {}, Message : {}, Stack : {}"
        private const val LOG_CODE_FORMAT = "Error: {}, Class : {}, Code : {}, Message : {}, Stack : {}"
    }
}
