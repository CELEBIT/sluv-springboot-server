package com.sluv.api.comment.dto.response

import com.sluv.domain.comment.dto.CommentImgDto
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.enums.CommentStatus
import com.sluv.domain.user.dto.UserInfoDto
import com.sluv.domain.user.entity.User
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class CommentResponse(
    @field:Schema(description = "Comment Id")
    var id: Long? = null,
    @field:Schema(description = "Comment 작성자 정보")
    var user: UserInfoDto? = null,
    @field:Schema(description = "Comment 내용")
    var content: String? = null,
    @field:Schema(description = "Comment 이미지 Url 리스트")
    var imgUrlList: List<CommentImgDto?>? = null,
    @field:Schema(description = "Comment 아이템 리스트")
    var itemList: List<CommentItemResponse?>? = null,
    @field:Schema(description = "Comment 작성 시간")
    var createdAt: LocalDateTime? = null,
    @field:Schema(description = "Comment 좋아요 수")
    var likeNum: Int? = null,
    @field:Schema(description = "현재 유저의 Comment 좋아요 여부 판단")
    var likeStatus: Boolean? = null,
    @field:Schema(description = "현재 유저가 작성한 Comment 인지 판단")
    var hasMine: Boolean? = null,
    @field:Schema(description = "Comment 수정 여부")
    var modifyStatus: Boolean? = null,
    @field:Schema(description = "Comment 상태")
    var commentStatus: CommentStatus? = null,
) {
    companion object {
        private fun isOwnedBy(comment: Comment, user: User?): Boolean {
            if (user == null) return false

            val authorId = comment.user.id ?: throw NullPointerException()
            return authorId == user.id
        }

        private fun isModified(comment: Comment): Boolean {
            val createdAt = comment.createdAt ?: throw NullPointerException()
            return createdAt != comment.updatedAt
        }

        @JvmStatic
        fun of(
            comment: Comment,
            writer: User?,
            user: User?,
            imgList: List<CommentImgDto>?,
            itemList: List<CommentItemResponse?>?,
            likeNum: Int?,
            likeStatus: Boolean?
        ): CommentResponse {

            val hasMine = isOwnedBy(comment, user)

            return CommentResponse(
                comment.id,
                UserInfoDto.of(writer),
                comment.content,
                imgList,
                itemList,
                comment.createdAt,
                likeNum,
                likeStatus,
                hasMine,
                isModified(comment),
                comment.commentStatus
            )
        }

    }
}
