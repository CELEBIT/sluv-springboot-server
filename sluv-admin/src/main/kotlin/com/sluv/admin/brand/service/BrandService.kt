package com.sluv.admin.brand.service

import com.sluv.admin.brand.dto.request.BrandRegisterRequest
import com.sluv.admin.brand.dto.response.BrandPageResponse
import com.sluv.admin.brand.dto.response.BrandResponse
import com.sluv.admin.brand.dto.response.HotBrandResDto
import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.service.BrandDomainService
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BrandService(
    private val brandDomainService: BrandDomainService
) {
    @Transactional(readOnly = true)
    fun findAllBrandResponsePage(keyword: String?, page: Int?): BrandPageResponse {
        val pageable = PageRequest.of((page ?: 1) - 1, 20)
        val result = findPage(keyword, pageable)
        val content = result.asSequence().map { BrandResponse.from(it) }.toUnmodifiableList()
        return BrandPageResponse.of(result.number, result.totalPages, content)
    }

    private fun findPage(keyword: String?, pageable: Pageable): Page<Brand> {
        if (keyword != null) return brandDomainService.findByAllBrandKrOrBrandEnStartingWith(keyword, pageable)
        return brandDomainService.findAllWithPageable(pageable)
    }

    @Transactional(readOnly = true)
    fun getTop3HotBrand(): List<HotBrandResDto> =
        brandDomainService.getTopHotBrandWithLimit(3).asSequence()
            .map { count -> HotBrandResDto.of(count.brand, count.useCount) }.toUnmodifiableList()

    @Transactional
    fun saveBrand(request: BrandRegisterRequest) {
        val brand = Brand.of(request.krName, request.enName, request.imageUrl)
        brandDomainService.saveBrand(brand)
    }
}
