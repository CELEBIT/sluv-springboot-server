package com.sluv.api.domain.question.service

import com.sluv.api.question.service.QuestionLikeService
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.question.service.QuestionLikeDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.alarm.service.QuestionAlarmService
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class QuestionLikeServiceTest {

    @InjectMocks
    private lateinit var questionLikeService: QuestionLikeService

    @Mock
    private lateinit var userDomainService: UserDomainService

    @Mock
    private lateinit var questionDomainService: QuestionDomainService

    @Mock
    private lateinit var questionLikeDomainService: QuestionLikeDomainService

    @Mock
    private lateinit var questionAlarmService: QuestionAlarmService

    private val user = createUser(1L)
    private val question = createQuestion(10L)

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 좋아요 내역이 있으면 좋아요를 삭제한다.")
    fun deleteQuestionLikeTest() {
        // given
        prepareLike(true)
        // when
        questionLikeService.postQuestionLike(1L, 10L)
        // then
        verify(questionLikeDomainService).deleteByQuestionIdAndUserId(10L, 1L)
        verify(questionLikeDomainService, never()).saveQuestionLike(anyOrNull(), anyOrNull())
        verify(questionAlarmService, never()).sendAlarmAboutQuestionLike(any(), any())
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 좋아요 내역이 없으면 좋아요를 저장하고 알림을 보낸다.")
    fun saveQuestionLikeTest() {
        // given
        prepareLike(false)
        // when
        questionLikeService.postQuestionLike(1L, 10L)
        // then
        verify(questionLikeDomainService).saveQuestionLike(user, question)
        verify(questionAlarmService).sendAlarmAboutQuestionLike(1L, 10L)
        verify(questionLikeDomainService, never()).deleteByQuestionIdAndUserId(any(), any())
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

    private fun prepareLike(hasLike: Boolean) {
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(questionLikeDomainService.existsByQuestionIdAndUserId(10L, 1L)).thenReturn(hasLike)
        whenever(questionDomainService.findById(10L)).thenReturn(question)
    }
}
