package com.sluv.api.notice.dto.response

import com.sluv.domain.notice.entity.Notice
import com.sluv.domain.notice.enums.NoticeType
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class NoticeSimpleResponse(
    @field:Schema(description = "공지사항 id")
    var id: Long? = null,
    @field:Schema(description = "공지사항 제목")
    var title: String? = null,
    @field:Schema(description = "공지사항 공지일")
    var createdAt: LocalDateTime? = null,
    @field:Schema(description = "공지사항 타입")
    var noticeType: NoticeType? = null,
) {
    companion object {
        @JvmStatic
        fun from(notice: Notice): NoticeSimpleResponse {
            return NoticeSimpleResponse(
                id = notice.id,
                title = notice.title,
                createdAt = notice.createdAt,
                noticeType = notice.noticeType,
            )
        }
    }
}
