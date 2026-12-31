package com.sluv.api.common.fixture

import com.fasterxml.jackson.annotation.JsonProperty
import com.sluv.domain.notice.enums.NoticeType
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import java.time.LocalDateTime

data class HttpJsonRequest(
    @field:NotBlank
    val name: String?,
    @field:Min(1)
    val quantity: Int? = 1,
    @get:JsonProperty("isVisible")
    val isVisible: Boolean? = true,
    val scheduledAt: LocalDateTime? = null,
    val note: String? = null,
    val type: NoticeType? = null
)
