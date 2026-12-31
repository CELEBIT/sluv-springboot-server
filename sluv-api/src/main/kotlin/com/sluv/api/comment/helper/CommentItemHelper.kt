package com.sluv.api.comment.helper

import com.sluv.api.comment.dto.request.CommentItemRequest
import com.sluv.api.comment.dto.request.CommentPostRequest
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.entity.CommentItem
import com.sluv.domain.comment.repository.CommentItemRepository
import com.sluv.domain.item.exception.ItemNotFoundException
import com.sluv.domain.item.repository.ItemRepository
import org.springframework.stereotype.Component

@Component
class CommentItemHelper(
    private val commentItemRepository: CommentItemRepository,
    private val itemRepository: ItemRepository
) {
    fun saveCommentItem(dto: CommentPostRequest, comment: Comment) {
        val requestedItems = dto.itemList ?: return
        commentItemRepository.deleteAllByCommentId(comment.id)
        val items = requestedItems.asSequence().map { item -> createCommentItem(comment, item) }.toUnmodifiableList()

        commentItemRepository.saveAll(items)
    }

    private fun createCommentItem(comment: Comment, requested: CommentItemRequest?): CommentItem {
        val request = requested ?: throw NullPointerException()
        val itemId = request.itemId ?: throw NullPointerException()
        val item = itemRepository.findById(itemId).orElseThrow { ItemNotFoundException() }

        return CommentItem.toEntity(comment, item, request.sortOrder)
    }
}
