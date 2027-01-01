package com.sluv.admin.question.controller

import com.sluv.admin.common.response.PaginationResponse
import com.sluv.admin.common.response.SuccessDataResponse
import com.sluv.admin.question.dto.response.QuestionReportDetailDto
import com.sluv.admin.question.dto.response.QuestionReportInfoDto
import com.sluv.admin.question.dto.response.UpdateQuestionReportResDto
import com.sluv.admin.question.service.QuestionReportService
import com.sluv.domain.common.enums.ReportStatus
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/backoffice/question")
class QuestionController(
    private val questionReportService: QuestionReportService
) {
    @Operation(
        summary = "질문 신고 정보 조히",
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
    fun getAllQuestionReport(pageable: Pageable, @RequestParam(required = false) reportStatus: ReportStatus?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<QuestionReportInfoDto>>> {
        val response = questionReportService.getAllQuestionReport(pageable, reportStatus)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "질문 신고 상세 정보 조히",
        description = "질문 신고 id를 통해 질문 신고 상세 정보 조회"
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
    @GetMapping("/report/{questionReportId}")
    fun getQuestionReportDetail(@PathVariable questionReportId: Long):
        ResponseEntity<SuccessDataResponse<QuestionReportDetailDto>> {
        val response = questionReportService.getQuestionReportDetail(questionReportId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "질문 신고 처리",
        description = "질문 신고 id와 reportStatus(COMPLETED, REJECTED)를 통해 질문 신고 처리"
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
    @PostMapping("/report/{questionReportId}")
    fun changeQuestionReportStatus(@PathVariable questionReportId: Long, @RequestParam reportStatus: ReportStatus):
        ResponseEntity<SuccessDataResponse<UpdateQuestionReportResDto>> {
        val response = questionReportService.updateQuestionReportStatus(questionReportId, reportStatus)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }
}
