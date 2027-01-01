package com.sluv.admin.brand.dto.response

import com.sluv.domain.brand.entity.Brand
import io.swagger.v3.oas.annotations.media.Schema

data class HotBrandResDto(
    var id: Long? = null,
    var name: String? = null,
    var imgUrl: String? = null,
    @field:Schema(description = "해당 Brand가 사용되는 횟수")
    var useCount: Long? = null,
) {
    companion object {
        fun of(brand: Brand, useCount: Long): HotBrandResDto = HotBrandResDto(
            id = brand.id,
            name = brand.brandKr + " (" + brand.brandEn + ")",
            imgUrl = brand.brandImgUrl,
            useCount = useCount,
        )
    }
}
