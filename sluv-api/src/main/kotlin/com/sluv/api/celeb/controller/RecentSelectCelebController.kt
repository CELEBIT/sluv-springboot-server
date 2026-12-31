package com.sluv.api.celeb.controller

import com.sluv.api.celeb.dto.request.RecentSelectCelebRequest
import com.sluv.api.celeb.dto.response.RecentSelectCelebResponse
import com.sluv.api.celeb.service.CelebService
import com.sluv.api.celeb.service.RecentSelectCelebService
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.common.annotation.CurrentUserId
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/celeb/recent")
class RecentSelectCelebController(
    private val celebService: CelebService,
    private val recentSelectCelebService: RecentSelectCelebService
) {

    @Operation(summary = "*최근 선택한 Celeb 조회", description = "User 토큰 필요. 최근 선택한 20개 조회.")
    @GetMapping("")
    fun getRecentSelectCeleb(@CurrentUserId userId: Long?):
        ResponseEntity<SuccessDataResponse<List<RecentSelectCelebResponse?>?>> {
        val response = celebService.getUserRecentSelectCeleb(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*최근 선택한 셀럽 등록", description = "User 토큰 필요.")
    @PostMapping("")
    fun postRecentSelectCeleb(@CurrentUserId userId: Long?, @RequestBody request: RecentSelectCelebRequest):
        ResponseEntity<SuccessResponse> {
        recentSelectCelebService.postRecentSelectCeleb(userId, request)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*유저가 최근 선택한 셀럽 모두 삭제", description = "User 토큰 필요.")
    @DeleteMapping("")
    fun deleteAllRecentSelectCeleb(@CurrentUserId userId: Long?): ResponseEntity<SuccessResponse> {
        recentSelectCelebService.deleteAllRecentSelectCeleb(userId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*유저의 특정 [최근 선택한 셀럽] 삭제", description = "User 토큰 필요.")
    @DeleteMapping("/{celebId}")
    fun deleteRecentSelectCeleb(
        @CurrentUserId userId: Long?,
        @PathVariable("celebId") celebId: Long,
        @RequestParam("flag") flag: String
    ): ResponseEntity<SuccessResponse> {
        recentSelectCelebService.deleteRecentSelectCeleb(userId, celebId, flag)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

}
