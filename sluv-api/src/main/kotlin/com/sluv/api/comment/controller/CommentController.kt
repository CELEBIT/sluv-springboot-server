package com.sluv.api.comment.controller

import com.sluv.api.comment.dto.response.CommentResponse
import com.sluv.api.comment.dto.response.SubCommentPageResponse
import com.sluv.api.comment.dto.request.CommentPostRequest
import com.sluv.api.comment.service.CommentService
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.common.annotation.CurrentUserId
import io.swagger.v3.oas.annotations.Operation
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/comment")
class CommentController(
    private val commentService: CommentService
) {

    @Operation(
        summary = "*Question 게시글의 댓글 조회",
        description = "User 토큰 필요. Pagination 적용."
    )
    @GetMapping("/{questionId}")
    fun getComment(@CurrentUserId userId: Long?, @PathVariable("questionId") questionId: Long, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<CommentResponse>?>> {
        val response = commentService.getComment(userId, questionId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*Question 게시글의 댓글의 대댓글 조회",
        description = "User 토큰 필요. Pagination 적용."
    )
    @GetMapping("/{commentId}/subcomment")
    fun getSubComment(@CurrentUserId userId: Long?, @PathVariable("commentId") commentId: Long, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<SubCommentPageResponse<CommentResponse>?>> {
        val response = commentService.getSubComment(userId, commentId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*댓글 상세 조회", description = "User 토큰 필요. Pagination 적용.")
    @GetMapping("/detail/{commentId}")
    fun getCommentDetail(@CurrentUserId userId: Long?, @PathVariable("commentId") commentId: Long):
        ResponseEntity<SuccessDataResponse<CommentResponse>> {
        val response = commentService.getCommentDetail(userId, commentId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*댓글 작성", description = "User 토큰 필요")
    @PostMapping("/{questionId}")
    fun postComment(
        @CurrentUserId userId: Long?,
        @PathVariable("questionId") questionId: Long,
        @RequestBody request: CommentPostRequest
    ): ResponseEntity<SuccessResponse> {
        commentService.postComment(userId, questionId, request)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*대댓글 작성", description = "User 토큰 필요")
    @PostMapping("/{questionId}/{commentId}")
    fun postSubComment(
        @CurrentUserId userId: Long?,
        @PathVariable("questionId") questionId: Long,
        @PathVariable("commentId") commentId: Long,
        @RequestBody request: CommentPostRequest
    ): ResponseEntity<SuccessResponse> {
        commentService.postSubComment(userId, questionId, commentId, request)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*댓글 수정", description = " User 토큰 필요")
    @PutMapping("/{commentId}")
    fun putComment(
        @CurrentUserId userId: Long?,
        @PathVariable("commentId") commentId: Long,
        @RequestBody request: CommentPostRequest
    ): ResponseEntity<SuccessResponse> {
        commentService.putComment(userId, commentId, request)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(
        summary = "*댓글 삭제",
        description = "User 토큰 필요. 삭제 시 Comment Status를 변경하는 것이 아닌 DB에서 삭제."
    )
    @DeleteMapping("/{commentId}")
    fun deleteComment(@CurrentUserId userId: Long?, @PathVariable("commentId") commentId: Long):
        ResponseEntity<SuccessResponse> {
        commentService.deleteComment(userId, commentId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*댓글 좋아요", description = "User 토큰 필요. 없다면 -> 생성, 있다면 -> 삭제")
    @PostMapping("/{commentId}/like")
    fun postCommentLike(@CurrentUserId userId: Long?, @PathVariable("commentId") commentId: Long):
        ResponseEntity<SuccessResponse> {
        commentService.postCommentLike(userId, commentId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

}
