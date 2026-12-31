package com.sluv.api.user.service

import com.sluv.api.common.response.PaginationResponse
import com.sluv.domain.user.dto.UserSearchInfoDto
import com.sluv.domain.user.entity.Follow
import com.sluv.domain.user.service.FollowDomainService
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.alarm.service.UserAlarmService
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class FollowService(
    private val userDomainService: UserDomainService,
    private val followDomainService: FollowDomainService,
    private val userAlarmService: UserAlarmService
) {

    @Transactional
    fun postUserFollow(userId: Long?, targetId: Long?) {
        val user = userDomainService.findById(userId)
        // target이 될 유저 검색
        val targetUser = userDomainService.findById(targetId)

        // Follow 여부 확인.
        val followStatus = followDomainService.getFollowStatus(user, targetUser.id)

        when {
            followStatus -> {
                followDomainService.deleteFollow(user, targetUser)
            }

            else -> {
                // Follow 정보 등록.
                followDomainService.saveFollow(Follow.toEntity(user, targetUser))
                userAlarmService.sendAlarmAboutFollow(user.id, targetUser.id)
            }
        }

    }

    @Transactional(readOnly = true)
    fun getUserFollower(userId: Long?, targetId: Long?, pageable: Pageable?): PaginationResponse<UserSearchInfoDto>? {
        val user = userDomainService.findById(userId)
        // Follower 들 조회
        val followerPage = userDomainService.getAllFollower(targetId, pageable)

        // UserSearchInfoDto로 가공
        val content =
            followDomainService.getUserSearchInfoDto(user, followerPage.content, "follower")

        return PaginationResponse.of(followerPage, content)
    }

    @Transactional(readOnly = true)
    fun getUserFollowing(userId: Long?, targetId: Long?, pageable: Pageable?): PaginationResponse<UserSearchInfoDto>? {
        val user = userDomainService.findById(userId)

        // Following 들 조회
        val followerPage = userDomainService.getAllFollowing(targetId, pageable)

        // UserSearchInfoDto로 가공
        val content =
            followDomainService.getUserSearchInfoDto(user, followerPage.content, "followee")

        return PaginationResponse.of(followerPage, content)
    }

}
