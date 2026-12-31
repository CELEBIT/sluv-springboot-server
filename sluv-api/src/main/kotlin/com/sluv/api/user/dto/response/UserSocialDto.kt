package com.sluv.api.user.dto.response

import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.user.entity.User
import io.swagger.v3.oas.annotations.media.Schema
import java.io.Serializable

data class UserSocialDto(
    @field:Schema(description = "사용자 Email")
    var email: String? = null,
    @field:Schema(description = "사용자 Social 종류")
    var snsType: SnsType? = null,
) : Serializable {
    companion object {
        @JvmStatic
        fun from(user: User): UserSocialDto {
            return UserSocialDto(user.email, user.snsType)
        }
        private const val serialVersionUID: Long = 3393657417316879639L
    }
}
