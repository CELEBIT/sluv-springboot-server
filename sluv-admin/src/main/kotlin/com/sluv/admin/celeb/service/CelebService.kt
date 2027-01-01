package com.sluv.admin.celeb.service

import com.sluv.admin.celeb.dto.request.CelebSelfPostRequest
import com.sluv.admin.celeb.dto.response.CelebPageResponse
import com.sluv.admin.celeb.dto.response.CelebResponse
import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.service.CelebCategoryDomainService
import com.sluv.domain.celeb.service.CelebDomainService
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CelebService(
    private val celebDomainService: CelebDomainService,
    private val celebCategoryDomainService: CelebCategoryDomainService
) {
    @Transactional(readOnly = true)
    fun findAllCelebResponsePage(keyword: String?, page: Int?): CelebPageResponse {
        val pageable = PageRequest.of((page ?: 1) - 1, 20)
        val result = findPage(keyword, pageable)
        val content = result.asSequence().map { CelebResponse.from(it) }.toUnmodifiableList()
        return CelebPageResponse.of(result.number, result.totalPages, content)
    }

    private fun findPage(keyword: String?, pageable: Pageable): Page<Celeb> {
        if (keyword != null) return celebDomainService.getCelebByContainKeyword(keyword, pageable)
        return celebDomainService.findAllWithPageable(pageable)
    }

    @Transactional
    fun saveCeleb(request: CelebSelfPostRequest) {
        val parent = request.parentId?.let { celebDomainService.findById(it) }
        val category = celebCategoryDomainService.findById(request.categoryId)
        val celeb = Celeb.of(request.krName, request.enName, category, parent)
        celebDomainService.saveCeleb(celeb)
    }
}
