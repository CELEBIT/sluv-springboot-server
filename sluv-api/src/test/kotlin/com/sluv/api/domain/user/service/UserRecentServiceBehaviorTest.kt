package com.sluv.api.domain.user.service

import com.sluv.api.common.response.PaginationCountResponse
import com.sluv.api.user.service.UserRecentService
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.item.entity.*
import com.sluv.domain.item.service.*
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.*
import com.sluv.domain.question.exception.QuestionTypeNotFoundException
import com.sluv.domain.question.service.*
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
class UserRecentServiceBehaviorTest {
    @InjectMocks lateinit var service: UserRecentService
    @Mock lateinit var itemDomainService: ItemDomainService
    @Mock lateinit var itemImgDomainService: ItemImgDomainService
    @Mock lateinit var questionImgDomainService: QuestionImgDomainService
    @Mock lateinit var questionItemDomainService: QuestionItemDomainService
    @Mock lateinit var questionLikeDomainService: QuestionLikeDomainService
    @Mock lateinit var recentQuestionDomainService: RecentQuestionDomainService
    @Mock lateinit var questionRecommendCategoryDomainService: QuestionRecommendCategoryDomainService
    @Mock lateinit var commentDomainService: CommentDomainService
    @Mock lateinit var userDomainService: UserDomainService
    @Mock lateinit var userBlockDomainService: UserBlockDomainService
    private val user = User.builder().id(1L).build()
    private val how = QuestionHowabout.builder().id(1L).user(user).build()
    private val find = QuestionFind.builder().id(2L).user(user)
        .celeb(Celeb.builder().id(11L).celebNameKr("found").build()).build()
    private val buy = QuestionBuy.builder().id(3L).user(user).build()
    private val recommend = QuestionRecommend.builder().id(4L).user(user).build()
    private val pageable = PageRequest.of(0, 4)

    @Test fun mapsRecentQuestionTypesWithoutChangingPageOrMediaSelection() {
        // given
        preparePage(listOf(how, find, buy, recommend), 5)
        prepareCounts()
        prepareMedia()
        // when
        val result = service.getUserRecentQuestion(1L, pageable)
        // then
        assertPage(result)
        assertMedia(requireNotNull(result.content))
        assertReadScope()
    }

    @Test fun emptyRecentPageDoesNotLoadQuestionRelations() {
        // given
        preparePage(emptyList(), 0)
        // when
        val result = service.getUserRecentQuestion(1L, pageable)
        // then
        assertThat(result.content).isEmpty()
        assertThat(result.hasNext).isFalse()
        assertThat(result.countNum).isZero()
        verifyNoInteractions(questionImgDomainService, questionItemDomainService, itemImgDomainService,
            questionRecommendCategoryDomainService, questionLikeDomainService, commentDomainService)
    }

    @Test fun unsupportedQuestionTypeFailsBeforeLoadingRelations() {
        // given
        preparePage(listOf(Question()), 1)
        // when
        val failure = catchThrowable { service.getUserRecentQuestion(1L, pageable) }
        // then
        assertThat(failure).isInstanceOf(QuestionTypeNotFoundException::class.java)
        verifyNoInteractions(questionImgDomainService, questionItemDomainService, itemImgDomainService,
            questionRecommendCategoryDomainService, questionLikeDomainService, commentDomainService)
        verify(userDomainService, never()).findByIdOrNull(anyOrNull())
    }

    private fun preparePage(content: List<Question>, total: Long) {
        val blocked = User.builder().id(9L).build()
        val block = UserBlock.builder().user(user).blockedUser(blocked).build()
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(listOf(block))
        whenever(recentQuestionDomainService.getUserAllRecentQuestion(user, listOf(9L), pageable))
            .thenReturn(PageImpl(content, pageable, total))
    }

    private fun prepareCounts() {
        whenever(userDomainService.findByIdOrNull(1L)).thenReturn(user)
        for (id in 1L..4L) {
            whenever(questionLikeDomainService.countByQuestionId(id)).thenReturn(2L)
            whenever(commentDomainService.countByQuestionId(id)).thenReturn(3L)
        }
    }

    private fun prepareMedia() {
        val image = QuestionImg.builder().question(buy).imgUrl("question.jpg").sortOrder(1).build()
        val item = Item.builder().id(55L).build()
        val questionItem = QuestionItem.builder().question(buy).item(item).sortOrder(2).build()
        val mainImage = ItemImg.builder().item(item).itemImgUrl("item.jpg").sortOrder(5).build()
        whenever(questionImgDomainService.findAllByQuestionId(3L)).thenReturn(listOf(image))
        whenever(questionItemDomainService.findAllByQuestionId(3L)).thenReturn(listOf(questionItem))
        whenever(itemImgDomainService.findMainImg(55L)).thenReturn(mainImage)
        whenever(questionRecommendCategoryDomainService.findAllByQuestionId(4L)).thenReturn(listOf(
            QuestionRecommendCategory.toEntity(recommend, "outer"), QuestionRecommendCategory.toEntity(recommend, "shirt")))
    }

    private fun assertPage(result: PaginationCountResponse<QuestionSimpleResDto>) {
        assertThat(result.content).extracting("qType").containsExactly("How", "Find", "Buy", "Recommend")
        assertThat(result.content).extracting("id").containsExactly(1L, 2L, 3L, 4L)
        assertThat(result.page).isZero()
        assertThat(result.hasNext).isTrue()
        assertThat(result.countNum).isEqualTo(5L)
        for (response in requireNotNull(result.content)) {
            assertThat(response.user.id).isEqualTo(1L)
            assertThat(response.likeNum).isEqualTo(2L)
            assertThat(response.commentNum).isEqualTo(3L)
        }
    }

    private fun assertMedia(responses: List<QuestionSimpleResDto>) {
        assertThat(responses[0].imgList).isNull()
        assertThat(responses[0].itemImgList).isNull()
        assertThat(responses[0].categoryName).isNull()
        assertThat(responses[1].celebName).isEqualTo("found")
        assertThat(responses[1].imgList).isNull()
        assertThat(responses[2].imgList).extracting("imgUrl", "sortOrder").containsExactly(tuple("question.jpg", 1L))
        assertThat(responses[2].itemImgList).extracting("imgUrl", "sortOrder").containsExactly(tuple("item.jpg", 5L))
        assertThat(responses[2].categoryName).isNull()
        assertThat(responses[3].categoryName).containsExactly("outer", "shirt")
        assertThat(responses[3].imgList).isNull()
        assertThat(responses[3].itemImgList).isNull()
    }

    private fun assertReadScope() {
        verify(questionImgDomainService).findAllByQuestionId(3L)
        verify(questionItemDomainService).findAllByQuestionId(3L)
        verify(itemImgDomainService).findMainImg(55L)
        verify(questionRecommendCategoryDomainService).findAllByQuestionId(4L)
        verifyNoMoreInteractions(questionImgDomainService, questionItemDomainService, itemImgDomainService,
            questionRecommendCategoryDomainService)
    }
}
