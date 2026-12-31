package com.sluv.api.domain.closet.service

import com.sluv.api.closet.dto.request.ClosetItemSelectRequest
import com.sluv.api.closet.service.ClosetItemService
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.enums.ClosetStatus
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.ItemScrap
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.exception.UserNotMatchedException
import com.sluv.domain.user.service.UserDomainService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.NullSource
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.test.util.ReflectionTestUtils

@ExtendWith(MockitoExtension::class)
class ClosetItemServiceBehaviorTest {
    @InjectMocks
    lateinit var service: ClosetItemService
    @Mock
    lateinit var userDomainService: UserDomainService
    @Mock
    lateinit var itemDomainService: ItemDomainService
    @Mock
    lateinit var itemScrapDomainService: ItemScrapDomainService
    @Mock
    lateinit var closetDomainService: ClosetDomainService

    @Test
    fun allowsAnonymousPublicDetail() {
        // given
        val closet = closet(10L, 1L, ClosetStatus.PUBLIC)
        val pageable = PageRequest.of(0, 2)
        whenever(closetDomainService.findById(10L)).thenReturn(closet)
        whenever(itemDomainService.getClosetItems(closet, pageable)).thenReturn(Page.empty(pageable))

        // when
        val response = requireNotNull(service.getClosetDetails(null, 10L, pageable))

        // then
        assertThat(response.id).isEqualTo(10L)
        assertThat(response.content).isEmpty()
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = [2L])
    fun deniesPrivateDetailToNonOwner(userId: Long?) {
        // given
        val closet = closet(10L, 1L, ClosetStatus.PRIVATE)
        whenever(closetDomainService.findById(10L)).thenReturn(closet)
        val pageable = PageRequest.of(0, 2)

        // when
        val error = assertThrows(UserNotMatchedException::class.java) { service.getClosetDetails(userId, 10L, pageable) }

        // then
        assertThat(error).isInstanceOf(UserNotMatchedException::class.java)
        verifyNoInteractions(itemDomainService, itemScrapDomainService)
    }

    @Test
    fun scrapsItemIntoOwnedCloset() {
        // given
        val item = Item.builder().id(100L).build()
        val closet = closet(10L, 1L, ClosetStatus.PUBLIC)
        whenever(itemDomainService.findById(100L)).thenReturn(item)
        whenever(closetDomainService.findById(10L)).thenReturn(closet)
        val saved = ItemScrap.builder().id(7L).build()
        whenever(itemScrapDomainService.saveItemScrap(item, closet)).thenReturn(saved)

        // when
        service.postItemScrapToCloset(1L, 100L, 10L)

        // then
        verify(itemScrapDomainService).saveItemScrap(item, closet)
    }

    @Test
    fun deniesScrapIntoAnotherUsersPublicCloset() {
        // given
        whenever(itemDomainService.findById(100L)).thenReturn(Item.builder().id(100L).build())
        whenever(closetDomainService.findById(10L)).thenReturn(closet(10L, 1L, ClosetStatus.PUBLIC))

        // when
        val error = assertThrows(UserNotMatchedException::class.java) { service.postItemScrapToCloset(2L, 100L, 10L) }

        // then
        assertThat(error).isInstanceOf(UserNotMatchedException::class.java)
        verifyNoInteractions(itemScrapDomainService)
    }

    @Test
    fun removesSelectedItemsInRequestedOrder() {
        // given
        whenever(closetDomainService.findById(10L)).thenReturn(closet(10L, 1L, ClosetStatus.PUBLIC))
        val request = selection()

        // when
        service.removeSelectItemInCloset(1L, 10L, request)

        // then
        val calls = inOrder(itemScrapDomainService)
        calls.verify(itemScrapDomainService).deleteByClosetIdAndItemId(10L, 100L)
        calls.verify(itemScrapDomainService).deleteByClosetIdAndItemId(10L, 200L)
    }

    @Test
    fun loadsAllScrapsBeforeChangingTheirCloset() {
        // given
        val from = closet(10L, 1L, ClosetStatus.PUBLIC)
        val to = closet(20L, 1L, ClosetStatus.PUBLIC)
        val scraps = prepareMove(from, to)

        // when
        service.moveItemInCloset(1L, 10L, 20L, selection())

        // then
        assertThat(scraps).allSatisfy { scrap -> assertThat(scrap.closet).isSameAs(to) }
        val calls = inOrder(itemScrapDomainService)
        calls.verify(itemScrapDomainService).findByClosetIdAndItemId(10L, 100L)
        calls.verify(itemScrapDomainService).findByClosetIdAndItemId(10L, 200L)
    }

    @ParameterizedTest
    @ValueSource(booleans = [true, false])
    fun deniesMoveWhenEitherClosetBelongsToAnotherUser(fromOwned: Boolean) {
        // given
        val (fromOwner, toOwner) = when {
            fromOwned -> 1L to 2L
            else -> 2L to 1L
        }
        whenever(closetDomainService.findById(10L)).thenReturn(closet(10L, fromOwner, ClosetStatus.PUBLIC))
        whenever(closetDomainService.findById(20L)).thenReturn(closet(20L, toOwner, ClosetStatus.PUBLIC))
        val request = selection()

        // when
        val error = assertThrows(UserNotMatchedException::class.java) { service.moveItemInCloset(1L, 10L, 20L, request) }

        // then
        assertThat(error).isInstanceOf(UserNotMatchedException::class.java)
        verifyNoInteractions(itemScrapDomainService)
    }

    private fun closet(id: Long, ownerId: Long, status: ClosetStatus): Closet {
        val owner = User.builder().id(ownerId).build()
        return Closet.builder().id(id).user(owner).closetStatus(status).name("closet").build()
    }

    private fun selection(): ClosetItemSelectRequest {
        val request = ClosetItemSelectRequest()
        ReflectionTestUtils.setField(request, "itemList", listOf(100L, 200L))
        return request
    }

    private fun prepareMove(from: Closet, to: Closet): List<ItemScrap> {
        val first = ItemScrap.builder().id(1L).closet(from).build()
        val second = ItemScrap.builder().id(2L).closet(from).build()
        whenever(closetDomainService.findById(10L)).thenReturn(from)
        whenever(closetDomainService.findById(20L)).thenReturn(to)
        whenever(itemScrapDomainService.findByClosetIdAndItemId(10L, 100L)).thenReturn(first)
        whenever(itemScrapDomainService.findByClosetIdAndItemId(10L, 200L)).thenAnswer { _ ->
            assertThat(first.closet).isSameAs(from)
            second
        }

        return listOf(first, second)
    }
}
