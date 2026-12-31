package com.sluv.api.domain.question.service

import com.sluv.api.question.dto.response.QuestionImgResDto
import com.sluv.api.question.dto.response.QuestionItemResDto
import com.sluv.api.question.dto.request.QuestionVoteReqDto
import com.sluv.api.question.service.QuestionVoteService
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionVote
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.question.service.QuestionVoteDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.UserDomainService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class QuestionVoteServiceTest {

    @InjectMocks
    private lateinit var questionVoteService: QuestionVoteService

    @Mock
    private lateinit var questionDomainService: QuestionDomainService

    @Mock
    private lateinit var questionVoteDomainService: QuestionVoteDomainService

    @Mock
    private lateinit var userDomainService: UserDomainService

    private val user = createUser(1L)
    private val question = createQuestion(10L)

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("투표 내역이 없으면 질문에 투표한다.")
    fun postQuestionVoteTest() {
        // given
        val request = createVoteRequest(2L)
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(questionVoteDomainService.findByQuestionIdAndUserIdOrNull(10L, 1L)).thenReturn(null)
        whenever(questionDomainService.findById(10L)).thenReturn(question)
        // when
        questionVoteService.postQuestionVote(1L, 10L, request)
        // then
        verify(questionVoteDomainService).saveQuestionVote(question, user, 2L)
        verify(questionVoteDomainService, never()).deleteById(any())
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("투표 내역이 있으면 기존 투표를 취소한다.")
    fun cancelQuestionVoteTest() {
        // given
        val vote = createQuestionVote(100L, 2L)
        val request = createVoteRequest(2L)
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(questionVoteDomainService.findByQuestionIdAndUserIdOrNull(10L, 1L)).thenReturn(vote)
        // when
        questionVoteService.postQuestionVote(1L, 10L, request)
        // then
        verify(questionVoteDomainService).deleteById(vote.id)
        verify(questionDomainService, never()).findById(any())
        verify(questionVoteDomainService, never()).saveQuestionVote(anyOrNull(), anyOrNull(), any())
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("특정 투표 순서의 투표 수와 퍼센트를 계산한다.")
    fun getVoteDataTest() {
        // given
        val questionId = 10L
        val voteSortOrder = 2L
        val questionVotes = java.util.List.of(
            createQuestionVote(1L, 1L),
            createQuestionVote(2L, 2L),
            createQuestionVote(3L, 2L)
        )

        Mockito.`when`(
            questionVoteDomainService.findAllByQuestionId(
                questionId
            )
        ).thenReturn(questionVotes)

        // when
        val voteData = requireNotNull(questionVoteService.getVoteData(questionId, voteSortOrder))

        // then
        org.assertj.core.api.Assertions.assertThat(voteData.voteNum).isEqualTo(2L)
        org.assertj.core.api.Assertions.assertThat(voteData.votePercent).isEqualTo(66.7)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("투표가 없으면 투표 수와 퍼센트를 0으로 반환한다.")
    fun getVoteDataWithEmptyVoteTest() {
        // given
        val questionId = 10L
        val voteSortOrder = 2L

        Mockito.`when`(
            questionVoteDomainService.findAllByQuestionId(
                questionId
            )
        ).thenReturn(kotlin.collections.mutableListOf<QuestionVote>())

        // when
        val voteData = requireNotNull(questionVoteService.getVoteData(questionId, voteSortOrder))

        // then
        org.assertj.core.api.Assertions.assertThat(voteData.voteNum).isEqualTo(0L)
        org.assertj.core.api.Assertions.assertThat(voteData.votePercent).isEqualTo(0.0)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 이미지와 아이템의 총 투표 수를 계산한다.")
    fun getTotalVoteCountTest() {
        // given
        val questionImages = java.util.List.of(
            QuestionImgResDto(null, null, 1L, null, null, null),
            QuestionImgResDto(null, null, 2L, null, null, null)
        )
        val questionItems = java.util.List.of(
            QuestionItemResDto(null, null, 3L, null, null, null),
            QuestionItemResDto(null, null, 4L, null, null, null)
        )

        // when
        val totalVoteCount = questionVoteService.getTotalVoteCount(questionImages, questionItems)

        // then
        org.assertj.core.api.Assertions.assertThat(totalVoteCount).isEqualTo(10L)
    }

    private fun createUser(id: Long): User? {
        return User.builder()
            .id(id)
            .email("user@test.com")
            .build()
    }

    private fun createQuestion(id: Long): QuestionBuy? {
        return QuestionBuy.builder()
            .id(id)
            .title("질문 제목")
            .build()
    }

    private fun createVoteRequest(voteSortOrder: Long): QuestionVoteReqDto {
        val request: QuestionVoteReqDto = QuestionVoteReqDto()
        request.voteSortOrder = voteSortOrder
        return request
    }

    private fun createQuestionVote(id: Long, voteSortOrder: Long): QuestionVote {
        return QuestionVote.builder()
            .id(id)
            .voteSortOrder(voteSortOrder)
            .build()
    }
}
