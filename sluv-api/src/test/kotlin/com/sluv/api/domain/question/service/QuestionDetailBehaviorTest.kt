package com.sluv.api.domain.question.service

import com.sluv.api.moderation.service.QuestionModerationService
import com.sluv.api.moderation.service.QuestionModerationStatusService
import com.sluv.api.question.dto.response.QuestionGetDetailResDto
import com.sluv.api.question.helper.QuestionImageManager
import com.sluv.api.question.helper.QuestionItemManager
import com.sluv.api.question.service.QuestionService
import com.sluv.api.question.service.QuestionVoteService
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.question.service.QuestionLikeDomainService
import com.sluv.domain.question.service.QuestionRecommendCategoryDomainService
import com.sluv.domain.question.service.QuestionVoteDomainService
import com.sluv.domain.question.service.RecentQuestionDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.UserDomainService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class QuestionDetailBehaviorTest {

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

    private val author = User.builder().id(1L).nickname("author").build()
    private val question = QuestionHowabout.builder().id(7L).user(author).title("title").content("body").build()

    @org.junit.jupiter.api.Test fun anonymousDetailDoesNotRecordOrIncreaseViews() {
        // given
        prepareDetail()
        whenever(userDomainService.findById(null)).thenReturn(null)
        // when
        val result = requireNotNull(questionService.getQuestionDetail(null, 7L))
        // then
        assertCommonDetail(result)
        assertThat(result.searchNum).isZero()
        assertThat(question.searchNum).isZero()
        assertThat(result.hasMine).isFalse()
        assertThat(result.hasLike).isFalse()
        verifyNoInteractions(closetDomainService, recentQuestionDomainService)
        verify(questionLikeDomainService, never()).existsByQuestionIdAndUserId(anyOrNull(), anyOrNull())
    }

    @org.junit.jupiter.api.Test fun memberDetailRecordsBeforeIncreasingViewsAndBuildingResponse() {
        // given
        prepareDetail()
        prepareMember()
        // when
        val result = requireNotNull(questionService.getQuestionDetail(1L, 7L))
        // then
        assertCommonDetail(result)
        assertThat(result.searchNum).isEqualTo(1L)
        assertThat(question.searchNum).isEqualTo(1L)
        assertThat(result.hasMine).isTrue()
        assertThat(result.hasLike).isTrue()
        verify(recentQuestionDomainService).saveRecentQuestion(author, "How", question)
    }

    private fun prepareDetail() {
        whenever(questionDomainService.findById(7L)).thenReturn(question)
        whenever(userDomainService.findByIdOrNull(1L)).thenReturn(author)
        whenever(questionImageManager.getQuestionImageResponses(eq(7L), any())).thenReturn(mutableListOf())
        whenever(questionItemManager.getQuestionItemResponses(eq(7L), any(), any())).thenReturn(mutableListOf())
        whenever(questionLikeDomainService.countByQuestionId(7L)).thenReturn(2L)
        whenever(commentDomainService.countByQuestionId(7L)).thenReturn(3L)
    }

    private fun prepareMember() {
        whenever(userDomainService.findById(1L)).thenReturn(author)
        whenever(closetDomainService.findAllByUserId(1L)).thenReturn(emptyList())
        whenever(questionLikeDomainService.existsByQuestionIdAndUserId(7L, 1L)).thenReturn(true)
        doAnswer {
            assertThat(question.searchNum).isZero()
            null
        }.whenever(recentQuestionDomainService).saveRecentQuestion(author, "How", question)
    }

    private fun assertCommonDetail(result: QuestionGetDetailResDto) {
        assertThat(result.qType).isEqualTo("How")
        assertThat(result.title).isEqualTo("title")
        assertThat(result.content).isEqualTo("body")
        assertThat(requireNotNull(result.user).id).isEqualTo(1L)
        assertThat(result.imgList).isEmpty()
        assertThat(result.itemList).isEmpty()
        assertThat(result.likeNum).isEqualTo(2L)
        assertThat(result.commentNum).isEqualTo(3L)
    }
}
