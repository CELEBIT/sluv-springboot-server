package com.sluv.api.comment.dto.response

import com.sluv.domain.comment.entity.CommentItem
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.entity.ItemImg
import io.swagger.v3.oas.annotations.media.Schema

data class CommentItemResponse(
    @field:Schema(description = "Comment 아이템 정보")
    var item: ItemSimpleDto? = null,
    @field:Schema(description = "Comment 아이템 순서")
    var sortOrder: Int? = null,
) {
    companion object {
        @JvmStatic
        fun of(commentItem: CommentItem, mainImg: ItemImg?, scrapStatus: Boolean?): CommentItemResponse {

            val itemSimpleDto = ItemSimpleDto.of(commentItem.item, mainImg, scrapStatus)

            return CommentItemResponse(itemSimpleDto, commentItem.sortOrder)
        }

    }
}
