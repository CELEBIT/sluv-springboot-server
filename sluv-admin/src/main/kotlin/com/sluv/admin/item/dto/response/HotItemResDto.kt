package com.sluv.admin.item.dto.response

import com.sluv.domain.item.dto.ItemWithCountDto
import io.swagger.v3.oas.annotations.media.Schema

data class HotItemResDto(
    val id: Long? = null,
    val name: String? = null,
    @field:Schema(description = "대표 이미지 Url")
    val imgUrl: String? = null,
    @field:Schema(description = "해당 Item의 조회수")
    val viewCount: Long? = null,
    @field:Schema(description = "해당 Item의 좋아요 수")
    val likeCount: Long? = null,
    @field:Schema(description = "해당 Item의 스크랩 수")
    val scrapCount: Long? = null,
) {
    companion object {
        fun from(countDto: ItemWithCountDto): HotItemResDto = HotItemResDto(
            id = countDto.id,
            name = countDto.name,
            imgUrl = countDto.imgUrl,
            viewCount = countDto.viewCount,
            likeCount = countDto.likeCount,
            scrapCount = countDto.scrapCount,
        )
    }
}
