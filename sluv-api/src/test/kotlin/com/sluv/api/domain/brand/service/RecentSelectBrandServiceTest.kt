package com.sluv.api.domain.brand.service

import org.mockito.Mockito.`when`

import com.sluv.api.brand.dto.request.RecentSelectBrandRequest
import com.sluv.api.brand.service.RecentSelectBrandService
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.entity.RecentSelectBrand
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.brand.service.NewBrandDomainService
import com.sluv.domain.brand.service.RecentSelectBrandDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.UserDomainService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.eq
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.doNothing
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.test.context.ActiveProfiles

@ExtendWith(MockitoExtension::class)
@ActiveProfiles("test")
class RecentSelectBrandServiceTest {
    @field:InjectMocks
    private lateinit var recentSelectBrandService: RecentSelectBrandService

    @field:Mock
    private lateinit var recentSelectBrandDomainService: RecentSelectBrandDomainService

    @field:Mock
    private lateinit var userDomainService: UserDomainService

    @field:Mock
    private lateinit var brandDomainService: BrandDomainService

    @field:Mock
    private lateinit var newBrandDomainService: NewBrandDomainService

    @Test
    @DisplayName("최근 검색한 브랜드를 조회")
    fun findRecentSelectBrandTest() {
        // given
        val user = createUser()
        val brand = Brand.of("나이키", "NIKE", "http://image.url")
        val recentBrand = createRecentBrand(brand, user)
        val recentBrands = listOf(recentBrand)
        `when`(userDomainService.findById(1L)).thenReturn(user)
        `when`(recentSelectBrandDomainService.getRecentSelectBrandTop20(user)).thenReturn(recentBrands)

        // when
        val response = recentSelectBrandService.findRecentSelectBrand(1L)

        // then
        assertThat(response.size).isEqualTo(1)
        assertThat(response[0].brandName).isEqualTo("나이키")
        assertThat(response[0].brandImgUrl).isEqualTo("http://image.url")
    }

    @Test
    @DisplayName("최근 검색한 브랜드 등록")
    fun postRecentSelectBrandTest() {
        // given
        val user = createUser()
        val brand = Brand.of("나이키", "NIKE", "http://image.url")
        val recentBrand = createRecentBrand(brand, user, id = 1L)
        val request = RecentSelectBrandRequest(1L, null)
        `when`(userDomainService.findById(1L)).thenReturn(user)
        `when`(brandDomainService.findByIdOrNull(1L)).thenReturn(brand)
        `when`(newBrandDomainService.findByIdOrNull(null)).thenReturn(null)
        `when`(recentSelectBrandDomainService.saveRecentSelectBrand(any(RecentSelectBrand::class.java)))
            .thenReturn(recentBrand)

        // when
        recentSelectBrandService.postRecentSelectBrand(1L, request)

        // then
        verify(recentSelectBrandDomainService).saveRecentSelectBrand(any(RecentSelectBrand::class.java))
    }

    @Test
    @DisplayName("최근 선택한 브랜드 모두 삭제")
    fun deleteAllRecentSelectBrandTest() {
        // given
        doNothing().`when`(recentSelectBrandDomainService).deleteAllByUserId(1L)

        // when
        recentSelectBrandService.deleteAllRecentSelectBrand(1L)

        // then
        verify(recentSelectBrandDomainService).deleteAllByUserId(eq(1L))
    }

    @Test
    @DisplayName("최근 선택한 브랜드 삭제")
    fun deleteRecentSelectBrandTest() {
        // given
        doNothing().`when`(recentSelectBrandDomainService).deleteByUserIdAndBrandId(1L, 1L)

        // when
        recentSelectBrandService.deleteRecentSelectBrand(1L, 1L, "Y")

        // then
        verify(recentSelectBrandDomainService).deleteByUserIdAndBrandId(1L, 1L)
    }

    @Test
    @DisplayName("최근 선택한 브랜드 중 뉴브랜드 삭제")
    fun deleteRecentSelectBrandWithNewBrandTest() {
        // given
        doNothing().`when`(recentSelectBrandDomainService).deleteByUserIdAndNewBrandId(1L, 1L)

        // when
        recentSelectBrandService.deleteRecentSelectBrand(1L, 1L, "N")

        // then
        verify(recentSelectBrandDomainService).deleteByUserIdAndNewBrandId(1L, 1L)
    }

    private fun createUser(): User {
        return User.builder().id(1L).build()
    }

    private fun createRecentBrand(brand: Brand, user: User, id: Long? = null): RecentSelectBrand {
        return RecentSelectBrand.builder()
            .id(id)
            .brand(brand)
            .user(user)
            .build()
    }
}
