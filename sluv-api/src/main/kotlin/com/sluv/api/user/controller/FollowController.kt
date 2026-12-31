package com.sluv.api.user.controller

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.user.service.FollowService
import com.sluv.common.annotation.CurrentUserId
import com.sluv.domain.user.dto.UserSearchInfoDto
import io.swagger.v3.oas.annotations.Operation
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/user")
class FollowController(
    private val followService: FollowService
) {

    @Operation(summary = "*특정 유저를 등록한 팔로워들 조회", description = "User 토큰 필요. Pagination 적용")
    @GetMapping("/{userId}/follower")
    fun getUserFollower(@CurrentUserId userId: Long?, @PathVariable("userId") targetId: Long, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<UserSearchInfoDto>?>> {
        val response = followService.getUserFollower(userId, targetId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*특정 유저가 등록한 팔로잉 조회", description = "User 토큰 필요. Pagination 적용")
    @GetMapping("/{userId}/following")
    fun getUserFollowing(@CurrentUserId userId: Long?, @PathVariable("userId") targetId: Long, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<UserSearchInfoDto>?>> {
        val response = followService.getUserFollowing(
            userId, targetId,
            pageable
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*현재 유저를 등록한 팔로워들 조회", description = "User 토큰 필요. Pagination 적용")
    @GetMapping("/follower")
    fun getNowUserFollower(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<UserSearchInfoDto>?>> {
        val response = followService.getUserFollower(userId, userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*현재 유저가 등록한 팔로잉 조회", description = "User 토큰 필요. Pagination 적용")
    @GetMapping("/following")
    fun getNowUserFollowing(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<UserSearchInfoDto>?>> {
        val response = followService.getUserFollowing(userId, userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*유저 팔로우/팔로잉", description = "User 토큰 필요")
    @PostMapping("/{userId}/follow")
    fun postUserFollow(@CurrentUserId userId: Long?, @PathVariable(name = "userId") targetId: Long):
        ResponseEntity<SuccessResponse> {
        followService.postUserFollow(userId, targetId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

}
