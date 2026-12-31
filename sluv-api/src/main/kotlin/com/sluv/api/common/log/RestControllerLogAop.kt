package com.sluv.api.common.log

import org.aspectj.lang.JoinPoint
import org.aspectj.lang.annotation.AfterReturning
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Before
import org.aspectj.lang.annotation.Pointcut
import org.aspectj.lang.reflect.MethodSignature
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

@Aspect
@Component
class RestControllerLogAop {
    @Pointcut("execution(* com.sluv.api.*.controller..*.*(..))")
    private fun cut() {
    }

    @Before("cut()")
    fun beforeParameterLog(joinPoint: JoinPoint) {
        logRequestUrl("====== Requested URL: {} - {} ======")
        val signature = joinPoint.signature as MethodSignature
        val names = signature.parameterNames
        val args = joinPoint.args

        logParameters(names, args)
    }

    private fun logParameters(parameterNames: Array<String>?, args: Array<Any?>) {
        if (args.isEmpty()) {
            log.info("Request Data: null")
            return
        }

        val names = parameterNames ?: throw NullPointerException()
        for (index in names.indices) {
            val name = names[index]
            val parameter = args[index]
            val type = parameter?.javaClass?.simpleName ?: "null"
            log.info("Request Data [name: {}, type: {}, value: {}]", name, type, parameter)
        }
    }

    @AfterReturning(value = "cut()", returning = "returnObj")
    fun afterReturnLog(joinPoint: JoinPoint?, returnObj: Any?) {
        logRequestUrl("Requested URL: {} - {}")
        val response = returnObj ?: throw NullPointerException()
        log.info("Return: type = {}, Value = {}", response.javaClass.simpleName, response)
    }

    private fun logRequestUrl(format: String) {
        val attributes = RequestContextHolder.getRequestAttributes() as ServletRequestAttributes?
        if (attributes != null) {
            val request = attributes.request
            log.info(format, request.method, request.requestURI)
            return
        }

        log.info("====== Requested URL: Unknown ======")
    }

    companion object {
        private val log = LoggerFactory.getLogger(RestControllerLogAop::class.java)
    }
}
