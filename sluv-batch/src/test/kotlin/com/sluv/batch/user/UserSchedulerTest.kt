package com.sluv.batch.user

import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserStatus
import com.sluv.domain.user.repository.UserRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.transaction.annotation.Transactional

class UserSchedulerTest {
    private val repository = mock<UserRepository>()
    private val scheduler = UserScheduler(repository)

    @Test
    fun anonymizesDeletedUsersAndPreservesTheirOrder() {
        // given
        whenever(repository.getDeletedUsersAfter7Days()).thenReturn(listOf(user(7L, "first"), user(8L, "second")))
        // when
        scheduler.replaceDeletedUserData()
        // then
        val captor = argumentCaptor<List<User>>()
        verify(repository).saveAll(captor.capture())
        val saved = captor.firstValue
        assertEquals(listOf(7L, 8L), saved.map { it.id })
        assertAnonymized(saved[0], "first")
        assertAnonymized(saved[1], "second")
        assertThrows(UnsupportedOperationException::class.java) {
            (saved as MutableList<User>).add(user(9L, "third"))
        }
    }

    @Test
    fun savesAnEmptyUnmodifiableList() {
        // given
        whenever(repository.getDeletedUsersAfter7Days()).thenReturn(emptyList())
        // when
        scheduler.replaceDeletedUserData()
        // then
        val captor = argumentCaptor<List<User>>()
        verify(repository).saveAll(captor.capture())
        assertEquals(emptyList<User>(), captor.firstValue)
        assertThrows(UnsupportedOperationException::class.java) {
            (captor.firstValue as MutableList<User>).add(user(9L, "third"))
        }
    }

    @Test
    fun doesNotSaveWhenANicknameIsMissing() {
        // given
        whenever(repository.getDeletedUsersAfter7Days()).thenReturn(listOf(user(7L, null)))
        // when
        assertThrows(NullPointerException::class.java) { scheduler.replaceDeletedUserData() }
        // then
        verify(repository, never()).saveAll(any<List<User>>())
    }

    @Test
    fun keepsMidnightScheduleAndTransaction() {
        // given
        val method = UserScheduler::class.java.getMethod("replaceDeletedUserData")
        // when
        val schedule = method.getAnnotation(Scheduled::class.java)
        // then
        assertEquals("0 0 0 * * *", schedule.cron)
        assertNotNull(method.getAnnotation(Transactional::class.java))
    }

    private fun user(id: Long, nickname: String?): User =
        User.builder().id(id).nickname(nickname).email("original@example.test")
            .snsType(SnsType.KAKAO).profileImgUrl("profile").fcmToken("test-token")
            .userStatus(UserStatus.DELETED).termsStatus(true).alarmStatus(false).build()

    private fun assertAnonymized(user: User, nickname: String) {
        val hash = nickname.hashCode().toString()
        assertEquals("$hash@$hash-withdraw.sluv", user.email)
        assertNull(user.nickname)
        assertNull(user.profileImgUrl)
        assertNull(user.fcmToken)
        assertEquals(SnsType.KAKAO, user.snsType)
        assertEquals(UserStatus.DELETED, user.userStatus)
        assertEquals(true, user.termsStatus)
        assertEquals(false, user.alarmStatus)
    }
}
