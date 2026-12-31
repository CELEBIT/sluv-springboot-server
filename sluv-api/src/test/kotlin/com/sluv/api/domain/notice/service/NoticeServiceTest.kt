package com.sluv.api.domain.notice.service

import org.mockito.Mockito.`when`

import com.sluv.api.notice.service.NoticeService
import com.sluv.domain.notice.entity.Notice
import com.sluv.domain.notice.enums.NoticeStatus
import com.sluv.domain.notice.enums.NoticeType
import com.sluv.domain.notice.exception.NoticeNotFoundException
import com.sluv.domain.notice.service.NoticeDomainService
import java.time.LocalDateTime
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.assertj.core.api.Assertions.tuple
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.test.util.ReflectionTestUtils

@ExtendWith(MockitoExtension::class)
class NoticeServiceTest {
    @field:Mock
    private lateinit var noticeDomainService: NoticeDomainService

    private lateinit var noticeService: NoticeService

    @BeforeEach
    fun setUp() {
        noticeService = NoticeService(noticeDomainService)
    }

    @Test
    @DisplayName("공지 목록의 필드·순서와 다음 페이지 정보를 유지한다")
    fun preservesNoticeFieldsOrderAndNextPage() {
        // given
        val pageable = PageRequest.of(1, 2)
        val newer = createNotice(2L, "두 번째 공지")
        val older = createNotice(1L, "첫 번째 공지")
        val page = PageImpl(listOf(newer, older), pageable, 6)
        `when`(noticeDomainService.getAllNotice(pageable)).thenReturn(page)

        // when
        val response = noticeService.getAllNotice(pageable)

        // then
        assertThat(response.page).isEqualTo(1)
        assertThat(response.hasNext).isTrue()
        assertThat(response.content).extracting("id", "title", "createdAt", "noticeType")
            .containsExactly(
                tuple(2L, "두 번째 공지", CREATED_AT, NoticeType.ETC),
                tuple(1L, "첫 번째 공지", CREATED_AT, NoticeType.ETC),
            )
    }

    @Test
    @DisplayName("공지 마지막 페이지는 다음 페이지 없음으로 반환한다")
    fun preservesLastPage() {
        // given
        val pageable = PageRequest.of(2, 2)
        val notice = createNotice(5L, "마지막 공지")
        `when`(noticeDomainService.getAllNotice(pageable))
            .thenReturn(PageImpl(listOf(notice), pageable, 5))

        // when
        val response = noticeService.getAllNotice(pageable)

        // then
        assertThat(response.page).isEqualTo(2)
        assertThat(response.hasNext).isFalse()
        assertThat(response.content).extracting("id").containsExactly(5L)
    }

    @Test
    @DisplayName("공지가 없으면 빈 목록과 페이징 정보를 반환한다")
    fun preservesEmptyPage() {
        // given
        val pageable = PageRequest.of(0, 2)
        `when`(noticeDomainService.getAllNotice(pageable)).thenReturn(Page.empty(pageable))

        // when
        val response = noticeService.getAllNotice(pageable)

        // then
        assertThat(response.content).isEmpty()
        assertThat(response.page).isZero()
        assertThat(response.hasNext).isFalse()
    }

    @Test
    @DisplayName("공지 상세의 제목·본문·작성일·타입을 유지한다")
    fun preservesNoticeDetail() {
        // given
        val notice = createNotice(1L, "첫 번째 공지")
        `when`(noticeDomainService.findById(1L)).thenReturn(notice)

        // when
        val response = noticeService.getNoticeDetail(1L)

        // then
        assertThat(response.title).isEqualTo("첫 번째 공지")
        assertThat(response.content).isEqualTo("첫 번째 공지 본문")
        assertThat(response.createdAt).isEqualTo(CREATED_AT)
        assertThat(response.noticeType).isEqualTo(NoticeType.ETC)
    }

    @Test
    @DisplayName("존재하지 않는 공지의 도메인 예외를 그대로 전달한다")
    fun propagatesNoticeNotFoundException() {
        // given
        val failure = NoticeNotFoundException()
        `when`(noticeDomainService.findById(999L)).thenThrow(failure)

        // when
        assertThatThrownBy { noticeService.getNoticeDetail(999L) }
            // then
            .isSameAs(failure)
    }

    private fun createNotice(id: Long, title: String): Notice {
        val notice = Notice(id, title, "$title 본문", NoticeType.ETC, NoticeStatus.ACTIVE)
        ReflectionTestUtils.setField(notice, "createdAt", CREATED_AT)

        return notice
    }

    companion object {
        private val CREATED_AT = LocalDateTime.of(2026, 12, 19, 10, 30)
    }
}
