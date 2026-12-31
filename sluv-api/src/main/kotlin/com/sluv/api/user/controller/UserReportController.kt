package com.sluv.api.user.controller

import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.user.dto.request.UserReportReqDto
import com.sluv.api.user.service.UserReportService
import com.sluv.common.annotation.CurrentUserId
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/user")
class UserReportController(
    private val userReportService: UserReportService
) {

    @Operation(summary = "*유저 신고하기", description = "User 토큰 필요")
    @PostMapping("/{userId}/report")
    fun postUserReport(
        @CurrentUserId userId: Long?,
        @PathVariable(name = "userId") targetId: Long,
        @RequestBody dto: UserReportReqDto
    ): ResponseEntity<SuccessResponse> {
        userReportService.postUserReport(userId, targetId, dto)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }
}
