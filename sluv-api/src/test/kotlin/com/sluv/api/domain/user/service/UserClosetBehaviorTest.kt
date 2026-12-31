package com.sluv.api.domain.user.service

import com.sluv.api.item.helper.ItemHelper
import com.sluv.api.item.service.ItemCacheService
import com.sluv.api.item.service.TempItemService
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.user.service.UserService
import com.sluv.api.user.service.UserWithdrawDataService
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.enums.ClosetStatus
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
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
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

@ExtendWith(MockitoExtension::class)
class UserClosetBehaviorTest {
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
    private val user = User.builder().id(1L).build()
    private val pageable = PageRequest.of(0, 1)

    @Test fun ownClosetUsesAllClosetsAndPreservesMappedItemCount() {
        // given
        val closet = Closet.builder().id(7L).name("private")
            .closetStatus(ClosetStatus.PRIVATE).build()
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(closetDomainService.getUserAllCloset(1L, pageable)).thenReturn(PageImpl(listOf(closet), pageable, 2))
        whenever(itemScrapDomainService.countByClosetId(7L)).thenReturn(3L)
        // when
        val result = requireNotNull(service.getUserCloset(1L, 1L, pageable))
        // then
        assertThat(result.content).hasSize(1)
        assertThat(requireNotNull(result.content)[0].id).isEqualTo(7L)
        assertThat(requireNotNull(result.content)[0].itemNum).isEqualTo(3L)
        assertThat(result.hasNext).isTrue()
        verify(closetDomainService, never()).getUserAllPublicCloset(anyOrNull(), anyOrNull())
    }

    @Test fun otherClosetUsesOnlyPublicClosets() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(closetDomainService.getUserAllPublicCloset(2L, pageable))
            .thenReturn(PageImpl(emptyList(), pageable, 0))
        // when
        val result = requireNotNull(service.getUserCloset(1L, 2L, pageable))
        // then
        assertThat(result.content).isEmpty()
        assertThat(result.hasNext).isFalse()
        verify(closetDomainService, never()).getUserAllCloset(anyOrNull(), anyOrNull())
        verifyNoInteractions(itemScrapDomainService)
    }
}
