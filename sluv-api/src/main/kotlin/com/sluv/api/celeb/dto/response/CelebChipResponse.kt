package com.sluv.api.celeb.dto.response

import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.NewCeleb
import io.swagger.v3.oas.annotations.media.Schema

data class CelebChipResponse(
    @field:Schema(description = "셀럽 Id")
    var celebId: Long? = null,
    @field:Schema(description = "셀럽 이름")
    var celebName: String? = null,
) {
    companion object {
        @JvmStatic
        fun from(celeb: Celeb): CelebChipResponse {
            val celebName = when {
                celeb.parent != null -> celeb.parent.celebNameKr + " " + celeb.celebNameKr
                else -> celeb.celebNameKr
            }
            return CelebChipResponse(celeb.id, celebName)
        }

        @JvmStatic
        fun from(celeb: NewCeleb): CelebChipResponse {
            return CelebChipResponse(celeb.id, celeb.celebName)
        }

    }
}
