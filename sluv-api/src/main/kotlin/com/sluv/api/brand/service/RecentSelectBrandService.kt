package com.sluv.api.brand.service

import com.sluv.api.brand.dto.request.RecentSelectBrandRequest
import com.sluv.api.brand.dto.response.RecentSelectBrandResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.domain.brand.entity.RecentSelectBrand
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.brand.service.NewBrandDomainService
import com.sluv.domain.brand.service.RecentSelectBrandDomainService
import com.sluv.domain.user.service.UserDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class RecentSelectBrandService(
    private val userDomainService: UserDomainService,
    private val brandDomainService: BrandDomainService,
    private val newBrandDomainService: NewBrandDomainService,
    private val recentSelectBrandDomainService: RecentSelectBrandDomainService,
) {
    @Transactional
    fun postRecentSelectBrand(userId: Long?, request: RecentSelectBrandRequest) {
        val user = userDomainService.findById(userId)
        val brand = brandDomainService.findByIdOrNull(request.brandId)
        val newBrand = newBrandDomainService.findByIdOrNull(request.newBrandId)

        val recentBrand = RecentSelectBrand.toEntity(brand, newBrand, user)
        recentSelectBrandDomainService.saveRecentSelectBrand(recentBrand)
    }

    @Transactional(readOnly = true)
    fun deleteAllRecentSelectBrand(userId: Long?) {
        recentSelectBrandDomainService.deleteAllByUserId(userId)
    }

    @Transactional
    fun deleteRecentSelectBrand(userId: Long?, brandId: Long?, flag: String) {
        when (flag) {
            "Y" -> recentSelectBrandDomainService.deleteByUserIdAndBrandId(userId, brandId)
            else -> recentSelectBrandDomainService.deleteByUserIdAndNewBrandId(userId, brandId)
        }
    }

    @Transactional(readOnly = true)
    fun findRecentSelectBrand(userId: Long?): List<RecentSelectBrandResponse> {
        val user = userDomainService.findById(userId)
        val recentBrands = recentSelectBrandDomainService.getRecentSelectBrandTop20(user)

        return recentBrands.asSequence()
            .map(RecentSelectBrandResponse::from)
            .toUnmodifiableList()
    }
}
