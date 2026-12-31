package com.sluv.api.config

import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import com.sluv.api.common.log.RestControllerLogAop
import org.aspectj.lang.JoinPoint
import org.aspectj.lang.reflect.MethodSignature
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import org.slf4j.LoggerFactory
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

class ControllerLogContractTest {
    private val logger = LoggerFactory.getLogger(RestControllerLogAop::class.java) as Logger
    private lateinit var appender: ListAppender<ILoggingEvent>

    @BeforeEach
    fun collect() {
        appender = ListAppender()
        appender.start()
        logger.addAppender(appender)
    }

    @AfterEach
    fun clean() {
        logger.detachAppender(appender)
        appender.stop()
        RequestContextHolder.resetRequestAttributes()
    }

    @Test
    fun logsNullArgumentWithoutRequestContext() {
        // given
        val point = point(arrayOf("name", "count"), arrayOf("coat", null))
        // when
        RestControllerLogAop().beforeParameterLog(point)
        // then
        assertEquals(listOf("====== Requested URL: Unknown ======",
            "Request Data [name: name, type: String, value: coat]",
            "Request Data [name: count, type: null, value: null]"), messages())
    }

    @Test
    fun logsRequestAndResponseForEmptyParameters() {
        // given
        val request = MockHttpServletRequest("GET", "/app/example")
        RequestContextHolder.setRequestAttributes(ServletRequestAttributes(request))
        val point = point(emptyArray(), emptyArray())
        // when
        val aspect = RestControllerLogAop()
        aspect.beforeParameterLog(point)
        aspect.afterReturnLog(point, "ok")
        // then
        assertEquals(listOf("====== Requested URL: GET - /app/example ======", "Request Data: null",
            "Requested URL: GET - /app/example", "Return: type = String, Value = ok"), messages())
    }

    @Test
    fun keepsNullReturnFailureAfterRequestLog() {
        // given
        val aspect = RestControllerLogAop()
        // when
        val error = assertThrows(NullPointerException::class.java) { aspect.afterReturnLog(null, null) }
        // then
        assertNotNull(error)
        assertEquals(listOf("====== Requested URL: Unknown ======"), messages())
    }

    private fun point(names: Array<String>, args: Array<Any?>): JoinPoint {
        val point = mock(JoinPoint::class.java)
        val signature = mock(MethodSignature::class.java)
        `when`(point.signature).thenReturn(signature)
        `when`(signature.parameterNames).thenReturn(names)
        `when`(point.args).thenReturn(args)

        return point
    }

    private fun messages(): List<String> {
        return appender.list.map { it.formattedMessage }
    }
}
