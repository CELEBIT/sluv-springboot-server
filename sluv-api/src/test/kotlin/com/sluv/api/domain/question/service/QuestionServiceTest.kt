package com.sluv.api.domain.question.service

import com.sluv.api.moderation.service.QuestionModerationService
import com.sluv.api.moderation.service.QuestionModerationStatusService
import com.sluv.api.question.dto.request.QuestionBuyPostReqDto
import com.sluv.api.question.dto.request.QuestionFindPostReqDto
import com.sluv.api.question.dto.request.QuestionHowaboutPostReqDto
import com.sluv.api.question.dto.request.QuestionRecommendPostReqDto
import com.sluv.api.question.helper.QuestionImageManager
import com.sluv.api.question.helper.QuestionItemManager
import com.sluv.api.question.service.QuestionService
import com.sluv.api.question.service.QuestionVoteService
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionRecommend
import com.sluv.domain.question.enums.QuestionStatus
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.question.service.QuestionLikeDomainService
import com.sluv.domain.question.service.QuestionRecommendCategoryDomainService
import com.sluv.domain.question.service.QuestionVoteDomainService
import com.sluv.domain.question.service.RecentQuestionDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.UserDomainService
import java.time.LocalDateTime
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class QuestionServiceTest {

    @InjectMocks
    private lateinit var questionService: QuestionService

    @Mock
    private lateinit var questionDomainService: QuestionDomainService

    @Mock
    private lateinit var questionRecommendCategoryDomainService: QuestionRecommendCategoryDomainService

    @Mock
    private lateinit var questionLikeDomainService: QuestionLikeDomainService

    @Mock
    private lateinit var commentDomainService: CommentDomainService

    @Mock
    private lateinit var celebDomainService: CelebDomainService

    @Mock
    private lateinit var newCelebDomainService: NewCelebDomainService

    @Mock
    private lateinit var recentQuestionDomainService: RecentQuestionDomainService

    @Mock
    private lateinit var closetDomainService: ClosetDomainService

    @Mock
    private lateinit var questionVoteDomainService: QuestionVoteDomainService

    @Mock
    private lateinit var userDomainService: UserDomainService

    @Mock
    private lateinit var questionImageManager: QuestionImageManager

    @Mock
    private lateinit var questionItemManager: QuestionItemManager

    @Mock
    private lateinit var questionVoteService: QuestionVoteService

    @Mock
    private lateinit var questionModerationService: QuestionModerationService

    @Mock
    private lateinit var questionModerationStatusService: QuestionModerationStatusService

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("찾아주세요 질문 신규 등록 후 검수 작업 생성을 요청한다.")
    fun postQuestionFindCreatesModerationJobTest() {
        // given

        val userId = 10L
        val user = createUser(userId)
        val request = createPostQuestionFindCreatesModerationJobRequest()
        val savedQuestion = createPostQuestionFindCreatesModerationJobSaved(user, request)
        preparePostQuestionFindCreatesModerationJob(userId, user, savedQuestion)

        // when
        val response = questionService.postQuestionFind(userId, request)

        // then
        assertThat((response ?: throw AssertionError("Expected non-null result")).id).isEqualTo(savedQuestion.id)
        Mockito.verify(questionModerationService).createQuestionJobIfEnabled(savedQuestion)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("찾아주세요 질문 수정 후 검수 작업 생성을 요청한다.")
    fun updateQuestionFindCreatesModerationJobTest() {
        // given

        val userId = 10L
        val user = createUser(userId)
        val request = createUpdateQuestionFindCreatesModerationJobRequest()
        val savedQuestion = createUpdateQuestionFindCreatesModerationJobSaved(user, request)
        prepareUpdateQuestionFindCreatesModerationJob(userId, user, savedQuestion)

        // when
        val response = questionService.postQuestionFind(userId, request)

        // then
        assertThat((response ?: throw AssertionError("Expected non-null result")).id).isEqualTo(savedQuestion.id)
        Mockito.verify(questionModerationService).createQuestionJobIfEnabled(savedQuestion)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("이 중에 뭐 살까 질문 신규 등록 후 검수 작업 생성을 요청한다.")
    fun postQuestionBuyCreatesModerationJobTest() {
        // given

        val userId = 10L
        val user = createUser(userId)
        val request = createPostQuestionBuyCreatesModerationJobRequest()
        val savedQuestion = createPostQuestionBuyCreatesModerationJobSaved(user, request)
        preparePostQuestionBuyCreatesModerationJob(userId, user, savedQuestion)

        // when
        val response = questionService.postQuestionBuy(userId, request)

        // then
        assertThat((response ?: throw AssertionError("Expected non-null result")).id).isEqualTo(savedQuestion.id)
        Mockito.verify(questionModerationService).createQuestionJobIfEnabled(savedQuestion)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("이거 어때 질문 신규 등록 후 검수 작업 생성을 요청한다.")
    fun postQuestionHowaboutCreatesModerationJobTest() {
        // given

        val userId = 10L
        val user = createUser(userId)
        val request = createPostQuestionHowaboutCreatesModerationJobRequest()
        val savedQuestion = createPostQuestionHowaboutCreatesModerationJobSaved(user, request)
        preparePostQuestionHowaboutCreatesModerationJob(userId, user, savedQuestion)

        // when
        val response = questionService.postQuestionHowabout(userId, request)

        // then
        assertThat((response ?: throw AssertionError("Expected non-null result")).id).isEqualTo(savedQuestion.id)
        Mockito.verify(questionModerationService).createQuestionJobIfEnabled(savedQuestion)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("추천해줘 질문 신규 등록 후 검수 작업 생성을 요청한다.")
    fun postQuestionRecommendCreatesModerationJobTest() {
        // given

        val userId = 10L
        val user = createUser(userId)
        val request = createPostQuestionRecommendCreatesModerationJobRequest()
        val savedQuestion = createPostQuestionRecommendCreatesModerationJobSaved(user, request)
        preparePostQuestionRecommendCreatesModerationJob(userId, user, savedQuestion)

        // when
        val response = questionService.postQuestionRecommend(userId, request)

        // then
        assertThat((response ?: throw AssertionError("Expected non-null result")).id).isEqualTo(savedQuestion.id)
        Mockito.verify(questionModerationService).createQuestionJobIfEnabled(savedQuestion)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("찾아주세요 질문 신규 등록 시 생성 PENDING 플래그가 반영된 상태로 저장한다.")
    fun postQuestionFindAppliesInitialModerationStatusTest() {
        // given

        val userId = 10L
        val user = createUser(userId)
        val request = createPostQuestionFindAppliesInitialModerationStatusRequest()
        val savedQuestion = createPostQuestionFindAppliesInitialModerationStatusSaved(user, request)
        preparePostQuestionFindAppliesInitialModerationStatus(userId, user, savedQuestion)

        // when
        questionService.postQuestionFind(userId, request)

        // then
        val captor = org.mockito.kotlin.argumentCaptor<QuestionFind>()
        Mockito.verify(questionDomainService).saveQuestion(captor.capture())
        org.assertj.core.api.Assertions.assertThat<QuestionStatus>(captor.lastValue.questionStatus)
            .isEqualTo(QuestionStatus.PENDING)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("찾아주세요 질문 수정 시 수정 PENDING 플래그가 반영된 상태로 저장한다.")
    fun updateQuestionFindAppliesUpdateModerationStatusTest() {
        // given

        val userId = 10L
        val user = createUser(userId)
        val request = createUpdateQuestionFindAppliesUpdateModerationStatusRequest()
        val savedQuestion = createUpdateQuestionFindAppliesUpdateModerationStatusSaved(user, request)
        prepareUpdateQuestionFindAppliesUpdateModerationStatus(userId, user, savedQuestion)

        // when
        questionService.postQuestionFind(userId, request)

        // then
        val captor = org.mockito.kotlin.argumentCaptor<QuestionFind>()
        Mockito.verify(questionDomainService).saveQuestion(captor.capture())
        org.assertj.core.api.Assertions.assertThat<QuestionStatus>(captor.lastValue.questionStatus)
            .isEqualTo(QuestionStatus.PENDING)
    }

    private fun createUser(id: Long): User? {
        return User.builder()
            .id(id)
            .email("user" + id + "@example.com")
            .build()
    }

    private fun preparePostQuestionFindCreatesModerationJob(userId: Long, user: User?, savedQuestion: QuestionFind) {
        Mockito.`when`(userDomainService.findById(userId)).thenReturn(user)
        Mockito.`when`(questionModerationStatusService.getInitialQuestionStatus())
            .thenReturn(QuestionStatus.ACTIVE)
        Mockito.`when`(
            questionDomainService.saveQuestion(
                org.mockito.kotlin.any<QuestionFind>()
            )
        )
            .thenReturn(savedQuestion)

    }

    private fun createPostQuestionFindCreatesModerationJobSaved(user: User?, request: QuestionFindPostReqDto):
        QuestionFind {
        val savedQuestion = QuestionFind.builder()
            .id(1L)
            .user(user)
            .title(request.title)
            .content(request.content)
            .build()
        return savedQuestion
    }

    private fun createPostQuestionFindCreatesModerationJobRequest(): QuestionFindPostReqDto {
        val request = QuestionFindPostReqDto(null, null, null, "찾아주세요", "질문 내용", java.util.List.of(), java.util.List.of())
        return request
    }

    private fun prepareUpdateQuestionFindCreatesModerationJob(userId: Long, user: User?, savedQuestion: QuestionFind) {
        Mockito.`when`(userDomainService.findById(userId)).thenReturn(user)
        Mockito.`when`(questionModerationStatusService.getUpdateQuestionStatus())
            .thenReturn(QuestionStatus.ACTIVE)
        Mockito.`when`(
            questionDomainService.saveQuestion(
                org.mockito.kotlin.any<QuestionFind>()
            )
        )
            .thenReturn(savedQuestion)

    }

    private fun createUpdateQuestionFindCreatesModerationJobSaved(user: User?, request: QuestionFindPostReqDto):
        QuestionFind {
        val savedQuestion = QuestionFind.builder()
            .id(request.id)
            .user(user)
            .title(request.title)
            .content(request.content)
            .build()
        return savedQuestion
    }

    private fun createUpdateQuestionFindCreatesModerationJobRequest(): QuestionFindPostReqDto {
        val request = QuestionFindPostReqDto(1L, null, null, "수정된 찾아주세요", "수정된 질문 내용", java.util.List.of(), java.util.List.of())
        return request
    }

    private fun preparePostQuestionBuyCreatesModerationJob(userId: Long, user: User?, savedQuestion: QuestionBuy) {
        Mockito.`when`(userDomainService.findById(userId)).thenReturn(user)
        Mockito.`when`(questionModerationStatusService.getInitialQuestionStatus())
            .thenReturn(QuestionStatus.ACTIVE)
        Mockito.`when`(
            questionDomainService.saveQuestion(
                org.mockito.kotlin.any<QuestionBuy>()
            )
        )
            .thenReturn(savedQuestion)

    }

    private fun createPostQuestionBuyCreatesModerationJobSaved(user: User?, request: QuestionBuyPostReqDto):
        QuestionBuy {
        val savedQuestion = QuestionBuy.builder()
            .id(2L)
            .user(user)
            .title(request.title)
            .voteEndTime(request.voteEndTime)
            .build()
        return savedQuestion
    }

    private fun createPostQuestionBuyCreatesModerationJobRequest(): QuestionBuyPostReqDto {
        val request = QuestionBuyPostReqDto(null, "뭐 살까", java.util.List.of(), java.util.List.of(), LocalDateTime.now().plusDays(1))
        return request
    }

    private fun preparePostQuestionHowaboutCreatesModerationJob(userId: Long, user: User?, savedQuestion: QuestionHowabout) {
        Mockito.`when`(userDomainService.findById(userId)).thenReturn(user)
        Mockito.`when`(questionModerationStatusService.getInitialQuestionStatus())
            .thenReturn(QuestionStatus.ACTIVE)
        Mockito.`when`(
            questionDomainService.saveQuestion(
                org.mockito.kotlin.any<QuestionHowabout>()
            )
        )
            .thenReturn(savedQuestion)

    }

    private fun createPostQuestionHowaboutCreatesModerationJobSaved(user: User?, request: QuestionHowaboutPostReqDto):
        QuestionHowabout {
        val savedQuestion = QuestionHowabout.builder()
            .id(3L)
            .user(user)
            .title(request.title)
            .content(request.content)
            .build()
        return savedQuestion
    }

    private fun createPostQuestionHowaboutCreatesModerationJobRequest(): QuestionHowaboutPostReqDto {
        val request = QuestionHowaboutPostReqDto(null, "이거 어때", "질문 내용", java.util.List.of(), java.util.List.of())
        return request
    }

    private fun preparePostQuestionRecommendCreatesModerationJob(userId: Long, user: User?, savedQuestion: QuestionRecommend) {
        Mockito.`when`(userDomainService.findById(userId)).thenReturn(user)
        Mockito.`when`(questionModerationStatusService.getInitialQuestionStatus())
            .thenReturn(QuestionStatus.ACTIVE)
        Mockito.`when`(
            questionDomainService.saveQuestion(
                org.mockito.kotlin.any<QuestionRecommend>()
            )
        )
            .thenReturn(savedQuestion)

    }

    private fun createPostQuestionRecommendCreatesModerationJobSaved(user: User?, request: QuestionRecommendPostReqDto):
        QuestionRecommend {
        val savedQuestion = QuestionRecommend.builder()
            .id(4L)
            .user(user)
            .title(request.title)
            .content(request.content)
            .build()
        return savedQuestion
    }

    private fun createPostQuestionRecommendCreatesModerationJobRequest(): QuestionRecommendPostReqDto {
        val request = QuestionRecommendPostReqDto(null, "추천해줘", java.util.List.of("상의"), "질문 내용", java.util.List.of(), java.util.List.of())
        return request
    }

    private fun preparePostQuestionFindAppliesInitialModerationStatus(userId: Long, user: User?, savedQuestion: QuestionFind) {
        Mockito.`when`(userDomainService.findById(userId)).thenReturn(user)
        Mockito.`when`(questionModerationStatusService.getInitialQuestionStatus())
            .thenReturn(QuestionStatus.PENDING)
        Mockito.`when`(
            questionDomainService.saveQuestion(
                org.mockito.kotlin.any<QuestionFind>()
            )
        )
            .thenReturn(savedQuestion)

    }

    private fun createPostQuestionFindAppliesInitialModerationStatusSaved(user: User?, request: QuestionFindPostReqDto):
        QuestionFind {
        val savedQuestion = QuestionFind.builder()
            .id(1L)
            .user(user)
            .title(request.title)
            .content(request.content)
            .questionStatus(QuestionStatus.PENDING)
            .build()
        return savedQuestion
    }

    private fun createPostQuestionFindAppliesInitialModerationStatusRequest(): QuestionFindPostReqDto {
        val request = QuestionFindPostReqDto(null, null, null, "찾아주세요", "질문 내용", java.util.List.of(), java.util.List.of())
        return request
    }

    private fun prepareUpdateQuestionFindAppliesUpdateModerationStatus(userId: Long, user: User?, savedQuestion: QuestionFind) {
        Mockito.`when`(userDomainService.findById(userId)).thenReturn(user)
        Mockito.`when`(questionModerationStatusService.getUpdateQuestionStatus())
            .thenReturn(QuestionStatus.PENDING)
        Mockito.`when`(
            questionDomainService.saveQuestion(
                org.mockito.kotlin.any<QuestionFind>()
            )
        )
            .thenReturn(savedQuestion)

    }

    private fun createUpdateQuestionFindAppliesUpdateModerationStatusSaved(user: User?, request: QuestionFindPostReqDto):
        QuestionFind {
        val savedQuestion = QuestionFind.builder()
            .id(request.id)
            .user(user)
            .title(request.title)
            .content(request.content)
            .questionStatus(QuestionStatus.PENDING)
            .build()
        return savedQuestion
    }

    private fun createUpdateQuestionFindAppliesUpdateModerationStatusRequest(): QuestionFindPostReqDto {
        val request = QuestionFindPostReqDto(1L, null, null, "수정된 찾아주세요", "수정된 질문 내용", java.util.List.of(), java.util.List.of())
        return request
    }
}
