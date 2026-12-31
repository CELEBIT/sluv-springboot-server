package com.sluv.api.domain.brand.service

import org.mockito.Mockito.`when`

import com.sluv.api.brand.dto.request.NewBrandPostRequest
import com.sluv.api.brand.service.NewBrandService
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.brand.service.NewBrandDomainService
import com.sluv.infra.discord.WebHookService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.doNothing
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class NewBrandServiceTest {
    @field:InjectMocks
    private lateinit var newBrandService: NewBrandService

    @field:Mock
    private lateinit var newBrandDomainService: NewBrandDomainService

    @field:Mock
    private lateinit var webHookService: WebHookService

    @Test
    @DisplayName("뉴브랜드 등록 - 신규 등록")
    fun postNewBrandTest() {
        // given
        val request = NewBrandPostRequest("뉴브랜드")
        val newBrand = createNewBrand()
        `when`(newBrandDomainService.findByBrandName("뉴브랜드")).thenReturn(null)
        `when`(newBrandDomainService.saveNewBrand(any(NewBrand::class.java))).thenReturn(newBrand)
        doNothing().`when`(webHookService).sendCreateNewBrandMessage(any(NewBrand::class.java))

        // when
        val response = newBrandService.postNewBrand(request)

        // then
        assertThat(response.newBrandId).isEqualTo(1L)
        assertThat(response.newBrandName).isEqualTo("뉴브랜드")
        verify(webHookService).sendCreateNewBrandMessage(any(NewBrand::class.java))
    }

    @Test
    @DisplayName("뉴브랜드 등록 - 이미 등록된 뉴브랜드")
    fun postNewBrandTest_Duplicate() {
        // given
        val request = NewBrandPostRequest("뉴브랜드")
        val newBrand = createNewBrand()
        `when`(newBrandDomainService.findByBrandName("뉴브랜드")).thenReturn(newBrand)

        // when
        val response = newBrandService.postNewBrand(request)

        // then
        assertThat(response.newBrandId).isEqualTo(1L)
        assertThat(response.newBrandName).isEqualTo("뉴브랜드")
        verify(newBrandDomainService, never()).saveNewBrand(any(NewBrand::class.java))
        verify(webHookService, never()).sendCreateNewBrandMessage(any(NewBrand::class.java))
    }

    private fun createNewBrand(): NewBrand {
        return NewBrand.builder()
            .id(1L)
            .brandName("뉴브랜드")
            .build()
    }
}
