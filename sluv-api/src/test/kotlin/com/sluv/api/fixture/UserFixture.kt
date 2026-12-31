package com.sluv.api.fixture

import com.sluv.domain.auth.dto.SocialUserInfoDto
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserAge
import com.sluv.domain.user.enums.UserGender

object UserFixture {
    @JvmStatic
    fun 카카오_유저_생성(): User {
        val info = createSocialUser("kakaoUser@email.com", "http://kakaoUser.com")
        return User.toEntity(info, SnsType.KAKAO, "testfcm")
    }

    @JvmStatic
    fun 구글_유저_생성(): User {
        val info = createSocialUser("googleUser@email.com", "http://googleUser.com")
        return User.toEntity(info, SnsType.GOOGLE, "testfcm")
    }

    @JvmStatic
    fun 애플_유저_생성(): User {
        val info = createSocialUser("appleUser@email.com", "http://appleUser.com")
        return User.toEntity(info, SnsType.APPLE, "testfcm")
    }

    private fun createSocialUser(email: String, profileUrl: String): SocialUserInfoDto {
        return SocialUserInfoDto.builder().email(email).profileImgUrl(profileUrl)
            .ageRange(UserAge.UNKNOWN).gender(UserGender.UNKNOWN).build()
    }
}
