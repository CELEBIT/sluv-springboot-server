package com.sluv.admin.management

import com.sluv.admin.config.security.SpringSecurityConfig
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.HttpStatus
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.server.ResponseStatusException

@WebMvcTest
@ContextConfiguration(classes = [ManagementController::class, SpringSecurityConfig::class])
class ManagementControllerTest {
    @field:Autowired private lateinit var mvc: MockMvc
    @field:MockitoBean private lateinit var service: ManagementService
    @field:MockitoBean private lateinit var users: UserDetailsService

    @Test
    fun anonymousCannotReadOrEditRecords() {
        // given: 비인증 조회/수정 요청
        // when
        val read = mvc.perform(get("/backoffice/manage/item/1"))
        val edit = mvc.perform(patch("/backoffice/manage/member/1").contentType("application/json")
            .content("""{"version":"v1","fields":{"nickname":"test"}}"""))
        // then
        read.andExpect(status().isUnauthorized())
        edit.andExpect(status().isUnauthorized())
        verifyNoInteractions(service)
    }

    @Test
    @WithMockUser
    fun staleRecordReturns409() {
        // given
        whenever(service.edit(eq("brand"), eq(1L), any())).thenThrow(
            ResponseStatusException(HttpStatus.CONFLICT, "최신 정보를 다시 불러와주세요."),
        )
        // when
        val result = mvc.perform(patch("/backoffice/manage/brand/1").contentType("application/json")
            .content("""{"version":"old","fields":{"krName":"test"}}"""))
        // then
        result.andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("최신 정보를 다시 불러와주세요."))
    }
}
