package com.sluv.api.domain.user.dto

import com.sluv.api.user.dto.request.UserProfileImgReqDto
import com.sluv.api.user.dto.request.UserProfileReqDto
import com.sluv.api.user.dto.request.UserReportReqDto
import com.sluv.api.user.dto.request.UserWithdrawReqDto
import com.sluv.api.user.dto.response.UserAlarmStatusResponse
import com.sluv.api.user.dto.response.UserIdDto
import com.sluv.api.user.dto.response.UserMypageResDto
import com.sluv.api.user.dto.response.UserSocialDto
import com.sluv.api.user.dto.response.UserTermsResDto
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.user.enums.UserReportReason
import com.sluv.domain.user.enums.UserWithdrawReason
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class UserDtoJsonTest {
    private val mapper = JsonMapper.builder().addModule(KotlinModule.Builder().build()).build()

    @ParameterizedTest(name = "{0}: JSON 필드·값·null")
    @MethodSource("serializationExamples")
    fun writesJson(name: String, sample: Any, expectedJson: String, empty: Any, expectedEmptyJson: String) {
        // given: 도메인 DTO와 명시적인 HTTP JSON 기대값
        val expected = mapper.readTree(expectedJson)
        val expectedEmpty = mapper.readTree(expectedEmptyJson)
        // when
        val actual = mapper.readTree(mapper.writeValueAsString(sample))
        val actualEmpty = mapper.readTree(mapper.writeValueAsString(empty))
        // then
        assertEquals(expected, actual, "$name JSON")
        assertEquals(expectedEmpty, actualEmpty, "$name null JSON")
    }

    @ParameterizedTest(name = "{0}: 요청 값·누락·명시적 null")
    @MethodSource("requestExamples")
    fun readsRequestJson(name: String, expected: Any, json: String, empty: Any, emptyJson: String) {
        // given: 값이 있는 입력, 필드가 누락된 입력, 명시적 null 입력
        val type = expected.javaClass
        // when
        val actual = mapper.readValue(json, type)
        val missing = mapper.readValue("{}", type)
        val explicitNull = mapper.readValue(emptyJson, type)
        // then
        assertEquals(expected, actual, "$name request values")
        assertEquals(empty, missing, "$name missing optional fields")
        assertEquals(empty, explicitNull, "$name explicit null fields")
    }

    companion object {
        private val requestCases = listOf(
            Arguments.of(
                "UserProfileImgReqDto",
                UserProfileImgReqDto(imgUrl = "imgUrl-value"),
                """{"imgUrl":"imgUrl-value"}""",
                UserProfileImgReqDto(null),
                """{"imgUrl":null}""",
            ),
            Arguments.of(
                "UserProfileReqDto",
                UserProfileReqDto(imgUrl = "imgUrl-value", nickName = "nickName-value"),
                """{"imgUrl":"imgUrl-value","nickName":"nickName-value"}""",
                UserProfileReqDto(null, null),
                """{"imgUrl":null,"nickName":null}""",
            ),
            Arguments.of(
                "UserReportReqDto",
                UserReportReqDto(reason = UserReportReason.SELLER, content = "content-value"),
                """{"reason":"SELLER","content":"content-value"}""",
                UserReportReqDto(null, null),
                """{"reason":null,"content":null}""",
            ),
            Arguments.of(
                "UserWithdrawReqDto",
                UserWithdrawReqDto(reason = UserWithdrawReason.NO_INFO, content = "content-value"),
                """{"reason":"NO_INFO","content":"content-value"}""",
                UserWithdrawReqDto(null, null),
                """{"reason":null,"content":null}""",
            ),
        )

        private val responseCases = listOf(
            Arguments.of(
                "UserAlarmStatusResponse",
                UserAlarmStatusResponse(alarmStatus = true),
                """{"alarmStatus":true}""",
                UserAlarmStatusResponse(null),
                """{"alarmStatus":null}""",
            ),
            Arguments.of(
                "UserIdDto",
                UserIdDto(id = 17L),
                """{"id":17}""",
                UserIdDto(null),
                """{"id":null}""",
            ),
            Arguments.of(
                "UserMypageResDto",
                UserMypageResDto(
                    userInfo = null,
                    followStatus = true,
                    followerCount = 17L,
                    followingCount = 17L,
                    blockStatus = true,
                    itemCount = 17L,
                    imgList = emptyList(),
                    communityCount = 17L,
                ),
                """
                {
                  "userInfo": null,
                  "followStatus": true,
                  "followerCount": 17,
                  "followingCount": 17,
                  "blockStatus": true,
                  "itemCount": 17,
                  "imgList": [],
                  "communityCount": 17
                }
                """.trimIndent(),
                UserMypageResDto(null, null, null, null, null, null, null, null),
                """
                {
                  "userInfo": null,
                  "followStatus": null,
                  "followerCount": null,
                  "followingCount": null,
                  "blockStatus": null,
                  "itemCount": null,
                  "imgList": null,
                  "communityCount": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "UserSocialDto",
                UserSocialDto(email = "email-value", snsType = SnsType.KAKAO),
                """{"email":"email-value","snsType":"KAKAO"}""",
                UserSocialDto(null, null),
                """{"email":null,"snsType":null}""",
            ),
            Arguments.of(
                "UserTermsResDto",
                UserTermsResDto(termsStatus = true),
                """{"termsStatus":true}""",
                UserTermsResDto(null),
                """{"termsStatus":null}""",
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = requestCases + responseCases

        @JvmStatic
        fun requestExamples(): List<Arguments> = requestCases
    }
}
