package com.sluv.api.item.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class HashtagRequestDto(@field:Schema(description = "새로 등록할 해쉬태그명") var hashtagContent: String? = null)
