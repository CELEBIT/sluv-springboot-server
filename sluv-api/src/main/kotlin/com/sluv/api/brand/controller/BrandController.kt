package com.sluv.api.brand.controller

import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.brand.service.BrandService
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.common.response.SuccessDataResponse
import io.swagger.v3.oas.annotations.Operation
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/brand")
class BrandController(
    private val brandService: BrandService
) {
    @Operation(summary = "브랜드 검색", description = "브랜드 검색(Pagination)")
    @GetMapping("/search")
    fun getBrandSearch(@RequestParam("brandName") brandName: String, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<BrandSearchResponse>>> {
        val response = brandService.findAllBrand(brandName, pageable)
        val body = SuccessDataResponse.from(response)
        return ResponseEntity.ok().body(body)
    }

    @Operation(summary = "인기 브랜드 검색", description = "인기 브랜드 검색(상위 10개)")
    @GetMapping("/top")
    fun getTopBrand(): ResponseEntity<SuccessDataResponse<List<BrandSearchResponse>>> {
        val response = brandService.findTopBrand()
        val body = SuccessDataResponse.from(response)
        return ResponseEntity.ok().body(body)
    }
}
