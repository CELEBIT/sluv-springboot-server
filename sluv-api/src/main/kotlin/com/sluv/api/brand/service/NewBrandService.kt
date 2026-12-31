package com.sluv.api.brand.service

import com.sluv.api.brand.dto.request.NewBrandPostRequest
import com.sluv.api.brand.dto.response.NewBrandPostResponse
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.brand.service.NewBrandDomainService
import com.sluv.infra.discord.WebHookService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NewBrandService(
    private val newBrandDomainService: NewBrandDomainService,
    private val webHookService: WebHookService,
) {
    @Transactional
    fun postNewBrand(request: NewBrandPostRequest): NewBrandPostResponse {
        val existingBrand = newBrandDomainService.findByBrandName(request.newBrandName)
        if (existingBrand != null) {
            return NewBrandPostResponse.from(existingBrand)
        }

        val newBrand = createNewBrand(request)
        return NewBrandPostResponse.from(newBrand)
    }

    private fun createNewBrand(request: NewBrandPostRequest): NewBrand {
        val brandName = request.newBrandName
        val newBrand = NewBrand.toEntity(brandName)
        val savedBrand = newBrandDomainService.saveNewBrand(newBrand)

        webHookService.sendCreateNewBrandMessage(savedBrand)
        return savedBrand
    }
}
