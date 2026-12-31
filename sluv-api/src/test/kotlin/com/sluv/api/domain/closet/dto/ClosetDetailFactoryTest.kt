package com.sluv.api.domain.closet.dto

import com.sluv.api.closet.dto.response.ClosetDetailResponse
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.enums.ClosetColor
import com.sluv.domain.closet.enums.ClosetStatus
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

class ClosetDetailFactoryTest {
    @Test
    fun mapsClosetAndPageIncludingTotalCount() {
        // given
        val page = PageImpl(listOf("a", "b"), PageRequest.of(0, 2), 3L)
        val closet = sampleCloset(null)

        // when
        val response = ClosetDetailResponse.of(page, closet)

        // then
        assertClosetFields(response)
        assertThat(response.coverImgUrl).isNull()
        assertThat(response.content).containsExactly("a", "b")
        assertThat(response.hasNext).isTrue()
        assertThat(response.page).isZero()
        assertThat(response.itemNum).isEqualTo(3L)
    }

    @Test
    fun mapsEmptyPageAndCover() {
        // given
        val page = Page.empty<String>(PageRequest.of(1, 2))
        val closet = sampleCloset("cover")

        // when
        val response = ClosetDetailResponse.of(page, closet)

        // then
        assertClosetFields(response)
        assertThat(response.coverImgUrl).isEqualTo("cover")
        assertThat(response.content).isEmpty()
        assertThat(response.hasNext).isFalse()
        assertThat(response.page).isEqualTo(1)
        assertThat(response.itemNum).isZero()
    }

    private fun sampleCloset(cover: String?): Closet {
        return Closet.builder().id(7L).name("wardrobe").coverImgUrl(cover)
            .closetStatus(ClosetStatus.PUBLIC).color(ClosetColor.PURPLE).build()
    }

    private fun assertClosetFields(response: ClosetDetailResponse<String>) {
        assertThat(response.id).isEqualTo(7L)
        assertThat(response.name).isEqualTo("wardrobe")
        assertThat(response.closetStatus).isEqualTo(ClosetStatus.PUBLIC)
        assertThat(response.colorScheme).isEqualTo(ClosetColor.PURPLE)
    }
}
