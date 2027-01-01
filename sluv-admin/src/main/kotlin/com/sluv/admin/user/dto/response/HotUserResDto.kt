package com.sluv.admin.user.dto.response

import com.sluv.domain.user.dto.UserWithFollowerCountDto
import com.sluv.domain.user.entity.User
import io.swagger.v3.oas.annotations.media.Schema

data class HotUserResDto(
    var id: Long? = null,
    var nickName: String? = null,
    var imgUrl: String? = null,
    @field:Schema(description = "해당 유저의 Follower 수")
    var followerCount: Long? = null,
) {
    companion object {
        fun of(user: User, followerCount: Long): HotUserResDto = HotUserResDto(
            id = user.id,
            nickName = user.nickname,
            imgUrl = user.profileImgUrl,
            followerCount = followerCount,
        )

        fun from(countDto: UserWithFollowerCountDto): HotUserResDto = HotUserResDto(
            id = countDto.id,
            nickName = countDto.nickName,
            imgUrl = countDto.imgUrl,
            followerCount = countDto.followerCount,
        )
    }
}
