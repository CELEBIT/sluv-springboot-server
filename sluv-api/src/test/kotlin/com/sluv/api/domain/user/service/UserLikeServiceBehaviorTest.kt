package com.sluv.api.domain.user.service

import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.user.service.UserLikeService
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.entity.*
import com.sluv.domain.user.service.*
import org.assertj.core.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import org.springframework.data.domain.*

@ExtendWith(MockitoExtension::class)
class UserLikeServiceBehaviorTest {
    @InjectMocks lateinit var service: UserLikeService
    @Mock lateinit var userDomainService: UserDomainService
    @Mock lateinit var userBlockDomainService: UserBlockDomainService
    @Mock lateinit var itemDomainService: ItemDomainService
    @Mock lateinit var questionDomainService: QuestionDomainService
    @Mock lateinit var commentDomainService: CommentDomainService
    @Mock lateinit var questionResponseAssembler: QuestionResponseAssembler
    private val user = User.builder().id(1L).build()
    private val question = QuestionHowabout.builder().id(7L).user(user).build()
    private val mapped = QuestionSimpleResDto.builder().id(7L).title("liked").build()
    private val pageable = PageRequest.of(0, 1)

    @Test fun mapsLikedQuestionPageUsingBlockedUsersAndPreservesTotal() {
        // given
        preparePage()
        // when
        val result = service.getUserLikeQuestion(1L, pageable)
        // then
        assertThat(result.content).containsExactly(mapped)
        assertThat(result.page).isZero()
        assertThat(result.hasNext).isTrue()
        assertThat(result.countNum).isEqualTo(2L)
        verify(questionDomainService).getUserLikeQuestion(user, listOf(9L), pageable)
        verify(questionResponseAssembler).getQuestionSimpleResponse(question)
    }

    private fun preparePage() {
        val blocked = User.builder().id(9L).build()
        val block = UserBlock.builder().user(user).blockedUser(blocked).build()
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(listOf(block))
        whenever(questionDomainService.getUserLikeQuestion(user, listOf(9L), pageable))
            .thenReturn(PageImpl(listOf(question), pageable, 2))
        whenever(questionResponseAssembler.getQuestionSimpleResponse(question)).thenReturn(mapped)
    }
}
