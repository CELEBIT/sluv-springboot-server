package com.sluv.api.fixture

import com.sluv.domain.notice.entity.Notice
import com.sluv.domain.notice.enums.NoticeStatus.ACTIVE
import com.sluv.domain.notice.enums.NoticeType.ETC

object NoticeFixture {
    @JvmStatic
    fun 공지_생성(title: String?, content: String?): Notice {
        return Notice.builder().title(title).content(content).noticeType(ETC).status(ACTIVE).build()
    }
}
