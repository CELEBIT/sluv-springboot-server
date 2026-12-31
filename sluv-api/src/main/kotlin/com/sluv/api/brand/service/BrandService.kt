package com.sluv.api.brand.service

import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.brand.service.RecentSelectBrandDomainService
import com.sluv.domain.user.service.UserDomainService
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BrandService(
    private val userDomainService: UserDomainService,
    private val brandDomainService: BrandDomainService,
    private val recentSelectBrandDomainService: RecentSelectBrandDomainService,
) {
    @Transactional(readOnly = true)
    fun findAllBrand(brandName: String?, pageable: Pageable?): PaginationResponse<BrandSearchResponse> {
        val brandPage = brandDomainService.findByAllBrandKrOrBrandEnStartingWith(brandName, pageable)

        val content = brandPage.asSequence()
            .map(BrandSearchResponse::from)
            .toUnmodifiableList()

        return PaginationResponse.of(brandPage, content)
    }

    @Transactional(readOnly = true)
    fun findTopBrand(): List<BrandSearchResponse> {
        val brands = brandDomainService.findTopBrand()

        return brands.asSequence()
            .map(BrandSearchResponse::from)
            .toUnmodifiableList()
    }
}
