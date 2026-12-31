package com.sluv.api.celeb.dto.response

import com.sluv.domain.celeb.entity.CelebActivity
import io.swagger.v3.oas.annotations.media.Schema

data class CelebActivityResponse(@field:Schema(description = "셀럽의 활동명") var activityName: String? = null) {
    companion object {
        @JvmStatic
        fun from(celebActivity: CelebActivity): CelebActivityResponse {
            return CelebActivityResponse(celebActivity.activityName)
        }

    }
}
