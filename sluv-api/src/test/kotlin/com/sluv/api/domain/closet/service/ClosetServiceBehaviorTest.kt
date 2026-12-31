package com.sluv.api.domain.closet.service

import com.sluv.api.closet.dto.request.ClosetRequest
import com.sluv.api.closet.service.ClosetService
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.exception.BasicClosetDeleteException
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.exception.UserNotMatchedException
import com.sluv.domain.user.service.UserDomainService
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class ClosetServiceBehaviorTest {
    @InjectMocks
    lateinit var service: ClosetService

    @Mock
    lateinit var userDomainService: UserDomainService

    @Mock
    lateinit var closetDomainService: ClosetDomainService

    @Mock
    lateinit var itemScrapDomainService: ItemScrapDomainService

    @Test
    fun deletesOwnedNonBasicClosetAfterItsScraps() {
        // given
        whenever(closetDomainService.findById(10L)).thenReturn(closet(1L, basic = false))

        // when
        service.deleteCloset(1L, 10L)

        // then
        val calls = inOrder(itemScrapDomainService, closetDomainService)
        calls.verify(itemScrapDomainService).deleteAllByClosetId(10L)
        calls.verify(closetDomainService).deleteById(10L)
        verifyNoInteractions(userDomainService)
    }

    @Test
    fun deniesDeletingAnotherUsersCloset() {
        // given
        whenever(closetDomainService.findById(10L)).thenReturn(closet(2L, basic = false))

        // when
        assertThrows(UserNotMatchedException::class.java) { service.deleteCloset(1L, 10L) }

        // then
        verifyNoInteractions(itemScrapDomainService)
        verify(closetDomainService, never()).deleteById(any<Long>())
    }

    @Test
    fun deniesDeletingBasicCloset() {
        // given
        whenever(closetDomainService.findById(10L)).thenReturn(closet(1L, basic = true))

        // when
        assertThrows(BasicClosetDeleteException::class.java) { service.deleteCloset(1L, 10L) }

        // then
        verifyNoInteractions(itemScrapDomainService)
        verify(closetDomainService, never()).deleteById(any<Long>())
    }

    @Test
    fun deniesChangingAnotherUsersClosetBeforeMapping() {
        // given
        whenever(closetDomainService.findById(10L)).thenReturn(closet(2L, basic = false))
        val request = ClosetRequest()

        // when
        assertThrows(UserNotMatchedException::class.java) { service.patchCloset(1L, 10L, request) }

        // then
        verify(closetDomainService, never()).changeClosetData(any(), any())
    }

    private fun closet(ownerId: Long, basic: Boolean): Closet {
        val owner = User.builder().id(ownerId).build()

        return Closet.builder().id(10L).user(owner).basicFlag(basic).build()
    }
}
