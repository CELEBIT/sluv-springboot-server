package com.sluv.api.brand.dto.response

import com.sluv.domain.brand.entity.Brand
import io.swagger.v3.oas.annotations.media.Schema
import java.io.Serializable

data class BrandSearchResponse(
    @field:Schema(description = "브랜드 Id")
    val id: Long? = null,
    @field:Schema(description = "브랜드 한글이름")
    val brandKr: String? = null,
    @field:Schema(description = "브랜드 영어이름")
    val brandEn: String? = null,
    @field:Schema(description = "브랜드 이미지 URL")
    val brandImgUrl: String? = null,
) : Serializable {
    companion object {
        private const val serialVersionUID = 7593262369490693866L

        @JvmStatic
        fun from(brand: Brand): BrandSearchResponse {
            return BrandSearchResponse(
                id = brand.id,
                brandKr = brand.brandKr,
                brandEn = brand.brandEn,
                brandImgUrl = brand.brandImgUrl,
            )
        }
    }
}
