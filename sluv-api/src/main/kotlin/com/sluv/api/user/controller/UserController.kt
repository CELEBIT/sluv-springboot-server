package com.sluv.api.user.controller

import com.sluv.api.closet.dto.response.ClosetResponse
import com.sluv.api.comment.dto.response.CommentSimpleResponse
import com.sluv.api.common.response.PaginationCountResponse
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.user.dto.response.UserAlarmStatusResponse
import com.sluv.api.user.dto.response.UserMypageResDto
import com.sluv.api.user.dto.request.UserProfileImgReqDto
import com.sluv.api.user.dto.request.UserProfileReqDto
import com.sluv.api.user.dto.response.UserSocialDto
import com.sluv.api.user.dto.response.UserTermsResDto
import com.sluv.api.user.dto.request.UserWithdrawReqDto
import com.sluv.api.user.service.UserService
import com.sluv.common.annotation.CurrentUserId
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.user.dto.UserSearchInfoDto
import io.swagger.v3.oas.annotations.Operation
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/user")
class UserController(
    private val userService: UserService
) {

    @Operation(
        summary = "*유저의 프로필 설정 및 수정", description = ("최초 회원 가입 시 유저의 프로필 설정 및 추후 유저의 프로필 수정" +
                "\n User의 Status가 \"PENDING_PROFILE\" 일 경우 설정 후 Status를 \"PENDING_CELEB\"로 변경" +
                "\n User의 Status가 \"ACTIVE\" 일 경우 프로필 정보만 수정" +
                "\n (User Id Token 필요)" +
                "\n \"PENDING_PROFILE\"로 등록 후 User Id Token이 발급되기 때문에 ")
    )
    @PostMapping("/profile")
    fun postUserProfile(@CurrentUserId userId: Long?, @RequestBody dto: UserProfileReqDto):
        ResponseEntity<SuccessResponse> {
        userService.postUserProfile(userId, dto)
        return ResponseEntity.ok().body(SuccessResponse())
    }

    @Operation(summary = "특정 유저의 마이페이지 조회", description = "User 토큰 필요")
    @GetMapping("/{userId}/mypage")
    fun getTargetUserMypage(@CurrentUserId userId: Long?, @PathVariable("userId") targetId: Long):
        ResponseEntity<SuccessDataResponse<UserMypageResDto>> {
        val response = userService.getUserMypage(userId, targetId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "현재 유저의 마이페이지 조회", description = "User 토큰 필요")
    @GetMapping("/mypage")
    fun getUserMypage(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<UserMypageResDto>> {
        val response = userService.getUserMypage(userId, null)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "특정 유저의 아이템 목록 조회", description = "User 토큰 필요. Pagination 적용.")
    @GetMapping("/{userId}/item")
    fun getUserItem(@CurrentUserId userId: Long?, @PathVariable("userId") targetId: Long, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>?>> {
        val response = userService.getUserItem(userId, targetId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*특정 유저의 옷장 목록 조회", description = "User 토큰 필요. Pagination 적용.")
    @GetMapping("/{userId}/closet")
    fun getUserCloset(@CurrentUserId userId: Long?, @PathVariable("userId") targetId: Long, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ClosetResponse>?>> {
        val response = userService.getUserCloset(userId, targetId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*유저의 이메일, 소셜 종류 조회", description = "User 토큰 필요.")
    @GetMapping("/social")
    fun getUserSocialData(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<UserSocialDto>> {
        val response = userService.getUserSocialData(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*유저의 프로필 이미지 수정", description = "User 토큰 필요. Pagination 적용.")
    @PatchMapping("/profileImg")
    fun patchUserProfileImg(@CurrentUserId userId: Long?, @RequestBody dto: UserProfileImgReqDto):
        ResponseEntity<SuccessResponse> {

        userService.patchUserProfileImg(userId, dto)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*유저의 프로필 이미지 삭제", description = "null로 변경. User 토큰 필요.")
    @DeleteMapping("/profileImg")
    fun deleteUserProfileImg(@CurrentUserId userId: Long?): ResponseEntity<SuccessResponse> {

        userService.deleteUserProfileImg(userId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(
        summary = "*유저가 작성한 Item 게시글 조회",
        description = "User 토큰 필요. Pagination 적용."
    )
    @GetMapping("/item")
    fun getUserUploadItem(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationCountResponse<ItemSimpleDto>?>> {
        val response = userService.getUserUploadItem(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*유저가 작성한 Question 게시글 조회",
        description = "User 토큰 필요. Pagination 적용."
    )
    @GetMapping("/question")
    fun getUserUploadQuestion(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationCountResponse<QuestionSimpleResDto>?>> {

        val response = userService.getUserUploadQuestion(
            userId,
            pageable
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*유저가 작성한 Comment 게시글 조회",
        description = "User 토큰 필요. Pagination 적용."
    )
    @GetMapping("/comment")
    fun getUserUploadComment(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationCountResponse<CommentSimpleResponse>?>> {
        val response = userService.getUserUploadComment(
            userId,
            pageable
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    /**
     * 1. 팔로워수 2. 아이템 업로드 수 3. item Like 받은 수 4. question Like 받은 수 5. comment Like 받은 수
     */
    @Operation(
        summary = "*인기 스러버 조회",
        description = "User 토큰 필요. 정적으로 10개 검색\n isNewCeleb이 null일 경우 정식 셀럽으로 간주"
    )
    @GetMapping("/hotSluver")
    fun getHotSluver(
        @CurrentUserId userId: Long?,
        @RequestParam("celebId") celebId: Long?,
        @RequestParam("isNewCeleb") isNewCeleb: Boolean?
    ): ResponseEntity<SuccessDataResponse<List<UserSearchInfoDto>?>> {
        val response = userService.getHotSluver(userId, celebId, isNewCeleb)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*약관 동의", description = "광고성 정보 수신 및 마케팅 활용 동의")
    @PostMapping("/terms")
    fun postTerms(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<UserTermsResDto>> {
        val response = userService.postTerms(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*약관 동의 상태 조회", description = "광고성 정보 수신 및 마케팅 활용 동의 상태 조회")
    @GetMapping("/terms")
    fun getUserTermsStatus(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<UserTermsResDto>> {
        val response = userService.findUserTermsStatus(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*회원 탈퇴", description = "회원 탈퇴 기능")
    @PostMapping("/withdraw")
    fun withdrawUser(@CurrentUserId userId: Long?, @RequestBody dto: UserWithdrawReqDto):
        ResponseEntity<SuccessResponse> {
        userService.withdrawUser(userId, dto)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "사용자 알람 수신 여부 수정", description = "기본값 false, 호출 시 현재 상태의 반대로 수정")
    @PatchMapping("/alarm-status")
    fun changeUserAlarmStatus(@CurrentUserId userId: Long?):
        ResponseEntity<SuccessDataResponse<UserAlarmStatusResponse>> {
        val response = userService.changeAlarmStatus(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

}
