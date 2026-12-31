package com.sluv.api.domain.user.service

import com.sluv.api.celeb.dto.request.InterestedCelebPostRequest
import com.sluv.api.celeb.service.NewCelebService
import com.sluv.api.user.service.UserCelebService
import com.sluv.domain.celeb.entity.*
import com.sluv.domain.celeb.service.*
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserStatus
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.discord.WebHookService
import org.assertj.core.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class UserCelebServiceBehaviorTest {
    @InjectMocks lateinit var service: UserCelebService
    @Mock lateinit var userDomainService: UserDomainService
    @Mock lateinit var celebDomainService: CelebDomainService
    @Mock lateinit var newCelebDomainService: NewCelebDomainService
    @Mock lateinit var celebCategoryDomainService: CelebCategoryDomainService
    @Mock lateinit var interestedCelebDomainService: InterestedCelebDomainService
    @Mock lateinit var newCelebService: NewCelebService
    @Mock lateinit var webHookService: WebHookService
    private val user = User.builder().id(1L).userStatus(UserStatus.ACTIVE).build()
    private val celeb = Celeb.builder().id(11L).build()
    private val newCeleb = NewCeleb.builder().id(12L).celebName("new").build()

    @Test fun activeSelectionReplacesCelebsBeforeSavingWithoutSignup() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(celebDomainService.findById(11L)).thenReturn(celeb)
        whenever(newCelebService.postNewCelebByName("new")).thenReturn(newCeleb)
        val request = InterestedCelebPostRequest(listOf(11L), listOf("new"))
        // when
        service.postInterestedCeleb(1L, request)
        // then
        assertSelectedCelebs()
        verifyNoInteractions(webHookService)
        verify(userDomainService, never()).saveUser(any())
    }

    @Test fun pendingSelectionActivatesUserAfterSavingSelection() {
        // given
        user.changeUserStatus(UserStatus.PENDING_CELEB)
        whenever(userDomainService.findById(1L)).thenReturn(user)
        val request = InterestedCelebPostRequest(emptyList(), emptyList())
        // when
        service.postInterestedCeleb(1L, request)
        // then
        assertThat(user.userStatus).isEqualTo(UserStatus.ACTIVE)
        val calls = inOrder(interestedCelebDomainService, userDomainService, webHookService)
        calls.verify(userDomainService).findById(1L)
        calls.verify(interestedCelebDomainService).saveAll(emptyList())
        calls.verify(userDomainService).saveUser(user)
        calls.verify(webHookService).sendSingupMessage(user)
        calls.verifyNoMoreInteractions()
    }

    @Test fun nullIdListSkipsBothSelectionsUnderExistingGuard() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(user)
        val request = InterestedCelebPostRequest(null, listOf("new"))
        // when
        service.postInterestedCeleb(1L, request)
        // then
        verify(interestedCelebDomainService).deleteAllByUserId(1L)
        verify(interestedCelebDomainService).saveAll(emptyList())
        verifyNoInteractions(celebDomainService, newCelebService, webHookService)
    }

    @Test fun nonNullIdsAndNullNamesRetainFailureAfterReset() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(user)
        val request = InterestedCelebPostRequest(emptyList(), null)
        // when
        val failure = catchThrowable { service.postInterestedCeleb(1L, request) }
        // then
        assertThat(failure).isInstanceOf(NullPointerException::class.java)
        verify(interestedCelebDomainService).deleteAllByUserId(1L)
        verify(interestedCelebDomainService, never()).saveAll(any())
        verifyNoInteractions(webHookService)
    }

    private fun assertSelectedCelebs() {
        val saved = argumentCaptor<List<InterestedCeleb>>()
        val calls = inOrder(interestedCelebDomainService, celebDomainService, newCelebService)
        calls.verify(interestedCelebDomainService).deleteAllByUserId(1L)
        calls.verify(celebDomainService).findById(11L)
        calls.verify(newCelebService).postNewCelebByName("new")
        calls.verify(interestedCelebDomainService).saveAll(saved.capture())
        calls.verifyNoMoreInteractions()
        assertThat(saved.lastValue).hasSize(2)
        assertThat(saved.lastValue[0].celeb).isSameAs(celeb)
        assertThat(saved.lastValue[1].newCeleb).isSameAs(newCeleb)
    }
}
