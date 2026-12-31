package com.sluv.api.comment.dto.request

import com.sluv.domain.comment.dto.CommentImgDto
import io.swagger.v3.oas.annotations.media.Schema

data class CommentPostRequest(
    @field:Schema(description = "Comment 내용")
    var content: String? = null,
    @field:Schema(description = "Comment Img List")
    var imgList: List<CommentImgDto?>? = null,
    @field:Schema(description = "Comment Item List")
    var itemList: List<CommentItemRequest?>? = null,
)
