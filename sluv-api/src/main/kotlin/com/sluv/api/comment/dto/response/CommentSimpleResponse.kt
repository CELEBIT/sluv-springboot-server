package com.sluv.api.comment.dto.response

import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.enums.CommentStatus
import io.swagger.v3.oas.annotations.media.Schema

data class CommentSimpleResponse(
    @field:Schema(description = "Comment Id")
    var id: Long? = null,
    @field:Schema(description = "Question Id")
    var questionId: Long? = null,
    @field:Schema(description = "Comment가 소속한 Question의 제목")
    var questionTitle: String? = null,
    @field:Schema(description = "Comment 내용")
    var content: String? = null,
    @field:Schema(description = "Comment 상태")
    var commentStatus: CommentStatus? = null,
) {
    companion object {
        @JvmStatic
        fun from(comment: Comment): CommentSimpleResponse {
            return CommentSimpleResponse(
                comment.id,
                comment.question.id,
                comment.question.title,
                comment.content,
                comment.commentStatus
            )
        }

    }
}
