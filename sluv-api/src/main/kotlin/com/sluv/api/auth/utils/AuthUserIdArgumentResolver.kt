package com.sluv.api.auth.utils

import com.sluv.api.auth.utils.AuthUserIdArgumentResolver
import com.sluv.api.auth.utils.AuthUserIdArgumentResolver.Companion
import com.sluv.common.annotation.CurrentUserId
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.core.MethodParameter
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer

@Component
class AuthUserIdArgumentResolver() : HandlerMethodArgumentResolver {
    override fun supportsParameter(parameter: MethodParameter): Boolean {
        return parameter.hasParameterAnnotation(CurrentUserId::class.java) && parameter.parameterType
            .equals(Long::class.javaObjectType)
    }

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?
    ): Any? {
        val authentication = SecurityContextHolder.getContext().getAuthentication()
        if (authentication != null && !authentication.name.equals("anonymousUser")) {
            val userId = java.lang.Long.parseLong(authentication.name)
            Companion.log.info("== User Id : {} ==", userId)
            return userId
        }
        return null
    }

    companion object {
        private val log: Logger =
            LoggerFactory.getLogger(AuthUserIdArgumentResolver::class.java)

    }
}
