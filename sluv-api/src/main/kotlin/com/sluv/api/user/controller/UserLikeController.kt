package com.sluv.api.user.controller

import com.sluv.api.comment.dto.response.CommentSimpleResponse
import com.sluv.api.common.response.PaginationCountResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.user.service.UserLikeService
import com.sluv.common.annotation.CurrentUserId
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.question.dto.QuestionSimpleResDto
import io.swagger.v3.oas.annotations.Operation
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/user")
class UserLikeController(
    private val userLikeService: UserLikeService
) {

    @Operation(summary = "유저가 좋아요한 아이템 조회", description = "User 토큰 필요. Pagination 적용")
    @GetMapping("/like/item")
    fun getUserLikeItem(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationCountResponse<ItemSimpleDto>?>> {

        val response = userLikeService.getUserLikeItem(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "유저가 좋아요한 Question 게시글 조회",
        description = "User 토큰 필요. Pagination 적용."
    )
    @GetMapping("/like/question")
    fun getUserLikeQuestion(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationCountResponse<QuestionSimpleResDto>?>> {
        val response = userLikeService.getUserLikeQuestion(
            userId,
            pageable
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "유저가 좋아요한 Comment 조회",
        description = "User 토큰 필요. Pagination 적용."
    )
    @GetMapping("/like/comment")
    fun getUserLikeComment(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationCountResponse<CommentSimpleResponse>?>> {
        val response = userLikeService.getUserLikeComment(
            userId,
            pageable
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }
}
