package com.sluv.admin.session

import com.sluv.admin.config.security.SpringSecurityConfig
import org.junit.jupiter.api.Test
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.mock.web.MockHttpSession
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest
@ContextConfiguration(classes = [SessionController::class, SpringSecurityConfig::class])
class SessionControllerTest {
    @field:Autowired private lateinit var mvc: MockMvc
    @field:MockitoBean private lateinit var users: UserDetailsService

    @Test
    fun anonymousApiReceivesJsonInsteadOfLoginHtml() {
        // given: 인증되지 않은 JSON 요청
        // when
        val result = mvc.perform(get("/backoffice/session").accept("application/json"))
        // then
        result.andExpect(status().isUnauthorized()).andExpect(jsonPath("$.isSuccess").value(false))
    }

    @Test
    fun legacyPageStillRedirectsToLogin() {
        // given: 인증되지 않은 페이지 요청
        // when
        val result = mvc.perform(get("/admin/home"))
        // then
        result.andExpect(status().is3xxRedirection())
    }

    @Test
    @WithMockUser(username = "operator@sluv.co.kr")
    fun authenticatedSessionReturnsIdentity() {
        // given: 인증된 운영자
        // when
        val result = mvc.perform(get("/backoffice/session").accept("application/json"))
        // then
        result.andExpect(status().isOk()).andExpect(jsonPath("$.email").value("operator@sluv.co.kr"))
            .andExpect(jsonPath("$.searchEnabled").doesNotExist())
    }

    @Test
    fun jsonLoginSucceedsWithoutRedirectAndCreatesUsableSession() {
        // given
        stubUser()
        // when
        val result = mvc.perform(post("/admin/login-process").accept("application/json")
            .param("email", "admin@sluv.co.kr").param("password", "secret"))
        // then
        val response = result.andExpect(status().isOk()).andExpect(jsonPath("$.isSuccess").value(true)).andReturn()
        mvc.perform(get("/backoffice/session").session(response.request.getSession() as MockHttpSession))
            .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("admin@sluv.co.kr"))
    }

    @Test
    fun jsonBadCredentialsReturnsUnauthorized() {
        // given
        stubUser()
        // when
        val result = mvc.perform(post("/admin/login-process").accept("application/json")
            .param("email", "admin@sluv.co.kr").param("password", "wrong"))
        // then
        result.andExpect(status().isUnauthorized()).andExpect(jsonPath("$.isSuccess").value(false))
    }

    @Test
    @WithMockUser
    fun jsonLogoutDoesNotRedirect() {
        // given: 인증된 사용자
        // when
        val result = mvc.perform(post("/admin/logout-process").accept("application/json"))
        // then
        result.andExpect(status().isOk()).andExpect(jsonPath("$.isSuccess").value(true))
    }

    private fun stubUser() {
        val user = User.withUsername("admin@sluv.co.kr").password(BCryptPasswordEncoder().encode("secret"))
            .authorities("USER").build()
        whenever(users.loadUserByUsername("admin@sluv.co.kr")).thenReturn(user)
    }
}
