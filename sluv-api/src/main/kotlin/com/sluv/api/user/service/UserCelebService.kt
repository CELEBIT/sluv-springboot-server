package com.sluv.api.user.service

import com.sluv.api.celeb.dto.request.InterestedCelebPostRequest
import com.sluv.api.celeb.dto.response.InterestedCelebCategoryResponse
import com.sluv.api.celeb.dto.response.InterestedCelebParentResponse
import com.sluv.api.celeb.service.NewCelebService
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.user.dto.internal.InterestedCelebSelection
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.CelebCategory
import com.sluv.domain.celeb.entity.InterestedCeleb
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.celeb.service.CelebCategoryDomainService
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.InterestedCelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserStatus
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.discord.WebHookService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserCelebService(
    private val userDomainService: UserDomainService,
    private val celebDomainService: CelebDomainService,
    private val newCelebDomainService: NewCelebDomainService,
    private val celebCategoryDomainService: CelebCategoryDomainService,
    private val interestedCelebDomainService: InterestedCelebDomainService,
    private val newCelebService: NewCelebService,
    private val webHookService: WebHookService
) {

    /**
     * User가 선택한 관심 셀럽을 검색 관심 샐럼의 상위 카테고리를 기준으로 묶어서 Response
     */
    @Transactional(readOnly = true)
    fun getInterestedCelebByCategory(userId: Long?): List<InterestedCelebCategoryResponse> {
        val user = userDomainService.findByIdOrNull(userId)
        val selected = loadInterestedCelebs(user)
        val categories = celebCategoryDomainService.findAllByParentIdIsNull()
        changeCategoryOrder(categories)

        val responses = categories.asSequence().map { category ->
            val celebs = getCategoryFilterCeleb(selected.celebs, category)
            InterestedCelebCategoryResponse.of(category, convertInterestedCelebParentResDto(celebs))
        }.toMutableList()
        val newCelebs = convertInterestedNewCelebParentResDto(selected.newCelebs)
        responses.add(InterestedCelebCategoryResponse.of("추가된 셀럽", newCelebs))

        return responses
    }

    /**
     * User가 선택한 관심 셀럽을 검색 관심 셀럽 선택순서를 기준으로 조회
     */
    @Transactional(readOnly = true)
    fun getInterestedCelebByPostTime(userId: Long?): List<InterestedCelebParentResponse> {
        val user = userDomainService.findByIdOrNull(userId)
        if (user != null) {
            return interestedCelebDomainService.findInterestedCelebByUser(user).asSequence()
                .map { interest -> toInterestedCelebResponse(interest) }.toUnmodifiableList()
        }

        return celebDomainService.findTop10Celeb().asSequence()
            .map { celeb -> InterestedCelebParentResponse.from(celeb.parent ?: celeb) }
            .distinct().toUnmodifiableList()
    }

    @Transactional
    fun postInterestedCeleb(userId: Long?, dto: InterestedCelebPostRequest) {
        val user = userDomainService.findById(userId)
        val status = user.userStatus ?: throw NullPointerException()
        if (status == UserStatus.ACTIVE) interestedCelebDomainService.deleteAllByUserId(user.id)

        val selected = selectInterestedCelebs(user, dto)
        interestedCelebDomainService.saveAll(selected)
        completeCelebSelection(user)
    }

    private fun loadInterestedCelebs(user: User?): InterestedCelebSelection {
        if (user == null) return InterestedCelebSelection(celebDomainService.findTop10Celeb(), mutableListOf())

        val interests = interestedCelebDomainService.findInterestedCelebByUser(user)
        val celebs = interests.asSequence().filter { interest -> interest.celeb != null }
            .map { interest -> interest.celeb ?: throw NullPointerException() }.toUnmodifiableList()
        val newCelebs = interests.asSequence().filter { interest -> interest.newCeleb != null }
            .map { interest -> interest.newCeleb ?: throw NullPointerException() }.toUnmodifiableList()

        return InterestedCelebSelection(celebs, newCelebs)
    }

    private fun toInterestedCelebResponse(interest: InterestedCeleb): InterestedCelebParentResponse {
        val celeb = interest.celeb
        if (celeb != null) return InterestedCelebParentResponse.from(celeb)

        return InterestedCelebParentResponse.from(interest.newCeleb ?: throw NullPointerException())
    }

    private fun selectInterestedCelebs(user: User, dto: InterestedCelebPostRequest): List<InterestedCeleb> {
        val selected = mutableListOf<InterestedCeleb>()
        val ids = dto.celebIdList ?: return selected
        val celebs = ids.asSequence().map { id ->
            val celeb = celebDomainService.findById(id)
            InterestedCeleb.toEntity(user, celeb, null)
        }.toUnmodifiableList()
        selected.addAll(celebs)

        // Existing Java guards both lists with celebIdList; preserve that contract during migration.
        val names = dto.celebNameList ?: throw NullPointerException()
        val newCelebs = names.asSequence().map { name ->
            val celeb = newCelebService.postNewCelebByName(name)
            InterestedCeleb.toEntity(user, null, celeb)
        }.toUnmodifiableList()
        selected.addAll(newCelebs)
        return selected
    }

    private fun completeCelebSelection(user: User) {
        val status = user.userStatus ?: throw NullPointerException()
        if (status != UserStatus.PENDING_CELEB) return

        user.changeUserStatus(UserStatus.ACTIVE)
        userDomainService.saveUser(user)
        webHookService.sendSingupMessage(user)
    }

    /**
     * 가수 -> 배우 -> 방송인 -> 스포츠인 -> 인플루언서 순서로 변
     */
    private fun changeCategoryOrder(categoryList: MutableList<CelebCategory>) {
        categoryList.sortWith(compareBy<CelebCategory> { category -> category.name ?: throw NullPointerException() })

        val tempCategory = categoryList.get(1)
        categoryList.set(1, categoryList.get(2))
        categoryList.set(2, tempCategory)
    }

    /**
     * 관심셀럽 목록에서 category와 일치하는 Celeb을 분류
     */
    private fun getCategoryFilterCeleb(celebList: List<Celeb>, category: CelebCategory): List<Celeb> {
        return celebList.asSequence()
            .filter { celeb: Celeb ->  // interestedCeleb의 상위 카테고리 id와 카테고리별 묶을 카테고리의 아이디가 일치하는 것만 filtering
                when {
                    celeb.celebCategory.parent != null -> celeb.celebCategory.parent.id == category.id
                    else -> celeb.celebCategory.id == category.id
                }
            }.toUnmodifiableList()
    }

    /**
     * 관심셀럽 목록에서 category와 일치하는 Celeb을 분류
     */
    private fun convertInterestedCelebParentResDto(celebList: List<Celeb>): List<InterestedCelebParentResponse> {
        return celebList.asSequence()
            .map { celeb: Celeb -> InterestedCelebParentResponse.from(celeb) }.toUnmodifiableList()
    }

    /**
     * 관심셀럽 목록에서 category와 일치하는 NewCeleb을 분류
     */
    private fun convertInterestedNewCelebParentResDto(newCelebs: List<NewCeleb>): List<InterestedCelebParentResponse> {
        return newCelebs.asSequence()
            .map { newCeleb: NewCeleb -> InterestedCelebParentResponse.from(newCeleb) }
            .toUnmodifiableList()
    }
}
