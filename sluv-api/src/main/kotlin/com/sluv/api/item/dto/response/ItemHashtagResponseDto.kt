package com.sluv.api.item.dto.response

import com.sluv.domain.item.entity.hashtag.Hashtag
import com.sluv.domain.item.entity.hashtag.ItemHashtag
import io.swagger.v3.oas.annotations.media.Schema
import java.io.Serializable

data class ItemHashtagResponseDto(
    @field:Schema(description = "해쉬태그 id")
    var hashtagId: Long? = null,
    @field:Schema(description = "해쉬태그 내용")
    var hashtagContent: String? = null,
) : Serializable {
    companion object {
        @JvmStatic
        fun from(hashtag: Hashtag): ItemHashtagResponseDto {
            return ItemHashtagResponseDto(hashtag.id, hashtag.content)
        }

        @JvmStatic
        fun from(itemHashtag: ItemHashtag): ItemHashtagResponseDto {
            return ItemHashtagResponseDto(
                itemHashtag.hashtag.id,
                itemHashtag.hashtag.content
            )
        }

        private const val serialVersionUID: Long = -3030863400901157857L
    }
}
