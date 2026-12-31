package com.sluv.api.closet.dto.response

import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.enums.ClosetColor
import com.sluv.domain.closet.enums.ClosetStatus
import io.swagger.v3.oas.annotations.media.Schema

data class ClosetResponse(
    @field:Schema(description = "Closet id")
    var id: Long? = null,
    @field:Schema(description = "Closet 이름")
    var name: String? = null,
    @field:Schema(description = "Closet 커버 사진 URL")
    var coverImgUrl: String? = null,
    @field:Schema(description = "Closet 공개 여부")
    var closetStatus: ClosetStatus? = null,
    @field:Schema(description = "Closet 커버 색상")
    var colorScheme: ClosetColor? = null,
    @field:Schema(description = "해당 Closet의 Item 개수")
    var itemNum: Long? = null,
) {
    companion object {
        @JvmStatic
        fun of(closet: Closet, itemNum: Long?): ClosetResponse {
            val coverImg = when {
                closet.coverImgUrl == null -> null
                else -> closet.coverImgUrl
            }
            return ClosetResponse(
                closet.id,
                closet.name,
                coverImg,
                closet.closetStatus,
                closet.color,
                itemNum
            )
        }

    }
}
