package com.sluv.api.auth.service

import com.sluv.api.auth.dto.request.AuthRequest
import com.sluv.api.auth.service.AuthService
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.user.entity.User
import com.sluv.infra.oauth.google.GooglePlatformClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class GoogleUserService(
    private val authService: AuthService,
    private val googlePlatformClient: GooglePlatformClient
) {

    @Transactional
    fun googleLogin(request: AuthRequest): User? {
        val idToken = request.accessToken
        // 1. idToken 검증
        val verifiedIdToken = googlePlatformClient.verifyIdToken(idToken)
        // 2. user 정보로 DB 탐색 및 등록
        return authService.getOrCreateUser(verifiedIdToken, SnsType.GOOGLE, request.fcm)
    }

}
