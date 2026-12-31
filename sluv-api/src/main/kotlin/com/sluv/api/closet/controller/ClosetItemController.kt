package com.sluv.api.closet.controller

import com.sluv.api.closet.dto.request.ClosetItemSelectRequest
import com.sluv.api.closet.dto.response.ClosetDetailResponse
import com.sluv.api.closet.service.ClosetItemService
import com.sluv.api.common.response.SuccessResponse
import com.sluv.common.annotation.CurrentUserId
import com.sluv.domain.item.dto.ItemSimpleDto
import io.swagger.v3.oas.annotations.Operation
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/closet")
class ClosetItemController(
    private val closetItemService: ClosetItemService
) {

    @Operation(
        summary = "*옷장 상세조회",
        description = "User 토큰 필요. Pagination 적용. 가장 최근 Scrap 한 순서대로 정렬."
    )
    @GetMapping("/{closetId}")
    fun getClosetDetails(@CurrentUserId userId: Long?, @PathVariable("closetId") closetId: Long, pageable: Pageable?):
        ResponseEntity<ClosetDetailResponse<ItemSimpleDto>> {

        return ResponseEntity.ok().body(closetItemService.getClosetDetails(userId, closetId, pageable))
    }

    /**
     * 일단 1개의 아이템은 유저당 1개의 옷장에만 저장 가능 A유저가 가지고 있는 1번 2번 옷장에 저장 불가. 1번 혹은 2번에만 저장 가능 기획에 따라 변경 가능 - 24.01.10
     */
    @Operation(
        summary = "*옷장에 아이템 스크랩(저장하기)",
        description = "User 토큰 필요. 유저당 아이템 1개만 저장 가능)"
    )
    @PostMapping("/{itemId}/scrap/{closetId}")
    fun postItemScrapToCloset(
        @CurrentUserId userId: Long?,
        @PathVariable("itemId") itemId: Long,
        @PathVariable("closetId") closetId: Long
    ): ResponseEntity<SuccessResponse> {
        closetItemService.postItemScrapToCloset(userId, itemId, closetId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*옷장에 편집하기로 선택한 Item들을 다른 옷장으로 이동", description = "User 토큰 필요")
    @PatchMapping("/{fromClosetId}/{toClosetId}/items")
    fun patchSaveCloset(
        @CurrentUserId userId: Long?,
        @PathVariable("fromClosetId") fromClosetId: Long,
        @PathVariable("toClosetId") toClosetId: Long,
        @RequestBody request: ClosetItemSelectRequest
    ): ResponseEntity<SuccessResponse> {
        closetItemService.moveItemInCloset(userId, fromClosetId, toClosetId, request)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*옷장에 편집하기로 선택한 Item을 모두 삭제", description = "User 토큰 필요")
    @PatchMapping("/{closetId}/items")
    fun patchItems(
        @CurrentUserId userId: Long?,
        @PathVariable("closetId") closetId: Long,
        @RequestBody request: ClosetItemSelectRequest
    ): ResponseEntity<SuccessResponse> {
        closetItemService.removeSelectItemInCloset(userId, closetId, request)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*아이템 게시글에서 북마크 버튼으로 삭제 시", description = "User 토큰 필요")
    @DeleteMapping("/{itemId}/scrap")
    fun deleteItemScrapFromCloset(@CurrentUserId userId: Long?, @PathVariable("itemId") itemId: Long):
        ResponseEntity<SuccessResponse> {
        closetItemService.deleteItemScrapFromCloset(userId, itemId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

}
