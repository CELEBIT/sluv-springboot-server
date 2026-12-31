package com.sluv.api.comment.service

import com.sluv.api.comment.dto.response.CommentResponse
import com.sluv.api.comment.dto.response.SubCommentPageResponse
import com.sluv.api.comment.dto.request.CommentPostRequest
import com.sluv.api.comment.helper.CommentHelper
import com.sluv.api.comment.helper.CommentImgHelper
import com.sluv.api.comment.helper.CommentItemHelper
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.comment.service.CommentLikeDomainService
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.exception.UserNotMatchedException
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.ai.AiModelService
import com.sluv.infra.alarm.service.CommentAlarmService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CommentService(
    private val questionDomainService: QuestionDomainService,
    private val commentDomainService: CommentDomainService,
    private val commentLikeDomainService: CommentLikeDomainService,
    private val userDomainService: UserDomainService,
    private val userBlockDomainService: UserBlockDomainService,
    private val aiModelService: AiModelService,
    private val commentHelper: CommentHelper,
    private val commentItemHelper: CommentItemHelper,
    private val commentImgHelper: CommentImgHelper,
    private val commentAlarmService: CommentAlarmService
) {

    /**
     * 댓글 조회
     */
    @Transactional(readOnly = true)
    fun getComment(userId: Long?, questionId: Long?, pageable: Pageable?): PaginationResponse<CommentResponse>? {
        val user = userDomainService.findById(userId)
        val blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
            .map { userBlock: UserBlock -> userBlock.blockedUser.id }
            .toUnmodifiableList()

        // 해당 페이지 검색
        val commentPage = commentDomainService.getAllQuestionComment(questionId, blockUserIds, pageable)

        // Content 제작
        val content = commentHelper.getCommentResDtos(user, commentPage.content)

        return PaginationResponse.of(commentPage, content)
    }

    /**
     * 댓글 상세 조회
     */
    @Transactional(readOnly = true)
    fun getCommentDetail(userId: Long?, commentId: Long?): CommentResponse? {
        val user = userDomainService.findById(userId)

        // 댓글 조회
        val comment = commentDomainService.findById(commentId)

        // Content 제작
        val content =
            commentHelper.getCommentResDtos(user, java.util.List.of(comment))

        return content.get(0)

    }

    /**
     * 대댓글 조회
     */
    @Transactional(readOnly = true)
    fun getSubComment(userId: Long?, commentId: Long?, pageable: Pageable?): SubCommentPageResponse<CommentResponse>? {
        val user = userDomainService.findById(userId)
        val blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
            .map { userBlock: UserBlock -> userBlock.blockedUser.id }
            .toUnmodifiableList()

        // 대댓글 페이지 검색
        val commentPage = commentDomainService.getAllSubComment(commentId, blockUserIds, pageable)

        // Content 제작
        val content = commentHelper.getCommentResDtos(user, commentPage.content)

        val displayedCount = (commentPage.number + 1).toLong() * commentPage.size
        val restCommentNum = (commentPage.totalElements - displayedCount).coerceAtLeast(0)

        return SubCommentPageResponse.of(commentPage, content, restCommentNum)

    }

    /**
     * 댓글 등록
     */
    @Transactional
    fun postComment(userId: Long?, questionId: Long?, request: CommentPostRequest) {
        val user = userDomainService.findById(userId)

        log.info(
            "댓글 등록 - 사용자 : {}, 질문 게시글 : {}, 댓글 내용 {}",
            user.id,
            questionId,
            request.content
        )
        val question = questionDomainService.findById(questionId)

        val comment = commentDomainService.saveComment(user, question, request.content)
        commentItemHelper.saveCommentItem(request, comment)
        commentImgHelper.saveCommentImg(request, comment)
        aiModelService.censorComment(comment)
        commentAlarmService.sendAlarmAboutComment(user.id, comment)

    }

    /**
     * 대댓글 등록
     */
    @Transactional
    fun postSubComment(userId: Long?, questionId: Long?, commentId: Long?, request: CommentPostRequest) {
        val user = userDomainService.findById(userId)

        log.info(
            "대댓글 등록 - 사용자 : {}, 질문 게시글 : {}, 상위 댓글 : {}, 댓글 내용 {}",
            user.id, questionId, commentId, request.content
        )

        val question = questionDomainService.findById(questionId)

        // Parent Comment 조회
        val parentComment = commentDomainService.findById(commentId)

        val comment = commentDomainService.saveSubComment(user, question, request.content, parentComment)
        commentItemHelper.saveCommentItem(request, comment)
        commentImgHelper.saveCommentImg(request, comment)

        aiModelService.censorComment(comment)
        commentAlarmService.sendAlarmAboutComment(user.id, comment)
        commentAlarmService.sendAlarmAboutSubComment(user.id, comment)
    }

    /**
     * 댓글 수정
     */
    @Transactional
    fun putComment(userId: Long?, commentId: Long?, request: CommentPostRequest) {
        /**
         * 1. Comment의 content 수정
         * 2. Comment와 관련된 img 초기화 후 재등록
         * 3. Comment와 관련된 item 초기화 후 재등록
         */
        val user = userDomainService.findById(userId)

        log.info(
            "댓글 수정 - 사용자 : {}. 댓글 : {}",
            user.id,
            commentId
        )
        val comment = commentDomainService.findById(commentId)

        ensureOwner(comment, user)
        // content 변경
        comment.changeContent(request.content)

        commentItemHelper.saveCommentItem(request, comment)
        commentImgHelper.saveCommentImg(request, comment)
        aiModelService.censorComment(comment)

    }

    /**
     * 댓글 삭제
     */
    @Transactional
    fun deleteComment(userId: Long?, commentId: Long?) {
        val user = userDomainService.findById(userId)

        log.info(
            "댓글 삭제 - 사용자 : {}, 댓글 : {}",
            user.id,
            commentId
        )
        val comment = commentDomainService.findById(commentId)

        // comment 작성자와 현재 User가 불일치 시 예외 처리
        ensureOwner(comment, user)

        // Target Comment 제거
        commentDomainService.deleteById(commentId)

        // Target의 대댓글 제거
        commentDomainService.deleteAllByParentId(commentId)

    }

    /**
     * 댓글 좋아요
     */
    @Transactional
    fun postCommentLike(userId: Long?, commentId: Long?) {
        val user = userDomainService.findById(userId)

        log.info(
            "댓글 삭제 - 사용자 : {}, 댓글 : {}",
            user.id,
            commentId
        )
        val commentListStatus = commentLikeDomainService.existsByUserIdAndCommentId(user.id, commentId)

        val hasLike = commentListStatus ?: throw NullPointerException()
        if (hasLike) {
            commentLikeDomainService.deleteByUserIdAndCommentId(user.id, commentId)
            return
        }

        saveCommentLike(user, commentId)
    }

    private fun saveCommentLike(user: User, commentId: Long?) {
        val comment = commentDomainService.findById(commentId)
        commentLikeDomainService.saveCommentLike(user, comment)
        commentAlarmService.sendAlarmAboutCommentLike(user.id, comment.id)
    }

    private fun ensureOwner(comment: Comment, user: User) {
        val authorId = comment.user.id ?: throw NullPointerException()
        val isOwner = authorId == user.id
        if (!isOwner) throw UserNotMatchedException()
    }

    companion object {
        private val log: Logger =
            LoggerFactory.getLogger(CommentService::class.java)

    }
}
