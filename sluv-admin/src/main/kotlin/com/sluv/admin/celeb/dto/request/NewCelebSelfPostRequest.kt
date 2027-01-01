package com.sluv.admin.celeb.dto.request

data class NewCelebSelfPostRequest(
    val newCelebId: Long? = null,
    val parentId: Long? = null,
    val categoryId: Long? = null,
    val krName: String? = null,
    val enName: String? = null,
)
