package com.sluv.api.item.controller

import com.sluv.api.common.response.PaginationCountResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.item.dto.response.TempItemCountResDto
import com.sluv.api.item.dto.request.TempItemPostReqDto
import com.sluv.api.item.dto.response.TempItemPostResDto
import com.sluv.api.item.dto.response.TempItemResDto
import com.sluv.api.item.service.TempItemService
import com.sluv.common.annotation.CurrentUserId
import io.swagger.v3.oas.annotations.Operation
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/item/temp")
class TempItemController(
    private val tempItemService: TempItemService
) {

    @Operation(summary = "*임시저장 아이템 리스트 조회", description = "User 토큰 필요")
    @GetMapping("")
    fun getTempItemList(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationCountResponse<TempItemResDto>?>> {
        val response = tempItemService.getTempItemList(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*임시저장 아이템 갯수 조회", description = "User 토큰 필요")
    @GetMapping("/count")
    fun getTempItemCount(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<TempItemCountResDto>> {
        val response = tempItemService.countTempItemCount(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*Item 임시저장", description = "User 토큰 필요")
    @PostMapping("")
    fun postTempItem(@CurrentUserId userId: Long?, @RequestBody reqDto: TempItemPostReqDto):
        ResponseEntity<SuccessDataResponse<TempItemPostResDto>> {
        val response = TempItemPostResDto.from(tempItemService.postTempItem(userId, reqDto))
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "임시저장 아이템 선택삭제", description = "User 토큰 필요")
    @DeleteMapping("/{tempItemId}")
    fun deleteTempItem(@PathVariable tempItemId: Long): ResponseEntity<SuccessResponse> {
        tempItemService.deleteTempItem(tempItemId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*임시저장 아이템 전체삭제", description = "User 토큰 필요")
    @DeleteMapping("")
    fun deleteAllTempItem(@CurrentUserId userId: Long?): ResponseEntity<SuccessResponse> {
        tempItemService.deleteAllTempItem(userId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

}
