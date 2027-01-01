package com.sluv.admin.comment.controller

import com.sluv.admin.comment.dto.response.CommentReportDetailResponse
import com.sluv.admin.comment.dto.response.CommentReportInfoDto
import com.sluv.admin.comment.dto.response.UpdateCommentReportResDto
import com.sluv.admin.comment.service.CommentReportService
import com.sluv.admin.common.response.ErrorResponse
import com.sluv.admin.common.response.PaginationResponse
import com.sluv.admin.common.response.SuccessDataResponse
import com.sluv.domain.common.enums.ReportStatus
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/backoffice/comment")
class CommentController(
    private val commentReportService: CommentReportService
) {
    @Operation(
        summary = "댓글 신고 정보 조히",
        description = "WAITING, COMPLETED, REJECTED 로 검색 조건, 없으면 전체 검색"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "1000", description = "요청성공"),
            ApiResponse(
                responseCode = "5000",
                description = "서버내부 에러",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
            ApiResponse(
                responseCode = "5001",
                description = "DB 에러",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            )
        ]
    )
    @GetMapping("/report")
    fun getAllCommentReport(pageable: Pageable, @RequestParam(required = false) reportStatus: ReportStatus?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<CommentReportInfoDto>>> {
        val response = commentReportService.getAllCommentReport(pageable, reportStatus)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "댓글 신고 상세 정보 조히",
        description = "댓글 신고 id를 통해 댓글 신고 상세 정보 조회"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "1000", description = "요청성공"),
            ApiResponse(
                responseCode = "5000",
                description = "서버내부 에러",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
            ApiResponse(
                responseCode = "5001",
                description = "DB 에러",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            )
        ]
    )
    @GetMapping("/report/{commentReportId}")
    fun getCommentReportDetail(@PathVariable commentReportId: Long):
        ResponseEntity<SuccessDataResponse<CommentReportDetailResponse>> {
        val response = commentReportService.getCommentReportDetail(commentReportId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "댓글 신고 처리",
        description = "댓글 신고 id와 reportStatus(COMPLETED, REJECTED)를 통해 댓글 신고 처리"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "1000", description = "요청성공"),
            ApiResponse(
                responseCode = "5000",
                description = "서버내부 에러",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
            ApiResponse(
                responseCode = "5001",
                description = "DB 에러",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            )
        ]
    )
    @PostMapping("/report/{commentReportId}")
    fun changeCommentReportStatus(@PathVariable commentReportId: Long, @RequestParam reportStatus: ReportStatus):
        ResponseEntity<SuccessDataResponse<UpdateCommentReportResDto>> {
        val response = commentReportService.updateCommentReportStatus(commentReportId, reportStatus)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }
}
