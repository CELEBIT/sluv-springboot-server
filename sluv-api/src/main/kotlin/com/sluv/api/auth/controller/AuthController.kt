package com.sluv.api.auth.controller

import com.sluv.api.auth.dto.request.AuthRequest
import com.sluv.api.auth.dto.request.AutoLoginRequest
import com.sluv.api.auth.dto.response.AuthResponse
import com.sluv.api.auth.dto.response.AutoLoginResponse
import com.sluv.api.auth.service.AppleUserService
import com.sluv.api.auth.service.AuthService
import com.sluv.api.auth.service.GoogleUserService
import com.sluv.api.auth.service.KakaoUserService
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.common.annotation.CurrentUserId
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.user.entity.User
import com.sluv.infra.counter.visit.VisitCounter
import io.swagger.v3.oas.annotations.Operation
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/auth")
class AuthController(
    private val kakaoUserService: KakaoUserService,
    private val googleUserService: GoogleUserService,
    private val appleUserService: AppleUserService,
    private val authService: AuthService,
    private val visitCounter: VisitCounter
) {

    @Operation(
        summary = "소셜 로그인",
        description = "KAKAO:[AccessToken], GOOGLE, APPLE: [IdToken]"
    )
    @PostMapping("/social-login")
    @Throws(Exception::class)
    fun socialLogin(@RequestBody request: AuthRequest): ResponseEntity<SuccessDataResponse<AuthResponse?>> {
        var loginUser: User? = null
        val userSnsType = SnsType.fromString(request.snsType)
        when (userSnsType) {
            SnsType.KAKAO -> loginUser = kakaoUserService.kakaoLogin(request)
            SnsType.GOOGLE -> loginUser = googleUserService.googleLogin(request)
            SnsType.APPLE -> loginUser = appleUserService.appleLogin(request)
            else -> Unit
        }
        visitCounter.countVisit((loginUser ?: throw NullPointerException()).id)
        val response = authService.getAuthResDto(loginUser)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Deprecated("기존 API")
    @Operation(summary = "*자동 로그인", description = "토큰 만료 시 error code : 4002")
    @GetMapping("/auto-login")
    fun autoLogin(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<AutoLoginResponse?>> {
        visitCounter.countVisit(userId)
        val user = authService.findLogInUser(userId)
        //        authService.checkFcm(user);
        val response = AutoLoginResponse.from(user ?: throw NullPointerException())
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*자동 로그인", description = "토큰 만료 시 error code : 4002")
    @PostMapping("/auto-login")
    fun autoLoginWithFcm(@CurrentUserId userId: Long?, @RequestBody request: AutoLoginRequest?):
        ResponseEntity<SuccessDataResponse<AutoLoginResponse?>> {
        visitCounter.countVisit(userId)
        if (request != null) {
            authService.changeFcm(userId, request.fcm)
        }
        val user = authService.findLogInUser(userId)
        //        authService.checkFcm(user);
        val response = AutoLoginResponse.from(user ?: throw NullPointerException())
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*FCM 토큰 갱신", description = "FCM 토큰을 갱신")
    @PostMapping("/fcm")
    fun changeFcm(@CurrentUserId userId: Long?, @RequestBody dto: AutoLoginRequest): ResponseEntity<SuccessResponse> {
        authService.changeFcm(userId, dto.fcm)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*로그아웃", description = "사용자의 FCM 토큰 삭제")
    @PostMapping("/logout")
    fun logout(@CurrentUserId userId: Long?): ResponseEntity<SuccessResponse> {
        authService.logout(userId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

}
