package com.sluv.api.closet.dto.response

import com.sluv.api.common.response.PaginationResponse
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.enums.ClosetColor
import com.sluv.domain.closet.enums.ClosetStatus
import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.data.domain.Page

class ClosetDetailResponse<T> private constructor(
    hasNext: Boolean?, page: Int?, content: List<T>?,
    @field:Schema(description = "Closet id")
    val id: Long?,
    @field:Schema(description = "Closet 커버 이미지 Url")
    val coverImgUrl: String?,
    @field:Schema(description = "Closet 이름")
    val name: String?,
    @field:Schema(description = "Closet 공개여부")
    val closetStatus: ClosetStatus?,
    @field:Schema(description = "Closet 커버 색상")
    val colorScheme: ClosetColor?,
    @field:Schema(description = "Closet에 있는 아이템 개수")
    val itemNum: Long?
) : PaginationResponse<T>(hasNext, page, content) {
    constructor() : this(null, null, null, null, null, null, null, null, null)

    companion object {
        @JvmStatic
        fun <T : Any> of(page: Page<T>, closet: Closet): ClosetDetailResponse<T> {
            val coverImg = closet.coverImgUrl

            return ClosetDetailResponse(
                page.hasNext(), page.number, page.content,
                closet.id, coverImg, closet.name,
                closet.closetStatus, closet.color, page.totalElements
            )
        }
    }
}
