package com.sluv.api.user.service

import com.sluv.api.comment.dto.response.CommentSimpleResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationCountResponse
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserLikeService(
    private val userDomainService: UserDomainService,
    private val userBlockDomainService: UserBlockDomainService,
    private val itemDomainService: ItemDomainService,
    private val questionDomainService: QuestionDomainService,
    private val commentDomainService: CommentDomainService,
    private val questionResponseAssembler: QuestionResponseAssembler
) {

    /**
     * 유저가 좋아요한 Item 게시글 조회
     */
    @Transactional(readOnly = true)
    fun getUserLikeItem(userId: Long?, pageable: Pageable?): PaginationCountResponse<ItemSimpleDto> {
        val user = userDomainService.findById(userId)
        val blockUserIds = getBlockedUserIds(userId)

        val itemPage = itemDomainService.getAllByUserLikeItem(user, blockUserIds, pageable)

        val content = itemDomainService.getItemSimpleDto(user, itemPage.content)

        return PaginationCountResponse<ItemSimpleDto>(
            itemPage.hasNext(), itemPage.number, content,
            itemPage.totalElements
        )
    }

    /**
     * 유저가 좋아요한 Question 게시글 조회
     */
    @Transactional(readOnly = true)
    fun getUserLikeQuestion(userId: Long?, pageable: Pageable?): PaginationCountResponse<QuestionSimpleResDto> {
        val user = userDomainService.findById(userId)
        val blockUserIds = getBlockedUserIds(userId)

        val questionPage = questionDomainService.getUserLikeQuestion(user, blockUserIds, pageable)

        val content = questionPage.asSequence()
            .map { question: Question ->
                questionResponseAssembler.getQuestionSimpleResponse(
                    question
                )
            }
            .toUnmodifiableList()

        return PaginationCountResponse<QuestionSimpleResDto>(
            questionPage.hasNext(), questionPage.number, content,
            questionPage.totalElements
        )
    }

    /**
     * 유저가 좋아요한 댓글 목록 조회
     */
    @Transactional(readOnly = true)
    fun getUserLikeComment(userId: Long?, pageable: Pageable?): PaginationCountResponse<CommentSimpleResponse> {
        val user = userDomainService.findById(userId)
        val blockUserIds = getBlockedUserIds(userId)

        val commentPage = commentDomainService.getUserAllLikeComment(user, blockUserIds, pageable)

        val content = commentPage.asSequence()
            .map { comment: Comment ->
                CommentSimpleResponse.from(comment)
            }.toUnmodifiableList()

        return PaginationCountResponse<CommentSimpleResponse>(
            commentPage.hasNext(), commentPage.number, content,
            commentPage.totalElements
        )
    }

    private fun getBlockedUserIds(userId: Long?): List<Long> {
        return userBlockDomainService.getAllBlockedUser(userId).asSequence()
            .map { block -> block.blockedUser.id }.toUnmodifiableList()
    }
}
