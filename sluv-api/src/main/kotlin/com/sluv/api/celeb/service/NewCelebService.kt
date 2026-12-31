package com.sluv.api.celeb.service

import com.sluv.api.celeb.dto.request.NewCelebPostRequest
import com.sluv.api.celeb.dto.response.NewCelebPostResponse
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.infra.discord.WebHookService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NewCelebService(
    private val newCelebDomainService: NewCelebDomainService,
    private val webHookService: WebHookService
) {

    @Transactional
    fun postNewCeleb(dto: NewCelebPostRequest): NewCelebPostResponse {
        var newCeleb = newCelebDomainService.findByCelebNameOrNull(dto.newCelebName)
        if (newCeleb == null) {
            newCeleb = newCelebDomainService.saveNewCelebByName(NewCeleb.toEntity(dto.newCelebName))
            webHookService.sendCreateNewCelebMessage(newCeleb)
        }
        return NewCelebPostResponse.from(newCeleb)
    }

    @Transactional
    fun postNewCelebByName(newCelebName: String?): NewCeleb? {
        var newCeleb = newCelebDomainService.findByCelebNameOrNull(newCelebName)
        if (newCeleb == null) {
            newCeleb = newCelebDomainService.saveNewCelebByName(NewCeleb.toEntity(newCelebName))
            webHookService.sendCreateNewCelebMessage(newCeleb)
        }
        return newCeleb
    }

}
