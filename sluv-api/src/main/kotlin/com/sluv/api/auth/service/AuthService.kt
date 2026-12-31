package com.sluv.api.auth.service

import com.sluv.api.auth.dto.response.AuthResponse
import com.sluv.api.closet.service.ClosetService
import com.sluv.common.jwt.JwtProvider
import com.sluv.domain.auth.dto.SocialUserInfoDto
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.exception.UserNoFCMException
import com.sluv.domain.user.service.UserDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val jwtProvider: JwtProvider,
    private val userDomainService: UserDomainService,
    private val closetService: ClosetService
) {

    @Transactional(readOnly = true)
    fun getAuthResDto(user: User): AuthResponse {
        return AuthResponse.of(
            jwtProvider.createAccessToken(user.id),
            user.userStatus
        )
    }

    @Transactional
    fun getOrCreateUser(userInfoDto: SocialUserInfoDto, snsType: SnsType?, fcm: String?): User {
        var user = userDomainService.findBySnsWithEmailOrNull(userInfoDto.email, snsType)
        if (user == null) {
            user = userDomainService.createUser(User.toEntity(userInfoDto, snsType, fcm))
            // 생성과 동시에 기본 Closet 생성
            closetService.postBasicCloset(user)
        }
        changeFcm(user.id, fcm)
        return user
    }

    fun checkFcm(user: User) {
        if (user.fcmToken == null) {
            throw UserNoFCMException()
        }
    }

    @Transactional
    fun changeFcm(userId: Long?, fcmToken: String?) {
        val user = userDomainService.findById(userId)
        user.changeFcmToken(fcmToken)
    }

    @Transactional(readOnly = true)
    fun findLogInUser(userId: Long?): User? {
        return userDomainService.findById(userId)
    }

    @Transactional
    fun logout(userId: Long?) {
        val user = userDomainService.findById(userId)
        user.changeFcmToken(null)
    }

}
