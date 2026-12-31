package com.sluv.api.item.controller

import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.item.dto.request.ItemEditReqDto
import com.sluv.api.item.dto.response.ItemEditReqResponseDto
import com.sluv.api.item.service.ItemEditReqService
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
@RequestMapping("/app/item")
class ItemEditController(
    private val itemEditReqService: ItemEditReqService
) {

    @Operation(summary = "*아이템 게시글 수정 요청", description = "User 토큰 필요")
    @PostMapping("/{itemId}/edit-req")
    fun postItemEdit(
        @CurrentUserId userId: Long?,
        @PathVariable(name = "itemId") itemId: Long,
        @RequestBody dto: ItemEditReqDto
    ): ResponseEntity<SuccessResponse> {
        itemEditReqService.postItemEdit(userId, itemId, dto)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*아이템 게시글 수정 요청", description = "User 토큰 필요")
    @GetMapping("/edit-req/{editReqId}")
    fun getItemEdit(@CurrentUserId userId: Long?, @PathVariable(name = "editReqId") editReqId: Long):
        ResponseEntity<SuccessDataResponse<ItemEditReqResponseDto>> {
        val response = itemEditReqService.getItemEdit(userId, editReqId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

}
