package com.sluv.api.item.controller

import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.item.dto.response.HotPlaceResDto
import com.sluv.api.item.dto.request.PlaceRankReqDto
import com.sluv.api.item.dto.response.PlaceRankResDto
import com.sluv.api.item.service.ItemService
import com.sluv.api.item.service.PlaceRankService
import com.sluv.common.annotation.CurrentUserId
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/item/place")
class PlaceRankController(
    private val placeRankService: PlaceRankService,
    private val itemService: ItemService
) {

    @Operation(summary = "인기 장소 조회", description = "인기 장소 조회. 상위 10개")
    @GetMapping("/top")
    fun getTopPlace(): ResponseEntity<SuccessDataResponse<List<HotPlaceResDto>?>> {
        val response = itemService.getTopPlace()
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*유저가 최근 입력한 장소 검색", description = "User 토큰 필요")
    @GetMapping("/recent")
    fun getRecentPlaceTop20(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<List<PlaceRankResDto>?>> {
        val response = placeRankService.getRecentPlaceTop20(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*최근 입력한 장소 등록", description = "User 토큰 필요.")
    @PostMapping("")
    fun postPlace(@CurrentUserId userId: Long?, @RequestBody dto: PlaceRankReqDto): ResponseEntity<SuccessResponse> {
        placeRankService.postPlace(userId, dto)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*유저의 최근 입력한 장소 모두 삭제", description = "User 토큰 필요.")
    @DeleteMapping("/all")
    fun deleteAllPlace(@CurrentUserId userId: Long?): ResponseEntity<SuccessResponse> {
        placeRankService.deleteAllPlace(userId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*유저의 특정 최근 입력한 장소 삭제", description = "User 토큰 필요")
    @DeleteMapping("")
    fun deletePlace(@CurrentUserId userId: Long?, @RequestParam("placename") placeName: String):
        ResponseEntity<SuccessResponse> {
        placeRankService.deletePlace(userId, placeName)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

}
