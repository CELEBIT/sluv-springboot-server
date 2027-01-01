package com.sluv.admin.item.dto.response

import com.fasterxml.jackson.annotation.JsonPropertyOrder
import com.sluv.domain.celeb.entity.Celeb
import io.swagger.v3.oas.annotations.media.Schema

@JsonPropertyOrder(value = ["id", "CelebNameKr", "CelebNameEn"])
data class CelebSearchResDto(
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
) {
    companion object {
        fun from(celeb: Celeb): CelebSearchResDto = CelebSearchResDto(
            id = celeb.id,
            parentId = celeb.parent?.id,
            category = categoryName(celeb),
            celebParentNameKr = celeb.parent?.celebNameKr,
            celebChildNameKr = celeb.celebNameKr,
            celebTotalNameKr = totalNameKr(celeb),
            celebTotalNameEn = totalNameEn(celeb),
        )

        private fun categoryName(celeb: Celeb): String? {
            val category = celeb.celebCategory
            val parent = category.parent
            if (parent != null) return parent.name
            return category.name
        }

        private fun totalNameKr(celeb: Celeb): String? {
            val parent = celeb.parent
            if (parent != null) return parent.celebNameKr + " " + celeb.celebNameKr
            return celeb.celebNameKr
        }

        private fun totalNameEn(celeb: Celeb): String? {
            val parent = celeb.parent
            if (parent != null) return parent.celebNameEn + " " + celeb.celebNameEn
            return celeb.celebNameEn
        }
    }
}
