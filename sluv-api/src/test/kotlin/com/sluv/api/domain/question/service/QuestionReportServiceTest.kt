package com.sluv.api.domain.question.service

import com.sluv.api.question.dto.request.QuestionReportReqDto
import com.sluv.api.question.service.QuestionReportService
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.enums.QuestionReportReason
import com.sluv.domain.question.exception.QuestionReportDuplicateException
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.question.service.QuestionReportDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.UserDomainService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class QuestionReportServiceTest {

    @InjectMocks
    private lateinit var questionReportService: QuestionReportService

    @Mock
    private lateinit var userDomainService: UserDomainService

    @Mock
    private lateinit var questionDomainService: QuestionDomainService

    @Mock
    private lateinit var questionReportDomainService: QuestionReportDomainService

    private val user = createUser(1L)
    private val question = createQuestion(10L)
    private val request = createReportRequest()

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 신고 내역이 없으면 신고를 저장한다.")
    fun postQuestionReportTest() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(questionReportDomainService.existsByQuestionIdAndReporterId(10L, 1L)).thenReturn(false)
        whenever(questionDomainService.findById(10L)).thenReturn(question)
        // when
        questionReportService.postQuestionReport(1L, 10L, request)
        // then
        verify(questionReportDomainService).saveQuestionReport(user, question, request.reason, request.content)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 신고 내역이 있으면 중복 신고 예외가 발생한다.")
    fun postQuestionReportDuplicateTest() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(questionReportDomainService.existsByQuestionIdAndReporterId(10L, 1L)).thenReturn(true)
        // when
        val failure = org.assertj.core.api.Assertions.catchThrowable {
            questionReportService.postQuestionReport(1L, 10L, request)
        }
        // then
        assertThat(failure).isInstanceOf(QuestionReportDuplicateException::class.java)
        verify(questionDomainService, never()).findById(any())
        verify(questionReportDomainService, never()).saveQuestionReport(anyOrNull(), anyOrNull(), anyOrNull(), any())
    }

    private fun createUser(id: Long): User? {
        return User.builder()
            .id(id)
            .email("user@test.com")
            .build()
    }

    private fun createQuestion(id: Long): QuestionHowabout? {
        return QuestionHowabout.builder()
            .id(id)
            .title("질문 제목")
            .build()
    }

    private fun createReportRequest(): QuestionReportReqDto {
        return QuestionReportReqDto(QuestionReportReason.SPAM_OR_AD, "신고 내용")
    }
}
