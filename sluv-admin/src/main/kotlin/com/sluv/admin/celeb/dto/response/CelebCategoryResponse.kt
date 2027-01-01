package com.sluv.admin.celeb.dto.response

import com.sluv.domain.celeb.entity.CelebCategory

data class CelebCategoryResponse(
    val celebCategoryId: Long? = null,
    val celebCategoryName: String? = null,
) {
    companion object {
        fun from(celebCategory: CelebCategory): CelebCategoryResponse {
            val celebCategoryName = celebCategory.parent.name + " -> " + celebCategory.name
            return CelebCategoryResponse(
                celebCategoryId = celebCategory.id,
                celebCategoryName = celebCategoryName,
            )
        }

        fun of(celebCategoryId: Long, celebCategoryName: String): CelebCategoryResponse = CelebCategoryResponse(
            celebCategoryId = celebCategoryId,
            celebCategoryName = celebCategoryName,
        )
    }
}
