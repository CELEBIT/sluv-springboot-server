package com.sluv.admin.brand.dto.request

data class NewBrandRegisterRequest(
    val newBrandId: Long? = null,
    val krName: String? = null,
    val enName: String? = null,
    val imageUrl: String? = null,
)
