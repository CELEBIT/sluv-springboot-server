package com.sluv.api.celeb.dto.response

import com.sluv.api.celeb.dto.response.CelebChipResponse
import com.sluv.domain.celeb.entity.CelebCategory
import io.swagger.v3.oas.annotations.media.Schema

data class CelebSearchByCategoryResponse(
    @field:Schema(description = "카테고리 Id")
    var categoryId: Long? = null,
    @field:Schema(description = "카테고리 이름")
    var categoryName: String? = null,
    @field:Schema(description = "카테고리에 속한 셀럽 리스트")
    var celebList: List<CelebChipResponse?>? = null,
) {
    companion object {
        @JvmStatic
        fun of(celebCategory: CelebCategory, list: List<CelebChipResponse?>?): CelebSearchByCategoryResponse {
            return CelebSearchByCategoryResponse(
                celebCategory.id,
                celebCategory.name,
                list
            )
        }

    }
}
