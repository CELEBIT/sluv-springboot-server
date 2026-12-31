package com.sluv.api.domain.item.dto

import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.brand.dto.response.NewBrandPostResponse
import com.sluv.api.celeb.dto.response.CelebSearchResponse
import com.sluv.api.celeb.dto.response.NewCelebPostResponse
import com.sluv.api.item.dto.response.ItemCategoryDto
import com.sluv.api.item.dto.response.ItemDetailResDto
import com.sluv.domain.item.entity.Item
import com.sluv.domain.user.dto.UserInfoDto
import java.time.LocalDateTime
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock

class ItemDetailResponseFactoryTest {
    private val discovery = LocalDateTime.of(2024, 1, 2, 3, 4)
    private val celeb = mock<CelebSearchResponse>()
    private val newCeleb = mock<NewCelebPostResponse>()
    private val brand = mock<BrandSearchResponse>()
    private val newBrand = mock<NewBrandPostResponse>()
    private val category = mock<ItemCategoryDto>()
    private val writer = mock<UserInfoDto>()

    @Test
    fun mapsAllProvidedValues() {
        // given
        val item = sampleItem()

        // when
        val response = ItemDetailResDto.of(
            item, celeb, newCeleb, brand, newBrand, category,
            10, true, 20, false, 30L, writer, true, false,
            emptyList(), emptyList(), emptyList()
        )

        // then
        assertDetails(response)
        assertClassification(response)
        assertCounters(response)
        assertLists(response)
    }

    private fun sampleItem(): Item {
        return Item.builder().name("shirt").whenDiscovery(discovery)
            .whereDiscovery("stage").price(100).additionalInfo("memo")
            .infoSource("source").color("black").build()
    }

    private fun assertDetails(response: ItemDetailResDto) {
        assertEquals("shirt", response.itemName)
        assertEquals(discovery, response.whenDiscovery)
        assertEquals("stage", response.whereDiscovery)
        assertEquals(100, response.price)
        assertEquals("memo", response.additionalInfo)
        assertEquals("source", response.infoSource)
        assertEquals("black", response.color)
    }

    private fun assertClassification(response: ItemDetailResDto) {
        assertSame(celeb, response.celeb)
        assertSame(newCeleb, response.newCeleb)
        assertSame(brand, response.brand)
        assertSame(newBrand, response.newBrand)
        assertSame(category, response.category)
        assertSame(writer, response.writer)
    }

    private fun assertCounters(response: ItemDetailResDto) {
        assertEquals(10, response.likeNum)
        assertEquals(true, response.likeStatus)
        assertEquals(20, response.scrapNum)
        assertEquals(false, response.scrapStatus)
        assertEquals(30L, response.viewNum)
        assertEquals(true, response.followStatus)
        assertEquals(false, response.hasMine)
    }

    private fun assertLists(response: ItemDetailResDto) {
        assertThat(response.imgList).isEmpty()
        assertThat(response.linkList).isEmpty()
        assertThat(response.hashTagList).isEmpty()
    }
}
