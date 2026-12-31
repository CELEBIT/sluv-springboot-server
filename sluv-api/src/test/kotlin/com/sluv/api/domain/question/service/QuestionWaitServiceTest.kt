package com.sluv.api.domain.question.service

import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.question.service.QuestionWaitService
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionRecommend
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class QuestionWaitServiceTest {

    @InjectMocks
    private lateinit var questionWaitService: QuestionWaitService

    @Mock
    private lateinit var questionDomainService: QuestionDomainService

    @Mock
    private lateinit var userDomainService: UserDomainService

    @Mock
    private lateinit var userBlockDomainService: UserBlockDomainService

    @Mock
    private lateinit var celebDomainService: CelebDomainService

    @Mock
    private lateinit var questionResponseAssembler: QuestionResponseAssembler

    private val user = createUser(1L)
    private val blockedUser = createUser(2L)
    private val interestedCeleb = createCeleb(3L)

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("Buy 대기 질문을 조회한다.")
    fun getWaitQuestionBuyTest() {
        // given
        val block = createUserBlock(user, blockedUser)
        prepareUser(java.util.List.of(block))
        prepareInterestedCeleb()
        val question = QuestionBuy.builder().id(100L).user(user).title("Buy 질문").build()
        val response = prepareResponse(question)
        whenever(questionDomainService.getWaitQuestionBuy(user, 10L, java.util.List.of(interestedCeleb), java.util.List.of(2L)))
            .thenReturn(java.util.List.of(question))
        // when
        val result = questionWaitService.getWaitQuestionBuy(1L, 10L)
        // then
        assertThat(result).containsExactly(response)
        verify(questionDomainService).getWaitQuestionBuy(user, 10L, java.util.List.of(interestedCeleb), java.util.List.of(2L))
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("Find 대기 질문을 조회한다.")
    fun getWaitQuestionFindTest() {
        // given
        prepareUser(java.util.List.of())
        prepareInterestedCeleb()
        val question = QuestionFind.builder().id(101L).user(user).title("Find 질문").build()
        val response = prepareResponse(question)
        whenever(questionDomainService.getWaitQuestionFind(user, 10L, java.util.List.of(interestedCeleb), java.util.List.of()))
            .thenReturn(java.util.List.of(question))
        // when
        val result = questionWaitService.getWaitQuestionFind(1L, 10L)
        // then
        assertThat(result).containsExactly(response)
        verify(questionDomainService).getWaitQuestionFind(user, 10L, java.util.List.of(interestedCeleb), java.util.List.of())
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("How 대기 질문을 조회한다.")
    fun getWaitQuestionHowaboutTest() {
        // given
        prepareUser(java.util.List.of())
        val question = QuestionHowabout.builder().id(102L).user(user).title("How 질문").build()
        val response = prepareResponse(question)
        whenever(questionDomainService.getWaitQuestionHowabout(user, 10L, java.util.List.of()))
            .thenReturn(java.util.List.of(question))
        // when
        val result = questionWaitService.getWaitQuestionHowabout(1L, 10L)
        // then
        assertThat(result).containsExactly(response)
        verify(questionDomainService).getWaitQuestionHowabout(user, 10L, java.util.List.of())
        verify(celebDomainService, never()).findInterestedCeleb(user)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("Recommend 대기 질문을 조회한다.")
    fun getWaitQuestionRecommendTest() {
        // given
        prepareUser(java.util.List.of())
        val question = QuestionRecommend.builder().id(103L).user(user).title("Recommend 질문").build()
        val response = prepareResponse(question)
        whenever(questionDomainService.getWaitQuestionRecommend(user, 10L, java.util.List.of()))
            .thenReturn(java.util.List.of(question))
        // when
        val result = questionWaitService.getWaitQuestionRecommend(1L, 10L)
        // then
        assertThat(result).containsExactly(response)
        verify(questionDomainService).getWaitQuestionRecommend(user, 10L, java.util.List.of())
        verify(celebDomainService, never()).findInterestedCeleb(user)
    }

    private fun createUser(id: Long): User {
        return User.builder()
            .id(id)
            .email("user@test.com")
            .build()
    }

    private fun createUserBlock(user: User?, blockedUser: User?): UserBlock {
        return UserBlock.builder()
            .user(user)
            .blockedUser(blockedUser)
            .build()
    }

    private fun createCeleb(id: Long): Celeb {
        return Celeb.builder()
            .id(id)
            .celebNameKr("셀럽")
            .celebNameEn("celeb")
            .build()
    }

    private fun createResponse(questionId: Long?): QuestionSimpleResDto? {
        return QuestionSimpleResDto.builder()
            .id(questionId)
            .title("대기 질문")
            .build()
    }

    private fun prepareUser(blocks: MutableList<UserBlock>) {
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(blocks)
    }

    private fun prepareInterestedCeleb() {
        whenever(celebDomainService.findInterestedCeleb(user)).thenReturn(java.util.List.of(interestedCeleb))
    }

    private fun prepareResponse(question: Question): QuestionSimpleResDto {
        val response = requireNotNull(createResponse(question.id))
        whenever(questionResponseAssembler.getQuestionSimpleResponseWithMainImage(question)).thenReturn(response)
        return response
    }
}
