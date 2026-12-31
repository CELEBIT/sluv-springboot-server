package com.sluv.api.celeb.dto.response

import com.sluv.api.celeb.dto.response.InterestedCelebChildResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.NewCeleb
import io.swagger.v3.oas.annotations.media.Schema

data class InterestedCelebParentResponse(
    @field:Schema(description = "상위 Celeb id")
    var id: Long? = null,
    @field:Schema(description = "Celeb 한글 이름")
    var celebNameKr: String? = null,
    @field:Schema(description = "Celeb 카테고리 이름")
    var celebCategory: String? = null,
    @field:Schema(description = "NewCeleb 여부")
    @get:JvmName("getIsNewCeleb")
    @set:JvmName("setIsNewCeleb")
    var isNewCeleb: Boolean? = null,
    @field:Schema(description = "하위 Celeb 리스트")
    var subCelebList: List<InterestedCelebChildResponse?>? = null,
) {
    companion object {
        @JvmStatic
        fun from(celeb: Celeb): InterestedCelebParentResponse {
            var subDtoList: List<InterestedCelebChildResponse>? = null
            if (!celeb.subCelebList.isEmpty()) {
                subDtoList = celeb.subCelebList.asSequence()
                    .map({ celeb -> InterestedCelebChildResponse.from(celeb) })
                    .toUnmodifiableList()
            }
            return InterestedCelebParentResponse(
                celeb.id, celeb.celebNameKr, when {
                    celeb.celebCategory.parent != null -> celeb.celebCategory.parent.name
                    else -> celeb.celebCategory.name
                }, false, subDtoList
            )
        }

        @JvmStatic
        fun from(newCeleb: NewCeleb): InterestedCelebParentResponse {
            return InterestedCelebParentResponse(
                newCeleb.id,
                newCeleb.celebName,
                "추가된 셀럽",
                true,
                null
            )
        }

    }
}
