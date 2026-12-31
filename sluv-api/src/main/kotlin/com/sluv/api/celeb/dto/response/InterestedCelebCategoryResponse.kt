package com.sluv.api.celeb.dto.response

import com.sluv.api.celeb.dto.response.InterestedCelebParentResponse
import com.sluv.domain.celeb.entity.CelebCategory
import io.swagger.v3.oas.annotations.media.Schema

data class InterestedCelebCategoryResponse(
    @field:Schema(description = "카테고리 이름")
    var categoryName: String? = null,
    @field:Schema(description = "카테고리에 속한 셀럽 리스트")
    var celebList: List<InterestedCelebParentResponse?>? = null,
) {
    companion object {
        @JvmStatic
        fun of(celebCategory: CelebCategory, list: List<InterestedCelebParentResponse?>?):
            InterestedCelebCategoryResponse {
            return InterestedCelebCategoryResponse(celebCategory.name, list)
        }

        @JvmStatic
        fun of(celebCategoryName: String?, list: List<InterestedCelebParentResponse?>?):
            InterestedCelebCategoryResponse {
            return InterestedCelebCategoryResponse(celebCategoryName, list)
        }

    }
}
