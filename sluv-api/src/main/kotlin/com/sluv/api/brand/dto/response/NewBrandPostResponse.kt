package com.sluv.api.brand.dto.response

import com.sluv.domain.brand.entity.NewBrand
import io.swagger.v3.oas.annotations.media.Schema
import java.io.Serializable

data class NewBrandPostResponse(
    @field:Schema(description = "생성된 newBrand의 Id")
    val newBrandId: Long? = null,
    @field:Schema(description = "생성된 newBrand의 이름")
    val newBrandName: String? = null,
) : Serializable {
    companion object {
        private const val serialVersionUID = 9021120693244503609L

        @JvmStatic
        fun from(newBrand: NewBrand): NewBrandPostResponse {
            return NewBrandPostResponse(newBrand.id, newBrand.brandName)
        }
    }
}
