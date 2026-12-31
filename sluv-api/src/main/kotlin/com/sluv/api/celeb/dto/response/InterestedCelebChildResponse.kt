package com.sluv.api.celeb.dto.response

import com.sluv.domain.celeb.entity.Celeb
import io.swagger.v3.oas.annotations.media.Schema

data class InterestedCelebChildResponse(
    @field:Schema(description = "멤버 Celeb Id")
    var id: Long? = null,
    @field:Schema(description = "멤버 Celeb 한글 이름")
    var celebNameKr: String? = null,
    @field:Schema(description = "Celeb 카테고리 이름")
    var celebCategory: String? = null,
) {
    companion object {
        @JvmStatic
        fun from(celeb: Celeb): InterestedCelebChildResponse {
            return InterestedCelebChildResponse(
                celeb.id, celeb.celebNameKr, when {
                    celeb.celebCategory.parent != null -> celeb.celebCategory.parent.name
                    else -> celeb.celebCategory.name
                }
            )
        }

    }
}
