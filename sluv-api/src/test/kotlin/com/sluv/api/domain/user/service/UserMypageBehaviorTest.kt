package com.sluv.api.domain.user.service

import com.sluv.api.item.helper.ItemHelper
import com.sluv.api.item.service.ItemCacheService
import com.sluv.api.item.service.TempItemService
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.user.dto.response.UserMypageResDto
import com.sluv.api.user.service.UserService
import com.sluv.api.user.service.UserWithdrawDataService
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.comment.enums.CommentStatus
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.ItemImg
import com.sluv.domain.item.enums.ItemStatus
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
import com.sluv.domain.question.enums.QuestionStatus
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.FollowDomainService
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import com.sluv.domain.user.service.UserWithdrawDomainService
import com.sluv.infra.discord.WebHookService
import org.assertj.core.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class UserMypageBehaviorTest {
    @InjectMocks lateinit var service: UserService
    @Mock lateinit var userDomainService: UserDomainService
    @Mock lateinit var followDomainService: FollowDomainService
    @Mock lateinit var itemDomainService: ItemDomainService
    @Mock lateinit var questionDomainService: QuestionDomainService
    @Mock lateinit var commentDomainService: CommentDomainService
    @Mock lateinit var itemImgDomainService: ItemImgDomainService
    @Mock lateinit var itemScrapDomainService: ItemScrapDomainService
    @Mock lateinit var closetDomainService: ClosetDomainService
    @Mock lateinit var userWithdrawDomainService: UserWithdrawDomainService
    @Mock lateinit var userBlockDomainService: UserBlockDomainService
    @Mock lateinit var itemHelper: ItemHelper
    @Mock lateinit var questionResponseAssembler: QuestionResponseAssembler
    @Mock lateinit var itemCacheService: ItemCacheService
    @Mock lateinit var webHookService: WebHookService
    @Mock lateinit var userWithdrawDataService: UserWithdrawDataService
    @Mock lateinit var tempItemService: TempItemService
    private val viewer = User.builder().id(1L).build()
    private val target = User.builder().id(2L).build()
    @Test fun ownMypageIncludesActivityBeforeLoadingSocialStatus() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(viewer)
        prepareOwnActivity()
        prepareSocial(viewer, follows = false, blocks = false)
        // when
        val result = requireNotNull(service.getUserMypage(1L, null))
        // then
        assertThat(requireNotNull(result.userInfo).id).isEqualTo(1L)
        assertThat(result.itemCount).isEqualTo(4L)
        assertThat(result.communityCount).isEqualTo(5L)
        assertThat(result.imgList).containsExactly("main.jpg")
        assertSocial(result, follows = false, blocks = false)
        verifyOwnReadOrder()
    }

    @Test fun explicitTargetOmitsActivityAndKeepsTargetSocialStatus() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(viewer)
        whenever(userDomainService.findById(2L)).thenReturn(target)
        prepareSocial(target, follows = true, blocks = true)
        // when
        val result = requireNotNull(service.getUserMypage(1L, 2L))
        // then
        assertThat(requireNotNull(result.userInfo).id).isEqualTo(2L)
        assertThat(result.itemCount).isNull()
        assertThat(result.communityCount).isNull()
        assertThat(result.imgList).isNull()
        assertSocial(result, follows = true, blocks = true)
        verifyNoInteractions(questionDomainService, commentDomainService, itemDomainService, itemImgDomainService)
    }

    private fun prepareOwnActivity() {
        val item = Item.builder().id(11L).build()
        val image = ItemImg.builder().item(item).itemImgUrl("main.jpg").build()
        whenever(questionDomainService.countByUserIdAndQuestionStatus(1L, QuestionStatus.ACTIVE)).thenReturn(2L)
        whenever(commentDomainService.countCommentByUserIdInActiveQuestion(1L, CommentStatus.ACTIVE)).thenReturn(3L)
        whenever(itemDomainService.getRecentTop2Item(viewer)).thenReturn(listOf(item))
        whenever(itemImgDomainService.findMainImg(11L)).thenReturn(image)
        whenever(itemDomainService.countByUserIdAndItemStatus(1L, ItemStatus.ACTIVE)).thenReturn(4L)
    }

    private fun prepareSocial(targetUser: User, follows: Boolean, blocks: Boolean) {
        whenever(followDomainService.getFollowStatus(viewer, targetUser.id)).thenReturn(follows)
        whenever(followDomainService.getFollowerCount(targetUser)).thenReturn(6L)
        whenever(followDomainService.getFollowingCount(targetUser)).thenReturn(7L)
        whenever(userBlockDomainService.getBlockStatus(viewer, targetUser)).thenReturn(blocks)
    }

    private fun assertSocial(result: UserMypageResDto, follows: Boolean, blocks: Boolean) {
        assertThat(result.followStatus).isEqualTo(follows)
        assertThat(result.blockStatus).isEqualTo(blocks)
        assertThat(result.followerCount).isEqualTo(6L)
        assertThat(result.followingCount).isEqualTo(7L)
    }

    private fun verifyOwnReadOrder() {
        val calls = inOrder(questionDomainService, commentDomainService, itemDomainService,
            itemImgDomainService, followDomainService, userBlockDomainService)
        calls.verify(questionDomainService).countByUserIdAndQuestionStatus(1L, QuestionStatus.ACTIVE)
        calls.verify(commentDomainService).countCommentByUserIdInActiveQuestion(1L, CommentStatus.ACTIVE)
        calls.verify(itemDomainService).getRecentTop2Item(viewer)
        calls.verify(itemImgDomainService).findMainImg(11L)
        calls.verify(itemDomainService).countByUserIdAndItemStatus(1L, ItemStatus.ACTIVE)
        calls.verify(followDomainService).getFollowStatus(viewer, 1L)
        calls.verify(followDomainService).getFollowerCount(viewer)
        calls.verify(followDomainService).getFollowingCount(viewer)
        calls.verify(userBlockDomainService).getBlockStatus(viewer, viewer)
        calls.verifyNoMoreInteractions()
    }
}
