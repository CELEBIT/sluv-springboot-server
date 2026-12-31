package com.sluv.api.closet.controller

import com.sluv.api.closet.dto.request.ClosetRequest
import com.sluv.api.closet.dto.response.ClosetListCountResponse
import com.sluv.api.closet.dto.response.ClosetNameCheckResponse
import com.sluv.api.closet.service.ClosetService
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.common.annotation.CurrentUserId
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/closet")
class ClosetController(
    private val closetService: ClosetService
) {

    @Operation(summary = "*현재 유저의 옷장 리스트 조회", description = "User 토큰 필요")
    @GetMapping("/list")
    fun getClosetList(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<ClosetListCountResponse>> {
        val response = closetService.getClosetList(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "옷장 이름 중복 검사", description = "옷장 등록 및 수정 시 호출")
    @GetMapping("/check-name")
    fun checkClosetNameDuplicated(@RequestParam("name") name: String, @RequestParam("id") closetId: Long?):
        ResponseEntity<SuccessDataResponse<ClosetNameCheckResponse>> {
        val response = closetService.checkClosetNameDuplicated(name, closetId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*옷장 생성", description = "User 토큰 필요")
    @PostMapping("")
    fun postCloset(@CurrentUserId userId: Long?, @RequestBody request: ClosetRequest): ResponseEntity<SuccessResponse> {
        closetService.postCloset(userId, request)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*옷장 커버정보 수정", description = "User 토큰 필요")
    @PutMapping("/{closetId}")
    fun patchCloset(
        @CurrentUserId userId: Long?,
        @PathVariable("closetId") closetId: Long,
        @RequestBody request: ClosetRequest
    ): ResponseEntity<SuccessResponse> {
        closetService.patchCloset(userId, closetId, request)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    /**
     * 삭제 시 Closet 데이터를 DB에서 제거
     */
    @Operation(summary = "*옷장 삭제", description = "User 토큰 필요. 기본 Closet은 삭제 불가.")
    @DeleteMapping("/{closetId}")
    fun deleteCloset(@CurrentUserId userId: Long?, @PathVariable("closetId") closetId: Long):
        ResponseEntity<SuccessResponse> {
        closetService.deleteCloset(userId, closetId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

}
