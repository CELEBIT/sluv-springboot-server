package com.sluv.api.auth.service

import com.sluv.api.auth.dto.request.AuthRequest
import com.sluv.api.auth.service.AuthService
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.user.entity.User
import com.sluv.infra.oauth.kakao.KakaoPlatformClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.core.JacksonException

@Service
class KakaoUserService(
    private val authService: AuthService,
    private val kakaoPlatformClient: KakaoPlatformClient
) {

    @Transactional
    @Throws(JacksonException::class)
    fun kakaoLogin(request: AuthRequest): User? {
        val accessToken = request.accessToken
        // 1. accessToken으로 user 정보 요청
        val userInfo = kakaoPlatformClient.getKakaoUserInfo(accessToken)
        // 2. user 정보로 DB 탐색 및 등록
        return authService.getOrCreateUser(userInfo, SnsType.KAKAO, request.fcm)
    }

}
