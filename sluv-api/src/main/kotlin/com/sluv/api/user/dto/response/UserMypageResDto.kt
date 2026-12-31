package com.sluv.api.user.dto.response

import com.sluv.domain.user.dto.UserInfoDto
import com.sluv.domain.user.entity.User
import io.swagger.v3.oas.annotations.media.Schema

data class UserMypageResDto(
    @field:Schema(description = "해당 유저의 정보")
    var userInfo: UserInfoDto? = null,
    @field:Schema(description = "현재 유저 -> 해당 유저 팔로워 여부")
    var followStatus: Boolean? = null,
    @field:Schema(description = "해당 유저의 팔로워 수")
    var followerCount: Long? = null,
    @field:Schema(description = "해당 유저의 팔로잉 수")
    var followingCount: Long? = null,
    @field:Schema(description = "해당 유저의 차단 상태")
    var blockStatus: Boolean? = null,
    @field:Schema(description = "해당 유저가 작성한 아이템 개수")
    var itemCount: Long? = null,
    @field:Schema(description = "해당 유저가 최근 작성한 아이템 2개의 대표이미지")
    var imgList: List<String?>? = null,
    @field:Schema(description = "해당 유저가 작성한 Question + Comment 개수")
    var communityCount: Long? = null,
) {
    companion object {
        @JvmStatic
        fun of(
            user: User?,
            followStatus: Boolean?,
            followerCount: Long?,
            followingCount: Long?,
            blockStatus: Boolean,
            itemCount: Long?,
            imgList: List<String?>?,
            communityCount: Long?
        ): UserMypageResDto {

            return UserMypageResDto(
                UserInfoDto.of(user),
                followStatus,
                followerCount,
                followingCount,
                blockStatus,
                itemCount,
                imgList,
                communityCount
            )
        }
    }
}
