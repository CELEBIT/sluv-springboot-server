package com.sluv.api.config.security.filter

import com.sluv.api.auth.security.MemberDetails
import com.sluv.common.constant.ConstantData.ACCESS_TOKEN_HEADER
import com.sluv.common.constant.ConstantData.TOKEN_TYPER
import com.sluv.common.jwt.JwtProvider
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import java.io.IOException
import java.util.regex.Pattern
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.filter.OncePerRequestFilter

class JwtAuthenticationFilter(
    private val jwtProvider: JwtProvider
) : OncePerRequestFilter() {
    @Throws(ServletException::class, IOException::class)
    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
        val token = resolveToken(request)
        if (token != null && jwtProvider.validateToken(token)) {
            val authentication = getAuthentication(token)
            SecurityContextHolder.getContext().authentication = authentication
        }

        chain.doFilter(request, response)
    }

    private fun resolveToken(request: HttpServletRequest): String? {
        return request.getHeader(ACCESS_TOKEN_HEADER)
    }

    private fun getAuthentication(header: String): Authentication {
        val token = Pattern.compile(TOKEN_TYPER + " ").split(header)[1]
        val userId = jwtProvider.getUserId(token)
        val details = MemberDetails(userId)

        return UsernamePasswordAuthenticationToken(details, header, details.authorities)
    }
}
