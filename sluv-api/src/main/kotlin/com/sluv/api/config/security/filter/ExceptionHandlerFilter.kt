package com.sluv.api.config.security.filter

import com.sluv.api.common.response.ErrorResponse
import com.sluv.common.jwt.exception.TokenException
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import java.io.IOException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.filter.OncePerRequestFilter
import tools.jackson.databind.ObjectMapper

class ExceptionHandlerFilter : OncePerRequestFilter() {
    private val objectMapper = ObjectMapper()

    @Throws(ServletException::class, IOException::class)
    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
        try {
            chain.doFilter(request, response)
        } catch (error: TokenException) {
            val status = HttpStatus.valueOf(error.httpStatusCode.code)
            setErrorResponse(response, error.message, error.errorCode, status)
        }
    }

    private fun setErrorResponse(response: HttpServletResponse, message: String?, code: Int, status: HttpStatus) {
        log.error("Code : {}, Message : {}", code, message)
        val errorResponse = ErrorResponse(code, message)
        val json = objectMapper.writeValueAsString(errorResponse)

        response.status = status.value()
        response.contentType = "application/json"
        response.characterEncoding = "utf-8"
        response.writer.write(json)
    }

    companion object {
        private val log = LoggerFactory.getLogger(ExceptionHandlerFilter::class.java)
    }
}
