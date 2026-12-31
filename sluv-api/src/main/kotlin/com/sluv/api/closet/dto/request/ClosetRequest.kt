package com.sluv.api.closet.dto.request

import com.sluv.domain.closet.enums.ClosetColor
import com.sluv.domain.closet.enums.ClosetStatus
import io.swagger.v3.oas.annotations.media.Schema

data class ClosetRequest(
    @field:Schema(description = "Closet 이름")
    val name: String? = null,
    @field:Schema(description = "Closet 커버 사진 URL")
    val coverImgUrl: String? = null,
    @field:Schema(description = "Closet 공개 여부")
    val closetStatus: ClosetStatus? = null,
    @field:Schema(description = "Closet 커버 색상")
    val colorScheme: ClosetColor? = null,
)
