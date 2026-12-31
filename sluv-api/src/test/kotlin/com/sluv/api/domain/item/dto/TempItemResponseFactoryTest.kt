package com.sluv.api.domain.item.dto

import com.sluv.api.item.dto.response.TempItemResDto
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.item.entity.TempItem
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class TempItemResponseFactoryTest {
    @Test
    fun preservesPartialDraftAndAbsentAssociations() {
        // given
        val item = TempItem.builder().id(5L).name("draft").build()

        // when
        val response = TempItemResDto.of(item, emptyList(), emptyList(), emptyList())

        // then
        assertThat(response.id).isEqualTo(5L)
        assertThat(response.itemName).isEqualTo("draft")
        assertThat(response.price).isNull()
        assertAbsentAssociations(response)
        assertEmptyAssets(response)
    }

    @Test
    fun mapsNewEntriesAndKeepsBrandReference() {
        // given
        val brand = Brand.builder().id(7L).build()
        val newCeleb = NewCeleb.builder().id(8L).build()
        val newBrand = NewBrand.builder().id(9L).build()
        val item = TempItem.builder().brand(brand).newCeleb(newCeleb).newBrand(newBrand).build()

        // when
        val response = TempItemResDto.of(item, emptyList(), emptyList(), emptyList())

        // then
        assertThat(response.brand).isSameAs(brand)
        val createdCeleb = response.newCeleb
        val createdBrand = response.newBrand
        assertThat(createdCeleb?.newCelebId).isEqualTo(8L)
        assertThat(createdBrand?.newBrandId).isEqualTo(9L)
    }

    private fun assertAbsentAssociations(response: TempItemResDto) {
        assertThat(response.celeb).isNull()
        assertThat(response.category).isNull()
        assertThat(response.brand).isNull()
        assertThat(response.newCeleb).isNull()
        assertThat(response.newBrand).isNull()
    }

    private fun assertEmptyAssets(response: TempItemResDto) {
        assertThat(response.imgList).isEmpty()
        assertThat(response.linkList).isEmpty()
        assertThat(response.hashTagList).isEmpty()
    }
}
