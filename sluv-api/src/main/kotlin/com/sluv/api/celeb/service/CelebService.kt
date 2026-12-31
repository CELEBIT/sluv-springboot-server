package com.sluv.api.celeb.service

import com.sluv.api.celeb.dto.response.CelebChipResponse
import com.sluv.api.celeb.dto.response.CelebSearchByCategoryResponse
import com.sluv.api.celeb.dto.response.CelebSearchResponse
import com.sluv.api.celeb.dto.response.RecentSelectCelebResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.CelebCategory
import com.sluv.domain.celeb.service.CelebCategoryDomainService
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.RecentSelectCelebDomainService
import com.sluv.domain.user.service.UserDomainService
import java.util.Comparator
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CelebService(
    private val userDomainService: UserDomainService,
    private val celebDomainService: CelebDomainService,
    private val celebCategoryDomainService: CelebCategoryDomainService,
    private val recentSelectCelebDomainService: RecentSelectCelebDomainService
) {

    @Transactional(readOnly = true)
    fun searchCeleb(celebName: String?, pageable: Pageable?): PaginationResponse<CelebSearchResponse?>? {
        val celebPage = celebDomainService.searchCeleb(celebName, pageable)
        val content =
            celebPage.asSequence().map({ celeb -> CelebSearchResponse.from(celeb) })
                .toUnmodifiableList()
        return PaginationResponse.of(celebPage, content)
    }

    @Transactional(readOnly = true)
    fun getUserRecentSelectCeleb(userId: Long?): List<RecentSelectCelebResponse?>? {
        val user = userDomainService.findById(userId)
        val recentSelectCelebList = recentSelectCelebDomainService.getRecentSelectCelebTop20(user)
        return recentSelectCelebList.asSequence().map({ recentSelectCeleb ->
            RecentSelectCelebResponse.from(recentSelectCeleb)
        }).toUnmodifiableList()
    }

    @Transactional(readOnly = true)
    fun getTop10Celeb(): List<CelebSearchResponse?>? {
        return celebDomainService.findTop10Celeb().asSequence()
            .map({ celeb -> CelebSearchResponse.from(celeb) }).toUnmodifiableList()
    }

    @Transactional(readOnly = true)
    fun getCelebByCategory(): List<CelebSearchByCategoryResponse?>? {
        // Parent Id가 null인 CelebCategory를 모두 조회
        val categoryList = celebCategoryDomainService.findAllByParentIdIsNull()
        changeCategoryOrder(categoryList)
        return categoryList.asSequence().map({ category ->
            CelebSearchByCategoryResponse.of(
                category,
                celebDomainService.getCelebByCategory(category).asSequence()
                    .map(CelebChipResponse::from).toUnmodifiableList()
            )
        }).toUnmodifiableList()
    }

    /**
     * 가수 -> 배우 -> 방송인 -> 스포츠인 -> 인플루언서 순서로 변
     */
    private fun changeCategoryOrder(categoryList: MutableList<CelebCategory>) {
        categoryList.sortWith(Comparator.comparing({ obj: CelebCategory -> obj.name }))
        val tempCategory = categoryList.get(1)
        categoryList.set(1, categoryList.get(2))
        categoryList.set(2, tempCategory)
    }

    @Transactional(readOnly = true)
    fun searchInterestedCelebByName(celebName: String?): List<CelebSearchByCategoryResponse?>? {
        val celebByParent = celebDomainService.searchInterestedCelebByParent(celebName)
        val celebByChild = celebDomainService.searchInterestedCelebByChild(celebName)
        val celebList = (celebByParent.asSequence() + celebByChild.asSequence()).distinct().toUnmodifiableList()
        val categories = celebCategoryDomainService.findAllByParentIdIsNull()

        return categories.asSequence().map { category -> interestedCategory(category, celebList) }.toUnmodifiableList()
    }

    private fun interestedCategory(category: CelebCategory, celebs: List<Celeb>): CelebSearchByCategoryResponse {
        val matchingCelebs = celebs.asSequence().filter { celeb -> matchesCategory(celeb, category) }
        val chips = matchingCelebs.map(CelebChipResponse::from)
            .sortedWith(compareBy { chip -> chip.celebName ?: throw NullPointerException() }).toUnmodifiableList()

        return CelebSearchByCategoryResponse.of(category, chips)
    }

    private fun matchesCategory(celeb: Celeb, category: CelebCategory): Boolean {
        val celebCategory = celeb.celebCategory
        val targetCategory = celebCategory.parent ?: celebCategory

        return targetCategory === category
    }

}
