package com.sluv.api.user.service

import com.sluv.api.closet.dto.response.ClosetResponse
import com.sluv.api.comment.dto.response.CommentSimpleResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationCountResponse
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.item.helper.ItemHelper
import com.sluv.api.item.service.ItemCacheService
import com.sluv.api.item.service.TempItemService
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.user.dto.internal.UserMypageActivity
import com.sluv.api.user.dto.request.UserProfileImgReqDto
import com.sluv.api.user.dto.request.UserProfileReqDto
import com.sluv.api.user.dto.request.UserWithdrawReqDto
import com.sluv.api.user.dto.response.UserAlarmStatusResponse
import com.sluv.api.user.dto.response.UserMypageResDto
import com.sluv.api.user.dto.response.UserSocialDto
import com.sluv.api.user.dto.response.UserTermsResDto
import com.sluv.api.user.service.UserService
import com.sluv.api.user.service.UserWithdrawDataService
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.enums.CommentStatus
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.enums.ItemStatus
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.enums.QuestionStatus
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.dto.UserSearchInfoDto
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserStatus
import com.sluv.domain.user.exception.UserNicknameDuplicatedException
import com.sluv.domain.user.service.FollowDomainService
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import com.sluv.domain.user.service.UserWithdrawDomainService
import com.sluv.infra.discord.WebHookService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userDomainService: UserDomainService,
    private val followDomainService: FollowDomainService,
    private val itemDomainService: ItemDomainService,
    private val questionDomainService: QuestionDomainService,
    private val commentDomainService: CommentDomainService,
    private val itemImgDomainService: ItemImgDomainService,
    private val itemScrapDomainService: ItemScrapDomainService,
    private val closetDomainService: ClosetDomainService,
    private val userWithdrawDomainService: UserWithdrawDomainService,
    private val userBlockDomainService: UserBlockDomainService,
    private val itemHelper: ItemHelper,
    private val questionResponseAssembler: QuestionResponseAssembler,
    private val itemCacheService: ItemCacheService,
    private val webHookService: WebHookService,
    private val userWithdrawDataService: UserWithdrawDataService,
    private val tempItemService: TempItemService
) {

    @Transactional
    fun postUserProfile(userId: Long?, dto: UserProfileReqDto) {
        val currentUser = userDomainService.findById(userId)
        itemCacheService.deleteAllItemCacheByUserId(userId)
        // 닉네임 중복 검사
        val nicknameExistsStatus = userDomainService.existsByNickname(dto.nickName)
        if (nicknameExistsStatus) {
            throw UserNicknameDuplicatedException()
        }

        currentUser.changeNickname(dto.nickName)
        currentUser.changeProfileImgUrl(dto.imgUrl)

        val status = currentUser.userStatus ?: throw NullPointerException()
        if (status == UserStatus.PENDING_PROFILE) {
            currentUser.changeUserStatus(UserStatus.PENDING_CELEB)
        }
    }

    @Transactional(readOnly = true)
    fun getUserMypage(userId: Long?, targetId: Long?): UserMypageResDto? {
        val viewer = userDomainService.findById(userId)
        if (targetId == null) {
            val target = viewer ?: throw NullPointerException()
            val activity = loadOwnMypageActivity(target)
            return assembleMypage(viewer, target, activity)
        }

        val target = userDomainService.findById(targetId) ?: throw NullPointerException()
        return assembleMypage(viewer, target, UserMypageActivity(null, null, null))
    }

    @Transactional(readOnly = true)
    fun getUserItem(userId: Long?, targetId: Long?, pageable: Pageable?): PaginationResponse<ItemSimpleDto>? {
        val user = userDomainService.findById(userId)
        val itemPage = itemDomainService.getUserAllItem(targetId, pageable)

        val content = itemPage.asSequence()
            .map { item: Item ->
                itemHelper.convertItemToSimpleResDto(
                    item,
                    user
                )
            }
            .toUnmodifiableList()

        return PaginationResponse.of(itemPage, content)
    }

    @Transactional(readOnly = true)
    fun getUserCloset(userId: Long?, targetId: Long?, pageable: Pageable?): PaginationResponse<ClosetResponse>? {
        val user = userDomainService.findById(userId)
        val closets = loadUserClosets(user, targetId, pageable)
        val content = closets.asSequence().map { closet ->
            val itemCount = itemScrapDomainService.countByClosetId(closet.id)
            ClosetResponse.of(closet, itemCount)
        }.toUnmodifiableList()

        return PaginationResponse.of(closets, content)
    }

    @Transactional
    fun patchUserProfileImg(userId: Long?, dto: UserProfileImgReqDto) {
        val user = userDomainService.findById(userId)
        UserService.log.info("User Profile Img Change. User: {}", user.id)
        UserService.log.info("Change URL: {}", dto.imgUrl)
        user.changeProfileImgUrl(dto.imgUrl)
        userDomainService.saveUser(user)
    }

    @Transactional
    fun deleteUserProfileImg(userId: Long?) {
        val user = userDomainService.findById(userId)
        UserService.log.info("User Profile Img Delete. User: {}", user.id)
        user.changeProfileImgUrl(null)
        userDomainService.saveUser(user)
    }

    /**
     * 현재 유저가 업로드한 아이템 조회
     */
    @Transactional(readOnly = true)
    fun getUserUploadItem(userId: Long?, pageable: Pageable?): PaginationCountResponse<ItemSimpleDto> {
        val user = userDomainService.findById(userId)
        // 현재 유저가 업로드한 아이템 조회
        val itemPage = itemDomainService.getUserAllItem(user.id, pageable)
        // content 제작
        val content = itemPage.asSequence()
            .map { item: Item ->
                itemHelper.convertItemToSimpleResDto(
                    item,
                    user
                )
            }.toUnmodifiableList()

        return PaginationCountResponse<ItemSimpleDto>(
            itemPage.hasNext(), itemPage.number, content,
            itemPage.totalElements
        )
    }

    /**
     * 현재 유저가 업로그한 Question 조회
     */
    @Transactional(readOnly = true)
    fun getUserUploadQuestion(userId: Long?, pageable: Pageable?): PaginationCountResponse<QuestionSimpleResDto> {
        val user = userDomainService.findById(userId)
        val questionPage = questionDomainService.getUserAllQuestion(user, pageable)

        val content = questionPage.asSequence()
            .map { question: Question ->
                questionResponseAssembler.getQuestionSimpleResponse(
                    question
                )
            }
            .toUnmodifiableList()

        return PaginationCountResponse<QuestionSimpleResDto>(
            questionPage.hasNext(), questionPage.number, content,
            questionPage.totalElements
        )
    }

    /**
     * 현재 유저가 업로그한 Comment 조회
     */
    @Transactional(readOnly = true)
    fun getUserUploadComment(userId: Long?, pageable: Pageable?): PaginationCountResponse<CommentSimpleResponse> {
        val user = userDomainService.findById(userId)
        val commentPage = commentDomainService.getUserAllComment(user, pageable)

        val content = commentPage.asSequence()
            .map { comment: Comment ->
                CommentSimpleResponse.from(comment)
            }.toUnmodifiableList()

        return PaginationCountResponse<CommentSimpleResponse>(
            commentPage.hasNext(), commentPage.number, content,
            commentPage.totalElements
        )
    }

    @Transactional(readOnly = true)
    fun getHotSluver(userId: Long?, celebId: Long?, isNewCeleb: Boolean?): List<UserSearchInfoDto> {
        val user = userDomainService.findByIdOrNull(userId)
        val blockedUserIds = getHotSluverBlockedUsers(userId)
        val users = selectHotSluvers(user, celebId, isNewCeleb, blockedUserIds)

        return users.asSequence().map { target -> toHotSluverResponse(user, target) }.toUnmodifiableList()
    }

    @Transactional
    fun postTerms(userId: Long?): UserTermsResDto? {
        val user = userDomainService.findById(userId)
        user.changeTermStatus(!user.termsStatus)
        userDomainService.saveUser(user)
        return UserTermsResDto.from(user)
    }

    @Transactional
    fun withdrawUser(userId: Long?, dto: UserWithdrawReqDto) {
        val user = userDomainService.findById(userId)
        user.changeUserStatus(UserStatus.DELETED)
        userDomainService.saveUser(user)

        userWithdrawDataService.withdrawItemByUserId(user.id)
        userWithdrawDataService.withdrawQuestionByUserId(user.id)
        userWithdrawDataService.withdrawFollowByUserId(user.id)
        userWithdrawDataService.withdrawCelebByUserId(user.id)
        userWithdrawDataService.withdrawUserByUserId(user.id)

        userWithdrawDomainService.saveUserWithdraw(user, dto.reason, dto.content)
        webHookService.sendWithdrawMessage(user, dto.reason, dto.content)

    }

    @Transactional(readOnly = true)
    fun getUserSocialData(userId: Long?): UserSocialDto? {
        val user = userDomainService.findById(userId)
        return UserSocialDto.from(user)
    }

    @Transactional(readOnly = true)
    fun findUserTermsStatus(userId: Long?): UserTermsResDto? {
        val user = userDomainService.findById(userId)
        return UserTermsResDto.from(user)
    }

    @Transactional
    fun changeAlarmStatus(userId: Long?): UserAlarmStatusResponse? {
        val user = userDomainService.findById(userId)
        val alarmStatus = user.alarmStatus
        user.changeAlarmStatus(!alarmStatus)
        return UserAlarmStatusResponse.from(user)
    }

    private fun loadOwnMypageActivity(user: User): UserMypageActivity {
        val questionCount = questionDomainService.countByUserIdAndQuestionStatus(user.id, QuestionStatus.ACTIVE)
        val commentCount = commentDomainService.countCommentByUserIdInActiveQuestion(user.id, CommentStatus.ACTIVE)
        val communities = (questionCount ?: throw NullPointerException()) + (commentCount ?: throw NullPointerException())
        val images = itemDomainService.getRecentTop2Item(user).asSequence().map { item -> loadMainImageUrl(item) }.toUnmodifiableList()
        val itemCount = itemDomainService.countByUserIdAndItemStatus(user.id, ItemStatus.ACTIVE)

        return UserMypageActivity(itemCount, images, communities)
    }

    private fun loadMainImageUrl(item: Item): String? {
        val image = itemImgDomainService.findMainImg(item.id)
        return image.itemImgUrl
    }

    private fun assembleMypage(viewer: User?, target: User, activity: UserMypageActivity): UserMypageResDto {
        val follows = followDomainService.getFollowStatus(viewer, target.id)
        val followerCount = followDomainService.getFollowerCount(target)
        val followingCount = followDomainService.getFollowingCount(target)
        val blocked = userBlockDomainService.getBlockStatus(viewer, target)

        return UserMypageResDto.of(
            target, follows, followerCount, followingCount, blocked,
            activity.itemCount, activity.images, activity.communityCount
        )
    }

    private fun loadUserClosets(user: User, targetId: Long?, pageable: Pageable?): Page<Closet> {
        val userId = user.id ?: throw NullPointerException()
        val isOwner = userId == targetId
        if (isOwner) return closetDomainService.getUserAllCloset(targetId, pageable)

        return closetDomainService.getUserAllPublicCloset(targetId, pageable)
    }

    private fun getHotSluverBlockedUsers(userId: Long?): List<Long> {
        if (userId == null) return mutableListOf()

        return userBlockDomainService.getAllBlockedUser(userId).asSequence()
            .map { block -> block.blockedUser.id }.toUnmodifiableList()
    }

    private fun selectHotSluvers(user: User?, celebId: Long?, isNewCeleb: Boolean?, blockedUsers: List<Long>):
        List<User> {
        if (isNewCeleb == true) return mutableListOf(user ?: throw NullPointerException())

        return userDomainService.getHotSluver(celebId, blockedUsers)
    }

    private fun toHotSluverResponse(viewer: User?, target: User): UserSearchInfoDto {
        val isMine = viewer != null && target.id == viewer.id
        val follows = followDomainService.getFollowStatus(viewer, target.id)

        return UserSearchInfoDto.of(target, follows, isMine)
    }

    companion object {
        private val log: Logger =
            LoggerFactory.getLogger(UserService::class.java)

    }
}
