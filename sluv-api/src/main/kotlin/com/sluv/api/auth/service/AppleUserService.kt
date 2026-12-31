package com.sluv.api.auth.service

import com.sluv.api.auth.dto.request.AuthRequest
import com.sluv.api.auth.service.AuthService
import com.sluv.common.jwt.exception.InvalidateTokenException
import com.sluv.domain.auth.dto.SocialUserInfoDto
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserAge
import com.sluv.domain.user.enums.UserGender
import com.sluv.infra.oauth.apple.ApplePlatformClient
import java.util.Base64
import java.util.regex.Pattern
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.core.JacksonException
import tools.jackson.databind.ObjectMapper

@Service
class AppleUserService(
    private val authService: AuthService,
    private val applePlatformClient: ApplePlatformClient
) {
    private val objectMapper: ObjectMapper = ObjectMapper()

    @Transactional
    @Throws(Exception::class)
    fun appleLogin(request: AuthRequest): User? {
        val identityToken = request.accessToken
        // 1. 검증
        if (!applePlatformClient.verifyIdToken(identityToken)) {
            throw InvalidateTokenException()
        }

        // 2. UserInfoDto 생성
        val userInfo = getAppleUserInfo(identityToken ?: throw NullPointerException())

        // 3. idToken의 정보로 DB 탐색 및 등록
        return authService.getOrCreateUser(userInfo, SnsType.APPLE, request.fcm)
    }

    /**
     * identityToken의 정보 SocialUserDto로 변환
     *
     * @param identityToken
     * @return SocialUserInfoDto
     * @throws JacksonException
     */
    @Throws(JacksonException::class)
    private fun getAppleUserInfo(identityToken: String): SocialUserInfoDto {
        val pieces = Pattern.compile("\\.").split(identityToken)
        val payloadBytes = Base64.getUrlDecoder().decode(pieces[1])
        val payload = String(payloadBytes, java.nio.charset.Charset.defaultCharset())
        val jsonNode = objectMapper.readTree(payload)
        val email = jsonNode.get("email").asText()
        val profileImgUrl = optionalText(jsonNode, "picture")
        val gender = optionalText(jsonNode, "gender")
        val ageRange = optionalText(jsonNode, "birthdate")

        return SocialUserInfoDto.builder().email(email).profileImgUrl(profileImgUrl).gender(convertGender(gender))
            .ageRange(convertAge(ageRange)).build()
    }

    private fun optionalText(jsonNode: tools.jackson.databind.JsonNode, field: String): String? {
        try {
            return jsonNode.get(field).asText()
        } catch (e: Exception) {
            return null
        }
    }

    private fun convertGender(gender: String?): UserGender {
        var userGender = UserGender.UNKNOWN
        if (gender != null) {
            if (gender.equals("male")) {
                userGender = UserGender.MALE
            }
            if (gender.equals("female")) {
                userGender = UserGender.FEMALE
            }
        }
        return userGender
    }

    private fun convertAge(age: String?): UserAge {
        if (age == null) return UserAge.UNKNOWN

        val ageParts = Pattern.compile("-").split(age)
        val startAge = Integer.parseInt(ageParts[0])

        return UserAge.entries.firstOrNull { range -> startAge == range.startAge } ?: UserAge.UNKNOWN
    }

}
