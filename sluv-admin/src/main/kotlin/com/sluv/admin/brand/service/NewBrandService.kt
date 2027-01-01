package com.sluv.admin.brand.service

import com.sluv.admin.brand.dto.request.NewBrandChangeRequest
import com.sluv.admin.brand.dto.request.NewBrandRegisterRequest
import com.sluv.admin.brand.dto.response.NewBrandResponse
import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.brand.service.NewBrandDomainService
import com.sluv.domain.brand.service.RecentSelectBrandDomainService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.TempItemDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NewBrandService(
    private val newBrandDomainService: NewBrandDomainService,
    private val brandDomainService: BrandDomainService,
    private val itemDomainService: ItemDomainService,
    private val tempItemDomainService: TempItemDomainService,
    private val recentSelectBrandDomainService: RecentSelectBrandDomainService
) {
    @Transactional(readOnly = true)
    fun findAllNewBrandRegisterDto(): List<NewBrandResponse> =
        newBrandDomainService.findAll().asSequence().map { NewBrandResponse.from(it) }.toUnmodifiableList()

    @Transactional(readOnly = true)
    fun findByNewBrandId(brandId: Long?):
        NewBrandResponse = NewBrandResponse.from(newBrandDomainService.findById(brandId))

    @Transactional
    fun changeNewBrandToBrand(request: NewBrandChangeRequest) {
        val brand = brandDomainService.findById(request.brandId)
        replaceNewBrand(brand, request.newBrandId)
    }

    @Transactional
    fun registerNewBrandToBrand(request: NewBrandRegisterRequest) {
        val brand = brandDomainService.saveBrand(Brand.of(request.krName, request.enName, request.imageUrl))
        replaceNewBrand(brand, request.newBrandId)
    }

    private fun replaceNewBrand(brand: Brand, id: Long?) {
        itemDomainService.changeAllNewBrandToBrand(brand, id)
        tempItemDomainService.changeAllNewBrandToBrand(brand, id)
        recentSelectBrandDomainService.changeAllNewBrandToBrand(brand, id)
        newBrandDomainService.deleteById(id)
    }
}
