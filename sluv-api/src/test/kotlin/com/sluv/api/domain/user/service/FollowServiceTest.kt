package com.sluv.api.domain.user.service

import com.sluv.api.fixture.UserFixture.구글_유저_생성
import com.sluv.api.fixture.UserFixture.애플_유저_생성
import com.sluv.api.fixture.UserFixture.카카오_유저_생성
import com.sluv.api.user.service.FollowService
import com.sluv.domain.user.dto.UserSearchInfoDto
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserStatus
import com.sluv.domain.user.service.FollowDomainService
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.alarm.service.UserAlarmService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

@ExtendWith(MockitoExtension::class)
class FollowServiceTest {
    @InjectMocks lateinit var followService: FollowService
    @Mock lateinit var followDomainService: FollowDomainService
    @Mock lateinit var userDomainService: UserDomainService
    @Mock lateinit var userAlarmService: UserAlarmService

    private val nowUser = 카카오_유저_생성().toBuilder().id(1L).userStatus(UserStatus.ACTIVE).build()
    private val targetUser = 구글_유저_생성().toBuilder().id(2L).userStatus(UserStatus.ACTIVE).nickname("팔로위").build()
    private val listedUser = 애플_유저_생성().toBuilder().id(3L).userStatus(UserStatus.ACTIVE).nickname("팔로워").build()

    @Test fun saveUserFollowTest() {
        // given
        val follower = 애플_유저_생성().toBuilder().id(1L).build()
        val followee = 구글_유저_생성().toBuilder().id(2L).build()
        prepareFollow(follower, followee, hasFollow = false)
        // when
        followService.postUserFollow(follower.id, followee.id)
        // then
        verify(followDomainService).saveFollow(any())
        verify(userAlarmService).sendAlarmAboutFollow(any(), any())
    }

    @Test fun deleteUserFollowTest() {
        // given
        val follower = 애플_유저_생성().toBuilder().id(1L).build()
        val followee = 구글_유저_생성().toBuilder().id(2L).build()
        prepareFollow(follower, followee, hasFollow = true)
        // when
        followService.postUserFollow(follower.id, followee.id)
        // then
        verify(followDomainService).deleteFollow(eq(follower), eq(followee))
    }

    @Test fun getUserFollowerTest() {
        // given
        prepareSearchResponse("follower")
        whenever(userDomainService.getAllFollower(eq(targetUser.id), any()))
            .thenReturn(PageImpl(listOf(listedUser)))
        // when
        val result = requireNotNull(followService.getUserFollower(nowUser.id, targetUser.id, PageRequest.of(0, 1)))
        // then
        assertThat(requireNotNull(result.content)[0]).extracting("nickName").isEqualTo("팔로워")
    }

    @Test fun getUserFollowingTest() {
        // given
        prepareSearchResponse("followee")
        whenever(userDomainService.getAllFollowing(eq(targetUser.id), any()))
            .thenReturn(PageImpl(listOf(listedUser)))
        // when
        val result = requireNotNull(followService.getUserFollowing(nowUser.id, targetUser.id, PageRequest.of(0, 1)))
        // then
        assertThat(requireNotNull(result.content)[0]).extracting("nickName").isEqualTo("팔로워")
    }

    private fun prepareFollow(follower: User, followee: User, hasFollow: Boolean) {
        whenever(userDomainService.findById(eq(follower.id))).thenReturn(follower)
        whenever(userDomainService.findById(eq(followee.id))).thenReturn(followee)
        whenever(followDomainService.getFollowStatus(any(), any())).thenReturn(hasFollow)
    }

    private fun prepareSearchResponse(role: String) {
        val response = UserSearchInfoDto.of(listedUser, false, false)
        whenever(userDomainService.findById(eq(nowUser.id))).thenReturn(nowUser)
        whenever(followDomainService.getUserSearchInfoDto(eq(nowUser), any(), eq(role))).thenReturn(listOf(response))
    }
}
