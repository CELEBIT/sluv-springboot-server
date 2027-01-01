package com.sluv.admin.brand.controller

import com.sluv.admin.brand.dto.response.HotBrandResDto
import com.sluv.admin.brand.service.BrandService
import com.sluv.admin.common.response.SuccessDataResponse
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/backoffice/item/dashBoard")
class BrandDashBoardController(
    private val brandService: BrandService
) {
    @Operation(
        summary = "대시보드 - 인기 사용 브랜드 조회",
        description = "대시보드에서 가장 많이 사용된 브랜드 Top 3을 조회한다."
    )
    @GetMapping("/hotBrand")
    fun getHotBrand(): ResponseEntity<SuccessDataResponse<List<HotBrandResDto>>> {
        val response = brandService.getTop3HotBrand()
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }
}
