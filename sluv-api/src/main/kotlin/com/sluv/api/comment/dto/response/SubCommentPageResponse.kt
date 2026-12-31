package com.sluv.api.comment.dto.response

import com.sluv.api.common.response.PaginationResponse
import com.sluv.domain.comment.entity.Comment
import org.springframework.data.domain.Page

class SubCommentPageResponse<T> private constructor(
    hasNext: Boolean?, page: Int?, content: List<T>?,
    val restCommentNum: Long?
) : PaginationResponse<T>(hasNext, page, content) {
    constructor() : this(null, null, null, null)

    companion object {
        @JvmStatic
        fun of(commentPage: Page<Comment>, content: List<CommentResponse>?, restCommentNum: Long):
            SubCommentPageResponse<CommentResponse> {
            return SubCommentPageResponse(
                commentPage.hasNext(), commentPage.number, content, restCommentNum
            )
        }
    }
}
