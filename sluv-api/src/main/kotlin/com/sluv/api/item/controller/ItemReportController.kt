package com.sluv.api.item.controller

import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.item.dto.request.ItemReportReqDto
import com.sluv.api.item.service.ItemReportService
import com.sluv.common.annotation.CurrentUserId
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/item")
class ItemReportController(
    private val itemReportService: ItemReportService
) {

    @Operation(summary = "*아이템 게시글 신고", description = "User 토큰 필요")
    @PostMapping("/{itemId}/report")
    fun postItemReport(
        @CurrentUserId userId: Long?,
        @PathVariable(name = "itemId") itemId: Long,
        @RequestBody dto: ItemReportReqDto
    ): ResponseEntity<SuccessResponse> {
        itemReportService.postItemReport(userId, itemId, dto)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

}
