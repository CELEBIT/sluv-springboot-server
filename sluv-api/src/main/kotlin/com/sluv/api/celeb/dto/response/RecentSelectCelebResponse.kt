package com.sluv.api.celeb.dto.response

import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.RecentSelectCeleb
import io.swagger.v3.oas.annotations.media.Schema

data class RecentSelectCelebResponse(
    @field:Schema(description = "child 셀럽의 Id")
    var id: Long? = null,
    @field:Schema(description = "parent 셀럽 Id")
    var parentId: Long? = null,
    @field:Schema(description = "child 셀럽의 이름")
    var childCelebName: String? = null,
    @field:Schema(description = "parent 셀럽의 이름")
    var parentCelebName: String? = null,
    @field:Schema(description = "셀럽(Y)과 뉴셀럽(N)을 구분하는 플래그")
    var flag: String? = null,
) {
    companion object {
        @JvmStatic
        fun from(recentSelectCeleb: RecentSelectCeleb): RecentSelectCelebResponse {
            val celeb = recentSelectCeleb.celeb
            if (celeb != null) return fromCeleb(celeb)

            val newCeleb = recentSelectCeleb.newCeleb
            return RecentSelectCelebResponse(newCeleb.id, null, newCeleb.celebName, null, "N")
        }

        private fun fromCeleb(celeb: Celeb): RecentSelectCelebResponse {
            val parent = celeb.parent

            return RecentSelectCelebResponse(celeb.id, parent?.id, celeb.celebNameKr, parent?.celebNameKr, "Y")
        }

    }
}
