package com.sluv.api.celeb.dto.response

import com.sluv.domain.celeb.entity.Celeb
import io.swagger.v3.oas.annotations.media.Schema

data class InterestedCelebResponse(
    @field:Schema(description = "Celeb Id")
    var id: Long? = null,
    @field:Schema(description = "Celeb 한글 이름")
    var celebNameKr: String? = null,
    @field:Schema(description = "Celeb 카테고리 이름")
    var celebCategory: String? = null,
) {
    companion object {
        @JvmStatic
        fun from(celeb: Celeb): InterestedCelebResponse {
            return InterestedCelebResponse(
                celeb.id, celeb.celebNameKr, when {
                    celeb.celebCategory.parent != null -> celeb.celebCategory.parent.name
                    else -> celeb.celebCategory.name
                }
            )
        }

    }
}
