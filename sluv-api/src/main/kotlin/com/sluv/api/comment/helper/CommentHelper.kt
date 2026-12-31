package com.sluv.api.comment.helper

import com.sluv.api.comment.dto.response.CommentItemResponse
import com.sluv.api.comment.dto.response.CommentResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.item.helper.ItemHelper
import com.sluv.domain.comment.dto.CommentImgDto
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.repository.CommentImgRepository
import com.sluv.domain.comment.repository.CommentItemRepository
import com.sluv.domain.comment.repository.CommentLikeRepository
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.repository.UserRepository
import org.springframework.stereotype.Component

@Component
class CommentHelper(
    private val commentImgRepository: CommentImgRepository,
    private val commentItemRepository: CommentItemRepository,
    private val commentLikeRepository: CommentLikeRepository,
    private val userRepository: UserRepository,
    private val itemHelper: ItemHelper
) {
    fun getCommentResDtos(user: User?, commentPage: List<Comment>): List<CommentResponse> {
        return commentPage.asSequence().map { comment -> assembleComment(user, comment) }.toUnmodifiableList()
    }

    private fun assembleComment(user: User?, comment: Comment): CommentResponse {
        val images = loadCommentImages(comment.id)
        val items = loadCommentItems(user, comment.id)
        val likeCount = commentLikeRepository.countByCommentId(comment.id)
        val isLiked = user != null && commentLikeRepository.existsByUserIdAndCommentId(user.id, comment.id)

        val author = comment.user
        val writer = userRepository.findById(author.id).orElse(null)

        return CommentResponse.of(comment, writer, user, images, items, likeCount, isLiked)
    }

    private fun loadCommentImages(commentId: Long?): List<CommentImgDto> {
        val images = commentImgRepository.findAllByCommentId(commentId)

        return images.asSequence().map(CommentImgDto::of).toUnmodifiableList()
    }

    private fun loadCommentItems(user: User?, commentId: Long?): List<CommentItemResponse?> {
        val items = commentItemRepository.findAllByCommentId(commentId)

        return items.asSequence().map { item -> itemHelper.getCommentItemResDto(item, user) }.toUnmodifiableList()
    }
}
