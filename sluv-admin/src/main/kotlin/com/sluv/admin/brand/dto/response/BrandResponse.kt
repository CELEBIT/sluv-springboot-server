package com.sluv.admin.brand.dto.response

import com.sluv.domain.brand.entity.Brand

data class BrandResponse(
    val brandId: Long? = null,
    val imageUrl: String? = null,
    val krName: String? = null,
    val enName: String? = null,
) {
    companion object {
        fun from(brand: Brand): BrandResponse = BrandResponse(
            brandId = brand.id,
            imageUrl = brand.brandImgUrl,
            krName = brand.brandKr,
            enName = brand.brandEn,
        )
    }
}
