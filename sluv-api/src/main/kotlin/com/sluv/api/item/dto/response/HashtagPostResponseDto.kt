package com.sluv.api.item.dto.response

import com.sluv.domain.item.entity.hashtag.Hashtag
import io.swagger.v3.oas.annotations.media.Schema

data class HashtagPostResponseDto(
    @field:Schema(description = "해쉬태그 id")
    var hashtagId: Long? = null,
    @field:Schema(description = "해쉬태그 내용")
    var hashtagContent: String? = null,
) {
    companion object {
        @JvmStatic
        fun from(hashtag: Hashtag): HashtagPostResponseDto {
            return HashtagPostResponseDto(hashtag.id, hashtag.content)
        }

    }
}
