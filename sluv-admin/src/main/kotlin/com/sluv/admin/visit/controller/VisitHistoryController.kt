package com.sluv.admin.visit.controller

import com.sluv.admin.common.response.SuccessDataResponse
import com.sluv.admin.visit.dto.response.VisitHistoryCountResDto
import com.sluv.admin.visit.service.VisitHistoryService
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/backoffice/visit-history")
class VisitHistoryController(
    private val visitHistoryService: VisitHistoryService
) {
    @Operation(
        summary = "대시보드 - 일일 누적 접속자 수 조회.",
        description = "일일 누적 접속자 수를 조회한다.\n"
        + "1. 오늘 누적 접속자 수.\n"
        + "2. 어제 동시간 대비 누적 접속자 수 증가 퍼센트."
        + "3. 10일간 누적 접속자 수 그래프."
    )
    @GetMapping("/dailyCount")
    fun getVisitHistoryCount(): ResponseEntity<SuccessDataResponse<VisitHistoryCountResDto>> {
        val response = visitHistoryService.getVisitHistoryCount()
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }
}
