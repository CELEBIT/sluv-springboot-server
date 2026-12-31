package com.sluv.api.notice.controller

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.notice.dto.response.NoticeDetailResponse
import com.sluv.api.notice.dto.response.NoticeSimpleResponse
import com.sluv.api.notice.service.NoticeService
import io.swagger.v3.oas.annotations.Operation
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/notice")
class NoticeController(
    private val noticeService: NoticeService
) {
    @Operation(
        summary = "공지사항 리스트 조회",
        description = "- 공지사항 리스트 조회 API\n\n- Pagination 적용\n",
    )
    @GetMapping("")
    fun getAllNotice(pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<NoticeSimpleResponse>>> {
        val response = noticeService.getAllNotice(pageable)
        val body = SuccessDataResponse.from(response)
        return ResponseEntity.ok().body(body)
    }

    @Operation(
        summary = "공지사항 상세 조회",
        description = "- 공지사항 상세 조회 API\n\n- 상세 조회할 공지사항의 Id를 PathVariable로 받음.\n",
    )
    @GetMapping("/{noticeId}")
    fun getNoticeDetail(@PathVariable("noticeId") noticeId: Long?):
        ResponseEntity<SuccessDataResponse<NoticeDetailResponse>> {
        val response = noticeService.getNoticeDetail(noticeId)
        val body = SuccessDataResponse.from(response)
        return ResponseEntity.ok().body(body)
    }
}
