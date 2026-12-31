package com.sluv.api.celeb.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class NewCelebPostRequest(@field:Schema(description = "뉴셀럽의 이름") var newCelebName: String? = null)
