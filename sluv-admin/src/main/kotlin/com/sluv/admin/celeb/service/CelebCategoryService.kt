package com.sluv.admin.celeb.service

import com.sluv.admin.celeb.dto.response.CelebCategoryResponse
import com.sluv.domain.celeb.service.CelebCategoryDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CelebCategoryService(
    private val celebCategoryDomainService: CelebCategoryDomainService
) {
    @Transactional(readOnly = true)
    fun findAllAvailableCategory(): MutableList<CelebCategoryResponse> =
        celebCategoryDomainService.findAllAvailableCategory().mapTo(mutableListOf()) { CelebCategoryResponse.from(it) }
}
