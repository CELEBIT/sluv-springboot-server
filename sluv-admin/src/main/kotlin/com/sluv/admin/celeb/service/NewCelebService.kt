package com.sluv.admin.celeb.service

import com.sluv.admin.celeb.dto.request.NewCelebChangeRequest
import com.sluv.admin.celeb.dto.request.NewCelebSelfPostRequest
import com.sluv.admin.celeb.dto.response.NewCelebPostDto
import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.service.CelebCategoryDomainService
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.InterestedCelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.celeb.service.RecentSelectCelebDomainService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.TempItemDomainService
import com.sluv.domain.question.service.QuestionDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NewCelebService(
    private val newCelebDomainService: NewCelebDomainService,
    private val celebDomainService: CelebDomainService,
    private val itemDomainService: ItemDomainService,
    private val tempItemDomainService: TempItemDomainService,
    private val recentSelectCelebDomainService: RecentSelectCelebDomainService,
    private val questionDomainService: QuestionDomainService,
    private val celebCategoryDomainService: CelebCategoryDomainService,
    private val interestedCelebDomainService: InterestedCelebDomainService
) {
    @Transactional(readOnly = true)
    fun findAllNewCelebPostDto(): List<NewCelebPostDto> =
        newCelebDomainService.findAll().asSequence().map { NewCelebPostDto.from(it) }.toUnmodifiableList()

    @Transactional(readOnly = true)
    fun findByNewCelebId(id: Long?): NewCelebPostDto = NewCelebPostDto.from(newCelebDomainService.findById(id))

    @Transactional
    fun changeNewCelebToCeleb(request: NewCelebChangeRequest) {
        val celeb = celebDomainService.findById(request.celebId)
        replaceNewCeleb(celeb, request.newCelebId)
    }

    @Transactional
    fun registerNewCelebToCeleb(request: NewCelebSelfPostRequest) {
        val parent = request.parentId?.let { celebDomainService.findById(it) }
        val category = celebCategoryDomainService.findById(request.categoryId)
        val celeb = celebDomainService.saveCeleb(Celeb.of(request.krName, request.enName, category, parent))
        replaceNewCeleb(celeb, request.newCelebId)
    }

    private fun replaceNewCeleb(celeb: Celeb, id: Long?) {
        itemDomainService.changeAllNewCelebToCeleb(celeb, id)
        tempItemDomainService.changeAllNewCelebToCeleb(celeb, id)
        recentSelectCelebDomainService.changeAllNewCelebToCeleb(celeb, id)
        questionDomainService.changeAllNewCelebToCeleb(celeb, id)
        interestedCelebDomainService.changeAllNewCelebToCeleb(celeb, id)
        newCelebDomainService.deleteById(id)
    }
}
