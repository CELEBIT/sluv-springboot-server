package com.sluv.api.domain.notice.dto

import org.mockito.Mockito.`when`

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.notice.controller.NoticeController
import com.sluv.api.notice.dto.response.NoticeDetailResponse
import com.sluv.api.notice.dto.response.NoticeSimpleResponse
import com.sluv.api.notice.service.NoticeService
import com.sluv.domain.notice.entity.Notice
import com.sluv.domain.notice.enums.NoticeStatus
import com.sluv.domain.notice.enums.NoticeType
import java.time.LocalDateTime
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.Mockito.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.util.ReflectionTestUtils
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper

@WebMvcTest(
    controllers = [NoticeController::class],
    properties = ["spring.jackson.use-jackson2-defaults=true"],
)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class NoticeResponseTest {
    @field:Autowired
    private lateinit var mockMvc: MockMvc

    @field:Autowired
    private lateinit var objectMapper: ObjectMapper

    @field:MockitoBean
    private lateinit var noticeService: NoticeService

    @Test
    @DisplayName("목록 DTO 팩토리는 공지 ID·제목·작성일·타입을 매핑한다")
    fun mapsSimpleNoticeFields() {
        // given
        val notice = createNotice()

        // when
        val response = NoticeSimpleResponse.from(notice)

        // then
        assertThat(response.id).isEqualTo(7L)
        assertThat(response.title).isEqualTo("공지 제목")
        assertThat(response.createdAt).isEqualTo(CREATED_AT)
        assertThat(response.noticeType).isEqualTo(NoticeType.ETC)
    }

    @Test
    @DisplayName("상세 DTO 팩토리는 공지 제목·본문·작성일·타입을 매핑한다")
    fun mapsDetailNoticeFields() {
        // given
        val notice = createNotice()

        // when
        val response = NoticeDetailResponse.from(notice)

        // then
        assertThat(response.title).isEqualTo("공지 제목")
        assertThat(response.content).isEqualTo("공지 본문")
        assertThat(response.createdAt).isEqualTo(CREATED_AT)
        assertThat(response.noticeType).isEqualTo(NoticeType.ETC)
    }

    @Test
    @DisplayName("공지 목록 HTTP 응답의 성공·페이징 래핑과 DTO JSON 계약을 유지한다")
    fun preservesListHttpResponse() {
        // given
        val pageable = PageRequest.of(1, 2)
        val notice = NoticeSimpleResponse.from(createNotice())
        val content = listOf(notice)
        val page = PageImpl(content, pageable, 6L)
        `when`(noticeService.getAllNotice(pageable)).thenReturn(PaginationResponse.of(page, content))

        // when
        val body = getResponseJson("/app/notice?page=1&size=2")

        // then
        assertWrappedResult(body, "{\"page\":1,\"hasNext\":true,\"content\":[$SIMPLE_JSON]}")
        verify(noticeService).getAllNotice(pageable)
    }

    @Test
    @DisplayName("공지 상세 HTTP 응답의 성공 래핑과 DTO JSON 계약을 유지한다")
    fun preservesDetailHttpResponse() {
        // given
        val notice = NoticeDetailResponse.from(createNotice())
        `when`(noticeService.getNoticeDetail(7L)).thenReturn(notice)

        // when
        val body = getResponseJson("/app/notice/7")

        // then
        assertWrappedResult(body, DETAIL_JSON)
        verify(noticeService).getNoticeDetail(7L)
    }

    @Test
    @DisplayName("목록 DTO의 null 필드를 누락하거나 기본값으로 바꾸지 않는다")
    fun preservesSimpleNullFields() {
        // given
        val response = NoticeSimpleResponse()

        // when
        val body: JsonNode = objectMapper.valueToTree(response)

        // then
        val expected = objectMapper.readTree(
            """{"id":null,"title":null,"createdAt":null,"noticeType":null}""",
        )
        assertThat(body).isEqualTo(expected)
    }

    @Test
    @DisplayName("상세 DTO의 null 필드를 누락하거나 기본값으로 바꾸지 않는다")
    fun preservesDetailNullFields() {
        // given
        val response = NoticeDetailResponse()

        // when
        val body: JsonNode = objectMapper.valueToTree(response)

        // then
        val expected = objectMapper.readTree(
            """{"title":null,"content":null,"createdAt":null,"noticeType":null}""",
        )
        assertThat(body).isEqualTo(expected)
    }

    private fun createNotice(): Notice {
        val notice = Notice(7L, "공지 제목", "공지 본문", NoticeType.ETC, NoticeStatus.ACTIVE)
        ReflectionTestUtils.setField(notice, "createdAt", CREATED_AT)

        return notice
    }

    private fun getResponseJson(path: String): JsonNode {
        val result = mockMvc.perform(get(path))
            .andExpect(status().isOk())
            .andReturn()

        return objectMapper.readTree(result.response.contentAsByteArray)
    }

    private fun assertWrappedResult(body: JsonNode, expectedResult: String) {
        val expected = objectMapper.readTree(
            """{"isSuccess":true,"code":1000,"message":"요청성공.","result":$expectedResult}""",
        )

        assertThat(body).isEqualTo(expected)
    }

    companion object {
        private val CREATED_AT = LocalDateTime.of(2026, 12, 19, 10, 30)
        private const val SIMPLE_JSON =
            """{"id":7,"title":"공지 제목","createdAt":"2026-12-19T10:30:00","noticeType":"ETC"}"""
        private const val DETAIL_JSON =
            """{"title":"공지 제목","content":"공지 본문","createdAt":"2026-12-19T10:30:00","noticeType":"ETC"}"""
    }
}
