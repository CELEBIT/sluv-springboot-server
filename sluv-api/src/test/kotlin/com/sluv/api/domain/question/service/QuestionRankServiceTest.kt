package com.sluv.api.domain.question.service

import com.sluv.api.question.dto.response.QuestionHomeResDto
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.question.service.QuestionRankService
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionRecommend
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.service.UserBlockDomainService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

@ExtendWith(MockitoExtension::class)
class QuestionRankServiceTest {

    @InjectMocks
    private lateinit var questionRankService: QuestionRankService

    @Mock
    private lateinit var questionDomainService: QuestionDomainService

    @Mock
    private lateinit var userBlockDomainService: UserBlockDomainService

    @Mock
    private lateinit var questionResponseAssembler: QuestionResponseAssembler

    private val writer = createUser(3L)
    private val pageable = PageRequest.of(0, 10)

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("일간 인기 질문을 조회한다.")
    fun getDailyHotQuestionsTest() {
        // given
        prepareBlockedUsers()
        val response = prepareDailyQuestion()
        // when
        val result = questionRankService.getDailyHotQuestions(1L)
        // then
        assertThat(result).containsExactly(response)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("주간 인기 질문을 조회한다.")
    fun getWeeklyHotQuestionsTest() {
        // given
        prepareBlockedUsers()
        val response = prepareWeeklyQuestion()
        // when
        val result = requireNotNull(questionRankService.getWeeklyHotQuestions(1L, pageable))
        // then
        assertThat(result.content).containsExactly(response)
    }

    private fun createUser(id: Long): User {
        return User.builder()
            .id(id)
            .email("user@test.com")
            .nickname("사용자")
            .snsType(SnsType.ETC)
            .build()
    }

    private fun createUserBlock(user: User?, blockedUser: User?): UserBlock? {
        return UserBlock.builder()
            .user(user)
            .blockedUser(blockedUser)
            .build()
    }

    private fun prepareBlockedUsers() {
        val user = createUser(1L)
        val blocked = createUser(2L)
        val block = createUserBlock(user, blocked)
        Mockito.`when`(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(java.util.List.of(block))
    }

    private fun prepareDailyQuestion(): QuestionHomeResDto {
        val question = QuestionBuy.builder().id(10L).user(writer).title("일간 인기 질문").build()
        val response = QuestionHomeResDto("Buy", question.id, question.title, null, null)
        Mockito.`when`(questionDomainService.getDailyHotQuestion(java.util.List.of(2L)))
            .thenReturn(java.util.List.of<Question>(question))
        Mockito.`when`(questionResponseAssembler.getQuestionHomeResponse(question)).thenReturn(response)
        return response
    }

    private fun prepareWeeklyQuestion(): QuestionSimpleResDto {
        val question = QuestionRecommend.builder().id(11L).user(writer).title("주간 인기 질문")
            .content("질문 내용").build()
        val response = QuestionSimpleResDto.builder().qType("Recommend").id(question.id).title(question.title).build()
        Mockito.`when`(questionDomainService.getWeeklyHotQuestion(java.util.List.of(2L), pageable))
            .thenReturn(PageImpl(java.util.List.of<Question>(question), pageable, 1))
        Mockito.`when`(questionResponseAssembler.getQuestionSimpleResponseWithImages(question)).thenReturn(response)
        return response
    }
}
