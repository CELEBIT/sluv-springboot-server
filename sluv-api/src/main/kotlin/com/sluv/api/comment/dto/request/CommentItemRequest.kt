package com.sluv.api.comment.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class CommentItemRequest(
    @field:Schema(description = "Comment 아이템 아이디")
    var itemId: Long? = null,
    @field:Schema(description = "Comment 아이템 순서")
    var sortOrder: Int? = null,
)
