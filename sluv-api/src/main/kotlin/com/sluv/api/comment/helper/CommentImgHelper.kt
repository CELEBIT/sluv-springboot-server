package com.sluv.api.comment.helper

import com.sluv.api.comment.dto.request.CommentPostRequest
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.entity.CommentImg
import com.sluv.domain.comment.service.CommentImgDomainService
import org.springframework.stereotype.Component

@Component
class CommentImgHelper(
    private val commentImgDomainService: CommentImgDomainService
) {
    fun saveCommentImg(dto: CommentPostRequest, comment: Comment) {
        val requestedImages = dto.imgList ?: return
        commentImgDomainService.deleteAllByCommentId(comment.id)
        val images = requestedImages.asSequence().map { image -> CommentImg.toEntity(comment, image) }.toUnmodifiableList()

        commentImgDomainService.saveAll(images)
    }
}
