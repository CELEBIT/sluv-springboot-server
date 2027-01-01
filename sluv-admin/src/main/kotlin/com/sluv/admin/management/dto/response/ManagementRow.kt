package com.sluv.admin.management.dto.response

import java.time.LocalDateTime

data class ManagementRow(
    val id: Long, val title: String?, val status: String?, val authorName: String?, val createdAt: LocalDateTime?,
)
