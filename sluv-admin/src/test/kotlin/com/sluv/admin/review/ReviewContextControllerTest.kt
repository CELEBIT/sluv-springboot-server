package com.sluv.admin.review

import com.sluv.admin.config.security.SpringSecurityConfig
import com.sluv.admin.review.dto.response.ReviewContextPage
import org.junit.jupiter.api.Test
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
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.server.ResponseStatusException

@WebMvcTest
@ContextConfiguration(classes = [ReviewContextController::class, SpringSecurityConfig::class])
class ReviewContextControllerTest {
    @field:Autowired private lateinit var mvc: MockMvc
    @field:MockitoBean private lateinit var service: ReviewContextService
    @field:MockitoBean private lateinit var users: UserDetailsService

    @Test
    fun anonymousCannotReadDraftsOrReports() {
        // given: 비인증 요청
        // when
        val catalog = mvc.perform(get("/backoffice/review-context/catalog/celeb/21"))
        val report = mvc.perform(get("/backoffice/review-context/report/comment/23"))
        // then
        catalog.andExpect(status().isUnauthorized())
        report.andExpect(status().isUnauthorized())
        verifyNoInteractions(service)
    }

    @Test
    @WithMockUser
    fun catalogPassesPaginationAndReturnsNotice() {
        // given
        whenever(service.catalog("brand", 31, 2, 10)).thenReturn(
            ReviewContextPage(emptyList(), 2, false, 20, "현재 연결된 글"),
        )
        // when
        val result = mvc.perform(get("/backoffice/review-context/catalog/brand/31").param("page", "2"))
        // then
        result.andExpect(status().isOk()).andExpect(jsonPath("$.page").value(2))
            .andExpect(jsonPath("$.totalElements").value(20)).andExpect(jsonPath("$.notice").value("현재 연결된 글"))
    }

    @Test
    @WithMockUser
    fun missingReportReturnsReadableNotFound() {
        // given
        whenever(service.report("item", 99)).thenThrow(ResponseStatusException(HttpStatus.NOT_FOUND, "대상을 찾을 수 없습니다."))
        // when
        val result = mvc.perform(get("/backoffice/review-context/report/item/99"))
        // then
        result.andExpect(status().isNotFound()).andExpect(jsonPath("$.message").value("대상을 찾을 수 없습니다."))
    }
}
