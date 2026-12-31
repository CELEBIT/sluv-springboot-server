package com.sluv.api.brand.dto.response

import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.brand.entity.RecentSelectBrand
import io.swagger.v3.oas.annotations.media.Schema
import java.util.Objects.requireNonNull

data class RecentSelectBrandResponse(
    @field:Schema(description = "브랜드 Id")
    val id: Long? = null,
    @field:Schema(description = "브랜드 이름")
    val brandName: String? = null,
    @field:Schema(description = "브랜드 Img Url")
    val brandImgUrl: String? = null,
    @field:Schema(description = "브랜드(Y)와 뉴브랜드(N)를 구분하는 플래그")
    val flag: String? = null,
) {
    companion object {
        @JvmStatic
        fun from(recentBrand: RecentSelectBrand): RecentSelectBrandResponse {
            val brand = recentBrand.brand
            if (brand != null) {
                return fromBrand(brand)
            }

            val newBrand = requireNonNull(recentBrand.newBrand)
            return fromNewBrand(newBrand)
        }

        private fun fromBrand(brand: Brand): RecentSelectBrandResponse {
            return RecentSelectBrandResponse(
                id = brand.id,
                brandName = brand.brandKr,
                brandImgUrl = brand.brandImgUrl,
                flag = "Y",
            )
        }

        private fun fromNewBrand(brand: NewBrand): RecentSelectBrandResponse {
            return RecentSelectBrandResponse(
                id = brand.id,
                brandName = brand.brandName,
                brandImgUrl = null,
                flag = "N",
            )
        }
    }
}
