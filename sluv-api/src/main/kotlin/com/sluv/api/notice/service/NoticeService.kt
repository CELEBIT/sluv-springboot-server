package com.sluv.api.notice.service

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.notice.dto.NoticeDetailResponse
import com.sluv.api.notice.dto.NoticeSimpleResponse
import com.sluv.domain.notice.service.NoticeDomainService
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NoticeService(
    private val noticeDomainService: NoticeDomainService,
) {
    @Transactional(readOnly = true)
    fun getAllNotice(pageable: Pageable?): PaginationResponse<NoticeSimpleResponse> {
        val noticePage = noticeDomainService.getAllNotice(pageable)

        val content = noticePage.stream()
            .map(NoticeSimpleResponse::from)
            .toList()

        return PaginationResponse.of(noticePage, content)
    }

    @Transactional(readOnly = true)
    fun getNoticeDetail(noticeId: Long?): NoticeDetailResponse {
        val notice = noticeDomainService.findById(noticeId)

        return NoticeDetailResponse.from(notice)
    }
}
