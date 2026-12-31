package com.sluv.api.domain.notice.controller

import org.mockito.Mockito.`when`

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.notice.controller.NoticeController
import com.sluv.api.notice.dto.response.NoticeSimpleResponse
import com.sluv.api.notice.service.NoticeService
import com.sluv.domain.notice.exception.NoticeNotFoundException
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import tools.jackson.databind.ObjectMapper

@WebMvcTest(
    controllers = [NoticeController::class],
    properties = ["spring.jackson.use-jackson2-defaults=true"],
)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class NoticeControllerTest {
    @field:Autowired
    private lateinit var mockMvc: MockMvc

    @field:Autowired
    private lateinit var objectMapper: ObjectMapper

    @field:MockitoBean
    private lateinit var noticeService: NoticeService

    @Test
    @DisplayName("공지 목록의 기본 페이징과 빈 응답을 유지한다")
    fun bindsDefaultPageableAndEmptyList() {
        // given
        val pageable = PageRequest.of(0, 20)
        stubEmptyList(pageable)

        // when
        val result = mockMvc.perform(get("/app/notice"))
            // then
            .andExpect(status().isOk())
            .andReturn()

        assertEmptyPage(result, 0)
        verify(noticeService).getAllNotice(pageable)
    }

    @Test
    @DisplayName("공지 목록의 page·size·다중 정렬을 서비스에 전달한다")
    fun bindsExplicitPageableAndSort() {
        // given
        val sort = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"))
        val pageable = PageRequest.of(2, 3, sort)
        stubEmptyList(pageable)

        val request = get("/app/notice")
            .param("page", "2")
            .param("size", "3")
            .param("sort", "createdAt,desc", "id,asc")
        // when
        val result = mockMvc.perform(request)
            // then
            .andExpect(status().isOk())
            .andReturn()

        assertEmptyPage(result, 2)
        verify(noticeService).getAllNotice(pageable)
    }

    @Test
    @DisplayName("없는 공지 상세는 기존 HTTP 400·2024 오류를 반환한다")
    fun preservesNoticeNotFoundError() {
        // given
        val failure = NoticeNotFoundException()
        `when`(noticeService.getNoticeDetail(999L)).thenThrow(failure)

        // when
        val result = mockMvc.perform(get("/app/notice/{noticeId}", 999L))
            // then
            .andExpect(status().isBadRequest())
            .andReturn()

        assertJson(
            result,
            """{"isSuccess":false,"code":2024,"message":"존재하지 않는 Notice입니다."}""",
        )
        assertThat(result.resolvedException).isSameAs(failure)
        verify(noticeService).getNoticeDetail(999L)
    }

    @Test
    @DisplayName("숫자가 아닌 공지 ID는 기존 HTTP 500·5000 오류를 유지한다")
    fun preservesInvalidNoticeIdError() {
        // given: 숫자가 아닌 공지 ID

        // when
        val result = mockMvc.perform(get("/app/notice/{noticeId}", "not-a-number"))
            // then
            .andExpect(status().isInternalServerError())
            .andReturn()

        assertJson(
            result,
            """{"isSuccess":false,"code":5000,"message":"내부 서버 에러입니다."}""",
        )
        assertThat(result.resolvedException).isInstanceOf(MethodArgumentTypeMismatchException::class.java)
        verifyNoInteractions(noticeService)
    }

    private fun stubEmptyList(pageable: PageRequest) {
        val page = Page.empty<NoticeSimpleResponse>(pageable)
        val content = emptyList<NoticeSimpleResponse>()
        val response = PaginationResponse.of(page, content)

        `when`(noticeService.getAllNotice(pageable)).thenReturn(response)
    }

    private fun assertEmptyPage(result: MvcResult, page: Int) {
        val expectedJson = """
            {"isSuccess":true,"code":1000,"message":"요청성공.",
             "result":{"page":$page,"hasNext":false,"content":[]}}
        """.trimIndent()

        assertJson(result, expectedJson)
    }

    private fun assertJson(result: MvcResult, expectedJson: String) {
        val responseBody = result.response.contentAsByteArray
        val actual = objectMapper.readTree(responseBody)
        val expected = objectMapper.readTree(expectedJson)

        assertThat(actual).isEqualTo(expected)
    }
}
