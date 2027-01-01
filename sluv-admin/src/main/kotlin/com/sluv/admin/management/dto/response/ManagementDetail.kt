package com.sluv.admin.management.dto.response

import com.sluv.admin.review.dto.response.ReviewSource

data class ManagementDetail(
    val id: Long, val fields: Map<String, String>, val version: String, val source: ReviewSource,
)
