package com.sluv.admin.config.security

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint
import org.springframework.security.web.util.matcher.RequestMatcher

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
class SpringSecurityConfig {
    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http.authorizeHttpRequests { it.requestMatchers("/admin/login").permitAll().anyRequest().authenticated() }
        configureExceptions(http)
        http.csrf { it.disable() }.cors(Customizer.withDefaults())
        configureLogin(http)
        configureLogout(http)
        http.httpBasic { it.disable() }
        return http.build()
    }

    private fun configureExceptions(http: HttpSecurity) {
        http.exceptionHandling { exceptions ->
            exceptions.defaultAuthenticationEntryPointFor({ _, response, _ ->
                response.status = 401
                writeJson(response, """{"isSuccess":false,"message":"로그인이 필요합니다."}""")
            }, RequestMatcher { isJsonRequest(it) })
                .defaultAuthenticationEntryPointFor(LoginUrlAuthenticationEntryPoint("/admin/login")) { true }
        }
    }

    private fun configureLogin(http: HttpSecurity) {
        http.formLogin { login ->
            login.loginPage("/admin/login").defaultSuccessUrl("/admin/home", true)
                .failureUrl("/admin/login?error=true").usernameParameter("email").passwordParameter("password")
                .loginProcessingUrl("/admin/login-process")
                .successHandler { request, response, _ -> loginSuccess(request, response) }
                .failureHandler { request, response, _ -> loginFailure(request, response) }
        }
    }

    private fun configureLogout(http: HttpSecurity) {
        http.logout { logout ->
            logout.logoutUrl("/admin/logout-process").logoutSuccessHandler { request, response, _ ->
                logoutSuccess(request, response)
            }
        }
    }

    private fun loginSuccess(request: HttpServletRequest, response: HttpServletResponse) {
        if (isJsonRequest(request)) {
            writeJson(response, """{"isSuccess":true}""")
            return
        }
        response.sendRedirect(request.contextPath + "/admin/home")
    }

    private fun loginFailure(request: HttpServletRequest, response: HttpServletResponse) {
        if (isJsonRequest(request)) {
            response.status = 401
            writeJson(response, """{"isSuccess":false,"message":"이메일 또는 비밀번호를 확인해주세요."}""")
            return
        }
        response.sendRedirect(request.contextPath + "/admin/login?error=true")
    }

    private fun logoutSuccess(request: HttpServletRequest, response: HttpServletResponse) {
        if (isJsonRequest(request)) {
            writeJson(response, """{"isSuccess":true}""")
            return
        }
        response.sendRedirect(request.contextPath + "/admin/login?logout")
    }

    private fun isJsonRequest(request: HttpServletRequest): Boolean {
        if (request.requestURI.startsWith("/backoffice/")) return true
        return request.getHeader("Accept")?.contains("application/json") == true
    }

    private fun writeJson(response: HttpServletResponse, json: String) {
        response.contentType = "application/json;charset=UTF-8"
        response.writer.write(json)
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()
}
