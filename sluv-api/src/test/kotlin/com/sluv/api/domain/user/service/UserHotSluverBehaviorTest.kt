package com.sluv.api.domain.user.service

import com.sluv.api.item.helper.ItemHelper
import com.sluv.api.item.service.ItemCacheService
import com.sluv.api.item.service.TempItemService
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.user.service.UserService
import com.sluv.api.user.service.UserWithdrawDataService
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.entity.UserBlock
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
class UserHotSluverBehaviorTest {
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
    private val viewer = User.builder().id(1L).nickname("viewer").build()
    private val target = User.builder().id(2L).nickname("target").build()

    @Test fun newCelebUsesCurrentUserWithoutHotUserQuery() {
        // given
        prepareViewer()
        whenever(followDomainService.getFollowStatus(viewer, 1L)).thenReturn(false)
        // when
        val result = service.getHotSluver(1L, 11L, true)
        // then
        assertThat(result).hasSize(1)
        assertThat(result[0].id).isEqualTo(1L)
        assertThat(result[0].isMine).isTrue()
        assertThat(result[0].followStatus).isFalse()
        verify(userDomainService, never()).getHotSluver(anyOrNull(), anyOrNull())
    }

    @Test fun officialCelebUsesBlockedUsersAndTargetFollowStatus() {
        // given
        prepareViewer()
        whenever(userDomainService.getHotSluver(11L, listOf(9L))).thenReturn(listOf(target))
        whenever(followDomainService.getFollowStatus(viewer, 2L)).thenReturn(true)
        // when
        val result = service.getHotSluver(1L, 11L, null)
        // then
        assertThat(result).hasSize(1)
        assertThat(result[0].id).isEqualTo(2L)
        assertThat(result[0].isMine).isFalse()
        assertThat(result[0].followStatus).isTrue()
        verify(userDomainService).getHotSluver(11L, listOf(9L))
    }

    @Test fun anonymousNewCelebRetainsExistingNullFailure() {
        // given
        whenever(userDomainService.findByIdOrNull(null)).thenReturn(null)
        // when
        val failure = catchThrowable { service.getHotSluver(null, 11L, true) }
        // then
        assertThat(failure).isInstanceOf(NullPointerException::class.java)
        verify(userDomainService, never()).getHotSluver(anyOrNull(), anyOrNull())
        verifyNoInteractions(userBlockDomainService, followDomainService)
    }

    private fun prepareViewer() {
        val blocked = User.builder().id(9L).build()
        val block = UserBlock.builder().user(viewer).blockedUser(blocked).build()
        whenever(userDomainService.findByIdOrNull(1L)).thenReturn(viewer)
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(listOf(block))
    }
}
