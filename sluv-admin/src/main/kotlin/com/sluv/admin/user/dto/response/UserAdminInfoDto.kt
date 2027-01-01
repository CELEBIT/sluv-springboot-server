package com.sluv.admin.user.dto.response

import com.sluv.domain.user.dto.UserReportStackDto
import com.sluv.domain.user.enums.UserStatus
import io.swagger.v3.oas.annotations.media.Schema

data class UserAdminInfoDto(
    val userId: Long? = null,
    val nickname: String? = null,
    val profileImgUrl: String? = null,
    val userStatus: UserStatus? = null,
    @field:Schema(description = "처리 대기 중인 신고 수")
    val waitingReportCount: Long? = null,
    @field:Schema(description = "승인된 누적 신고 수")
    val reportStackCount: Long? = null,
) {
    companion object {
        fun from(dto: UserReportStackDto): UserAdminInfoDto = UserAdminInfoDto(
            userId = dto.userId,
            nickname = dto.nickname,
            profileImgUrl = dto.profileImgUrl,
            userStatus = dto.userStatus,
            waitingReportCount = dto.waitingReportCount,
            reportStackCount = dto.reportStackCount,
        )
    }
}
