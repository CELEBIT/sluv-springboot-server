package com.sluv.api.domain.brand.service

import org.mockito.Mockito.`when`

import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.brand.service.BrandService
import com.sluv.api.common.response.PaginationResponse
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.brand.service.RecentSelectBrandDomainService
import com.sluv.domain.user.service.UserDomainService
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.tuple
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.ActiveProfiles

@ExtendWith(MockitoExtension::class)
@ActiveProfiles("test")
class BrandServiceTest {
    @field:InjectMocks
    private lateinit var brandService: BrandService

    @field:Mock
    private lateinit var brandDomainService: BrandDomainService

    @field:Mock
    private lateinit var userDomainService: UserDomainService

    @field:Mock
    private lateinit var recentSelectBrandDomainService: RecentSelectBrandDomainService

    @Test
    @DisplayName("한글 이름으로 브랜드 검색")
    fun findAllBrandWithKrNameTest() {
        // given
        val keyword = "나"
        val pageable = PageRequest.of(1, 2)
        val nike = createBrand(2L, "나이키", "NIKE")
        val nikeSports = createBrand(1L, "나이키 스포츠", "NIKE SPORTS")
        val content = listOf(nike, nikeSports)
        stubBrandSearch(keyword, pageable, content, 6L)

        // when
        val response = brandService.findAllBrand(keyword, pageable)

        // then
        assertPageInfo(response, expectedPage = 1, expectedHasNext = true)
        assertThat(response.content).extracting("id", "brandKr", "brandEn", "brandImgUrl")
            .containsExactly(
                tuple(2L, "나이키", "NIKE", "http://image.url/2"),
                tuple(1L, "나이키 스포츠", "NIKE SPORTS", "http://image.url/1"),
            )
        verify(brandDomainService).findByAllBrandKrOrBrandEnStartingWith(keyword, pageable)
    }

    @Test
    @DisplayName("영어 이름으로 브랜드 검색")
    fun findAllBrandWithEnNameTest() {
        // given
        val keyword = "N"
        val pageable = PageRequest.of(0, 1)
        val brand = createBrand(7L, "나이키", "NIKE")
        val content = listOf(brand)
        stubBrandSearch(keyword, pageable, content, content.size.toLong())

        // when
        val response = brandService.findAllBrand(keyword, pageable)

        // then
        assertPageInfo(response, expectedPage = 0, expectedHasNext = false)
        assertThat(response.content).extracting("id", "brandKr", "brandEn", "brandImgUrl")
            .containsExactly(tuple(7L, "나이키", "NIKE", "http://image.url/7"))
        verify(brandDomainService).findByAllBrandKrOrBrandEnStartingWith(keyword, pageable)
    }

    @Test
    @DisplayName("Top 10 브랜드 검색")
    fun findTopBrandTest() {
        // given
        val content = createTopBrands()
        `when`(brandDomainService.findTopBrand()).thenReturn(content)

        // when
        val topBrands = brandService.findTopBrand()

        // then
        assertThat(topBrands).hasSize(10)
        assertThat(topBrands).extracting("id").containsExactly(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L)
        assertThat(topBrands[0]).extracting("brandKr", "brandEn", "brandImgUrl")
            .containsExactly("나이키1", "NIKE1", "http://image.url/1")
        assertThat(topBrands[9]).extracting("brandKr", "brandEn", "brandImgUrl")
            .containsExactly("나이키10", "NIKE10", "http://image.url/10")
        verify(brandDomainService).findTopBrand()
    }

    @Test
    @DisplayName("검색 결과가 없으면 빈 목록과 페이징을 유지한다")
    fun findAllBrandWithEmptyResultTest() {
        // given
        val keyword = "없는브랜드"
        val pageable = PageRequest.of(0, 2)
        `when`(brandDomainService.findByAllBrandKrOrBrandEnStartingWith(keyword, pageable))
            .thenReturn(Page.empty(pageable))

        // when
        val response = brandService.findAllBrand(keyword, pageable)

        // then
        assertThat(response.content).isEmpty()
        assertPageInfo(response, expectedPage = 0, expectedHasNext = false)
        verify(brandDomainService).findByAllBrandKrOrBrandEnStartingWith(keyword, pageable)
    }

    @Test
    @DisplayName("브랜드 검색 마지막 페이지는 다음 페이지 없음으로 반환한다")
    fun findAllBrandWithLastPageTest() {
        // given
        val keyword = "나"
        val pageable = PageRequest.of(2, 2)
        val brand = createBrand(5L, "나이키", "NIKE")
        stubBrandSearch(keyword, pageable, listOf(brand), 5L)

        // when
        val response = brandService.findAllBrand(keyword, pageable)

        // then
        assertPageInfo(response, expectedPage = 2, expectedHasNext = false)
        assertThat(response.content).extracting("id", "brandKr", "brandEn", "brandImgUrl")
            .containsExactly(tuple(5L, "나이키", "NIKE", "http://image.url/5"))
        verify(brandDomainService).findByAllBrandKrOrBrandEnStartingWith(keyword, pageable)
    }

    @Test
    @DisplayName("인기 브랜드가 없으면 빈 목록을 반환한다")
    fun findTopBrandWithEmptyResultTest() {
        // given
        `when`(brandDomainService.findTopBrand()).thenReturn(emptyList())

        // when
        val topBrands = brandService.findTopBrand()

        // then
        assertThat(topBrands).isEmpty()
        verify(brandDomainService).findTopBrand()
    }

    private fun createBrand(id: Long, brandKr: String, brandEn: String): Brand {
        return Brand(id, brandKr, brandEn, "http://image.url/$id")
    }

    private fun createTopBrands(): List<Brand> {
        val brands = ArrayList<Brand>()
        for (index in 1..10) {
            brands.add(createBrand(index.toLong(), "나이키$index", "NIKE$index"))
        }

        return brands
    }

    private fun stubBrandSearch(keyword: String, pageable: PageRequest, content: List<Brand>, total: Long) {
        val brandPage = PageImpl(content, pageable, total)
        `when`(brandDomainService.findByAllBrandKrOrBrandEnStartingWith(keyword, pageable)).thenReturn(brandPage)
    }

    private fun assertPageInfo(response: PaginationResponse<BrandSearchResponse>, expectedPage: Int, expectedHasNext: Boolean) {
        assertThat(response.page).isEqualTo(expectedPage)
        assertThat(response.hasNext).isEqualTo(expectedHasNext)
    }
}
