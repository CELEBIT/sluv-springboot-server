package com.sluv.api.celeb.controller

import com.sluv.api.celeb.dto.response.CelebActivityResponse
import com.sluv.api.celeb.service.CelebActivityService
import com.sluv.api.common.response.SuccessDataResponse
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/celeb/activity")
class CelebActivityController(
    private val celebActivityService: CelebActivityService
) {

    @Operation(
        summary = "셀럽의 활동 목록 조회",
        description = "중복 이름을 가진 셀럽을 분류할 때 사용. [최신순으로 8개를 조회]"
    )
    @GetMapping("/{celebId}")
    fun getCelebActivity(@PathVariable("celebId") celebId: Long):
        ResponseEntity<SuccessDataResponse<List<CelebActivityResponse?>?>> {
        val response = celebActivityService.getCelebActivity(celebId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

}
