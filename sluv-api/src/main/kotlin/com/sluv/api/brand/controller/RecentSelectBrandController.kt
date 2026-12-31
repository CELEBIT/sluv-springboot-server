package com.sluv.api.brand.controller

import com.sluv.api.brand.dto.request.RecentSelectBrandRequest
import com.sluv.api.brand.dto.response.RecentSelectBrandResponse
import com.sluv.api.brand.service.RecentSelectBrandService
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
@RequestMapping("/app/brand/recent")
class RecentSelectBrandController(
    private val recentSelectBrandService: RecentSelectBrandService
) {
    @Operation(summary = "*최근 선택한 브랜드 검색", description = "최근 선택한 브랜드을 검색")
    @GetMapping("")
    fun getRecentSelectBrand(@CurrentUserId userId: Long?):
        ResponseEntity<SuccessDataResponse<List<RecentSelectBrandResponse>>> {
        val response = recentSelectBrandService.findRecentSelectBrand(userId)
        val body = SuccessDataResponse.from(response)
        return ResponseEntity.ok().body(body)
    }

    @Operation(summary = "*최근 선택한 브랜드 등록", description = "User 토큰 필요")
    @PostMapping("")
    fun postRecentSelectBrand(@CurrentUserId userId: Long?, @RequestBody request: RecentSelectBrandRequest):
        ResponseEntity<SuccessResponse> {
        recentSelectBrandService.postRecentSelectBrand(userId, request)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*유저가 최근 선택한 브랜드 모두 삭제", description = "User 토큰 필요")
    @DeleteMapping("")
    fun deleteAllRecentSelectBrand(@CurrentUserId userId: Long?): ResponseEntity<SuccessResponse> {
        recentSelectBrandService.deleteAllRecentSelectBrand(userId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*유저의 특정 [최근 선택한 브랜드] 삭제", description = "User 토큰 필요")
    @DeleteMapping("/{brandId}")
    fun deleteRecentSelectBrand(
        @CurrentUserId userId: Long?,
        @PathVariable("brandId") brandId: Long?,
        @RequestParam("flag") flag: String,
    ): ResponseEntity<SuccessResponse> {
        recentSelectBrandService.deleteRecentSelectBrand(userId, brandId, flag)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }
}
