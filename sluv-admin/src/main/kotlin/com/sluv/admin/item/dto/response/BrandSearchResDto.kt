package com.sluv.admin.item.dto.response

import com.sluv.domain.brand.entity.Brand
import io.swagger.v3.oas.annotations.media.Schema

data class BrandSearchResDto(
    @field:Schema(description = "브랜드 Id")
    var id: Long? = null,
    @field:Schema(description = "브랜드 한글이름")
    var brandKr: String? = null,
    @field:Schema(description = "브랜드 영어이름")
    var brandEn: String? = null,
    @field:Schema(description = "브랜드 이미지 URL")
    var brandImgUrl: String? = null,
) {
    companion object {
        fun from(brand: Brand): BrandSearchResDto = BrandSearchResDto(
            id = brand.id,
            brandKr = brand.brandKr,
            brandEn = brand.brandEn,
            brandImgUrl = brand.brandImgUrl,
        )
    }
}
