package com.sluv.api.item.dto.response

import com.sluv.domain.item.entity.hashtag.Hashtag
import io.swagger.v3.oas.annotations.media.Schema
import java.io.Serializable

data class HashtagResponseDto(
    @field:Schema(description = "해쉬태그 id")
    var hashtagId: Long? = null,
    @field:Schema(description = "해쉬태그 내용")
    var hashtagContent: String? = null,
    @field:Schema(description = "해쉬태그 누적수")
    var count: Long? = null,
) : Serializable {
    companion object {
        @JvmStatic
        fun of(hashtag: Hashtag, count: Long?): HashtagResponseDto {
            return HashtagResponseDto(hashtag.id, hashtag.content, count)
        }

        private const val serialVersionUID: Long = -1913839895338519458L
    }
}
