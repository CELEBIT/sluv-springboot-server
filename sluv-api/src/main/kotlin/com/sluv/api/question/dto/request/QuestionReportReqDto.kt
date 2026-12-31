package com.sluv.api.question.dto.request

import com.sluv.domain.question.enums.QuestionReportReason

data class QuestionReportReqDto(var reason: QuestionReportReason? = null, var content: String? = null)
