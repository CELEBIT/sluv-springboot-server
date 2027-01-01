package com.sluv.admin.management.dto.response

data class ManagementListing(
    val content: List<ManagementRow>, val page: Int, val hasNext: Boolean, val totalElements: Long,
)
