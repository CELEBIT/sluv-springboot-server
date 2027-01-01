package com.sluv.admin.celeb.dto.response

import com.sluv.domain.celeb.entity.Celeb

data class CelebResponse(
    val celebId: Long? = null,
    val parentId: Long? = null,
    val parentName: String? = null,
    val krName: String? = null,
    val enName: String? = null,
    val parentCategory: String? = null,
    val category: String? = null,
) {
    companion object {
        fun from(celeb: Celeb): CelebResponse {
            val parentId = celeb.parent?.id
            val parentName = celeb.parent?.celebNameKr
            val parentCategoryName = celeb.celebCategory.parent?.name
            return CelebResponse(
                celebId = celeb.id,
                parentId = parentId,
                parentName = parentName,
                krName = celeb.celebNameKr,
                enName = celeb.celebNameEn,
                parentCategory = parentCategoryName,
                category = celeb.celebCategory.name,
            )
        }
    }
}
