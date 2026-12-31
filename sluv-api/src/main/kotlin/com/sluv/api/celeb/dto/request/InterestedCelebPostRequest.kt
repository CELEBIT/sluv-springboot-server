package com.sluv.api.celeb.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class InterestedCelebPostRequest(
    @field:Schema(description = "유저가 선택한 관심셀럽의 Id 리스트")
    var celebIdList: List<Long?>? = null,
    @field:Schema(description = "유저가 선택한 뉴관심셀럽의 이름 리스트")
    var celebNameList: List<String?>? = null,
)
