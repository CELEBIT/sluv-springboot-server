package com.sluv.api.item.controller

import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.item.dto.response.ItemCategoryParentResponseDto
import com.sluv.api.item.service.ItemCategoryService
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/item/category")
class ItemCategoryController(
    private val itemCategoryService: ItemCategoryService
) {

    @Operation(summary = "아이템 카테고리 조회", description = "상위 카테고리를 기준으로 묶음")
    @GetMapping("")
    fun getItemCategory(): ResponseEntity<SuccessDataResponse<List<ItemCategoryParentResponseDto>?>> {
        val response = itemCategoryService.getItemCategory()
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

}
