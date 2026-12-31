package com.sluv.api.user.controller

import com.sluv.api.celeb.dto.request.InterestedCelebPostRequest
import com.sluv.api.celeb.dto.response.InterestedCelebCategoryResponse
import com.sluv.api.celeb.dto.response.InterestedCelebParentResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.user.service.UserCelebService
import com.sluv.common.annotation.CurrentUserId
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/user")
class UserCelebController(
    private val userCelebService: UserCelebService
) {

    @Operation(
        summary = "*현재 유저의 관심 샐럽을 카테고리를 기준으로 조회",
        description = "현재 유저를 기준으로 InterstedCeleb 테이블에서 일치하는 Celeb을 카테고리를 기준으로 검색"
    )
    @GetMapping("/celeb/category")
    fun getInterestedCelebByCategory(@CurrentUserId userId: Long?):
        ResponseEntity<SuccessDataResponse<List<InterestedCelebCategoryResponse>?>> {
        val response = userCelebService.getInterestedCelebByCategory(
            userId
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*현재 유저의 관심 샐럽을 등록순을 기준으로 조회",
        description = "현재 유저를 기준으로 InterstedCeleb 테이블에서 일치하는 Celeb을 등록순을 기준으로 검색"
    )
    @GetMapping("/celeb")
    fun getInterestedCelebByPostTime(@CurrentUserId userId: Long?):
        ResponseEntity<SuccessDataResponse<List<InterestedCelebParentResponse>?>> {
        val response = userCelebService.getInterestedCelebByPostTime(
            userId
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "특정 유저의 관심 샐럽을 등록순을 기준으로 조회",
        description = "특정 유저를 기준으로 InterstedCeleb 테이블에서 일치하는 Celeb을 등록순을 기준으로 검색"
    )
    @GetMapping("/{userId}/celeb")
    fun getTargetUserInterestedCelebByPostTime(@PathVariable("userId") userId: Long):
        ResponseEntity<SuccessDataResponse<List<InterestedCelebParentResponse>?>> {
        val response = userCelebService.getInterestedCelebByPostTime(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*특정 유저의 관심 샐럽을 카테고리를 기준으로 조회",
        description = "특정 유저를 기준으로 InterstedCeleb 테이블에서 일치하는 Celeb을 카테고리를 기준으로 검색"
    )
    @GetMapping("/{userId}/celeb/category")
    fun getTargetUserInterestedCelebByCategory(@PathVariable("userId") userId: Long):
        ResponseEntity<SuccessDataResponse<List<InterestedCelebCategoryResponse>?>> {
        val response = userCelebService.getInterestedCelebByCategory(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*유저의 관심 셀럽 업데이트", description = "User 토큰 필요")
    @PostMapping("/celeb")
    fun postInterestedCeleb(@CurrentUserId userId: Long?, @RequestBody dto: InterestedCelebPostRequest):
        ResponseEntity<SuccessResponse> {
        userCelebService.postInterestedCeleb(userId, dto)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }
}
