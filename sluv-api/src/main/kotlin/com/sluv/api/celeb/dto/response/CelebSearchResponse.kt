package com.sluv.api.celeb.dto.response

import com.fasterxml.jackson.annotation.JsonPropertyOrder
import com.sluv.domain.celeb.entity.Celeb
import io.swagger.v3.oas.annotations.media.Schema
import java.io.Serializable

@JsonPropertyOrder("id", "CelebNameKr", "CelebNameEn")
data class CelebSearchResponse(
    @field:Schema(description = "Celeb id")
    var id: Long? = null,
    @field:Schema(description = "Parent Celeb id")
    var parentId: Long? = null,
    @field:Schema(description = "Celeb 카테고리")
    var category: String? = null,
    @field:Schema(description = "Celeb Parent 한글 이름")
    var celebParentNameKr: String? = null,
    @field:Schema(description = "Celeb Child 한글 이름")
    var celebChildNameKr: String? = null,
    @field:Schema(description = "total 한글 이름")
    var celebTotalNameKr: String? = null,
    @field:Schema(description = "total 영어 이름")
    var celebTotalNameEn: String? = null,
) : Serializable {
    companion object {
        @JvmStatic
        fun from(celeb: Celeb): CelebSearchResponse {
            val parent = celeb.parent
            val category = celeb.celebCategory
            val parentCategory = category.parent
            val categoryName = when {
                parentCategory != null -> parentCategory.name
                else -> category.name
            }
            val koreanName = totalName(parent, celeb.celebNameKr, true)
            val englishName = totalName(parent, celeb.celebNameEn, false)

            return CelebSearchResponse(celeb.id, parent?.id, categoryName,
                parent?.celebNameKr, celeb.celebNameKr, koreanName, englishName)
        }

        private fun totalName(parent: Celeb?, childName: String?, korean: Boolean): String? {
            if (parent == null) return childName

            val parentName = when {
                korean -> parent.celebNameKr
                else -> parent.celebNameEn
            }
            return parentName.toString() + " " + childName
        }
        private const val serialVersionUID: Long = 3516654998408025494L
    }
}
