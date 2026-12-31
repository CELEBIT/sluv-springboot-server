package com.sluv.api.user.dto.response

import com.sluv.domain.user.entity.User
import io.swagger.v3.oas.annotations.media.Schema

data class UserTermsResDto(@field:Schema(description = "광고성 정보 수신 및 마케팅 활용 동의 상태") var termsStatus: Boolean? = null) {
    companion object {
        @JvmStatic
        fun from(user: User): UserTermsResDto {
            return UserTermsResDto(user.termsStatus)
        }

    }
}
