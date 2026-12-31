package com.sluv.api.domain.item.service

import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.celeb.dto.response.CelebSearchResponse
import com.sluv.api.item.dto.response.ItemCategoryDto
import com.sluv.api.item.dto.response.ItemDetailFixData
import com.sluv.api.item.helper.ItemHelper
import com.sluv.api.item.service.ItemService
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.brand.service.NewBrandDomainService
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.CelebCategory
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.InterestedCelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.item.dto.ItemCountDto
import com.sluv.domain.item.dto.ItemStatusDto
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.ItemCategory
import com.sluv.domain.item.enums.ItemStatus
import com.sluv.domain.item.exception.ItemNotActiveException
import com.sluv.domain.item.service.ItemCategoryDomainService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemHashtagDomainService
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.item.service.ItemLikeDomainService
import com.sluv.domain.item.service.ItemLinkDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
import com.sluv.domain.item.service.RecentItemDomainService
import com.sluv.domain.item.service.hashtag.HashtagDomainService
import com.sluv.domain.user.dto.UserInfoDto
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.FollowDomainService
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.ai.AiModelService
import com.sluv.infra.alarm.service.ItemAlarmService
import com.sluv.infra.cache.CacheService
import com.sluv.infra.counter.view.ViewCounter
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.catchThrowable
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import org.springframework.test.context.ActiveProfiles

@ExtendWith(MockitoExtension::class)
@ActiveProfiles("test")
class ItemServiceTest {
    @org.mockito.Mock
    private lateinit var hashtagDomainService: HashtagDomainService

    @org.mockito.Mock
    private lateinit var celebDomainService: CelebDomainService

    @org.mockito.Mock
    private lateinit var interestedCelebDomainService: InterestedCelebDomainService

    @org.mockito.Mock
    private lateinit var itemCategoryDomainService: ItemCategoryDomainService

    @org.mockito.Mock
    private lateinit var brandDomainService: BrandDomainService

    @org.mockito.Mock
    private lateinit var userBlockDomainService: UserBlockDomainService

    @org.mockito.Mock
    private lateinit var newBrandDomainService: NewBrandDomainService

    @org.mockito.Mock
    private lateinit var newCelebDomainService: NewCelebDomainService

    @org.mockito.Mock
    private lateinit var itemLikeDomainService: ItemLikeDomainService

    @org.mockito.Mock
    private lateinit var followDomainService: FollowDomainService

    @org.mockito.Mock
    private lateinit var itemScrapDomainService: ItemScrapDomainService

    @org.mockito.Mock
    private lateinit var aiModelService: AiModelService

    @org.mockito.Mock
    private lateinit var viewCounter: ViewCounter

    @org.mockito.Mock
    private lateinit var itemAlarmService: ItemAlarmService

    @org.mockito.Mock
    private lateinit var itemHelper: ItemHelper

    @InjectMocks
    lateinit var itemService: ItemService

    @Mock
    lateinit var itemDomainService: ItemDomainService

    @Mock
    lateinit var itemImgDomainService: ItemImgDomainService

    @Mock
    lateinit var itemLinkDomainService: ItemLinkDomainService

    @Mock
    lateinit var itemHashtagDomainService: ItemHashtagDomainService

    @Mock
    lateinit var userDomainService: UserDomainService

    @Mock
    lateinit var recentItemDomainService: RecentItemDomainService

    @Mock
    lateinit var closetDomainService: ClosetDomainService

    @Mock
    lateinit var cacheService: CacheService<ItemDetailFixData>

    @Test
    @DisplayName("아이템 상세 조회 - 캐시 미스")
    fun getItemDetail_cacheMiss() {
        // given
        val user = prepareUser()
        val item = prepareCacheMissItem(user)
        prepareDetailQueries(user, item)
        prepareCacheMissData()

        // when
        val result = itemService.getItemDetail(1L, 100L)

        // then
        assertThat(result).isNotNull()
        verify(item).increaseViewNum()
        verify(recentItemDomainService).saveRecentItem(item, user)
        verify(cacheService).saveWithKey(any(), any<ItemDetailFixData>())
    }

    @Test
    @DisplayName("아이템 상세 조회 - 캐시 히트")
    fun getItemDetail_cacheHit() {
        // given
        val user = prepareUser()
        val item = prepareActiveItem(user)
        prepareCachedData(user)
        prepareDetailQueries(user, item)

        // when
        val result = itemService.getItemDetail(1L, 100L)

        // then
        assertThat(result).isNotNull()
        verify(item).increaseViewNum()
        verify(recentItemDomainService).saveRecentItem(item, user)
        verifyCacheHitSkipsDataLoad()
    }

    @Test
    @DisplayName("비활성 아이템 조회 시 예외 발생")
    fun getItemDetail_ItemNotActive() {
        // given
        val item = mock<Item>()
        whenever(item.itemStatus).thenReturn(ItemStatus.DELETED)
        whenever(itemDomainService.findByIdForDetail(100L)).thenReturn(item)
        whenever(userDomainService.findByIdOrNull(null)).thenReturn(null)

        // when
        val thrown = catchThrowable { itemService.getItemDetail(null, 100L) }

        // then
        assertThat(thrown).isInstanceOf(ItemNotActiveException::class.java)
    }

    private fun prepareUser(): User {
        val user = mock<User>()
        whenever(user.id).thenReturn(1L)

        return user
    }

    private fun prepareActiveItem(user: User): Item {
        val item = mock<Item>()
        whenever(item.itemStatus).thenReturn(ItemStatus.ACTIVE)
        whenever(item.viewNum).thenReturn(10L)
        whenever(item.user).thenReturn(user)

        return item
    }

    private fun prepareCacheMissItem(user: User): Item {
        val item = prepareActiveItem(user)
        whenever(item.id).thenReturn(100L)
        whenever(item.category).thenReturn(mock<ItemCategory>())

        return item
    }

    private fun prepareDetailQueries(user: User, item: Item) {
        whenever(userDomainService.findByIdOrNull(1L)).thenReturn(user)
        whenever(itemDomainService.findByIdForDetail(100L)).thenReturn(item)
        whenever(itemDomainService.getCountDataByItemId(100L)).thenReturn(ItemCountDto(50, 20))

        val closet = mock<Closet>()
        whenever(closet.id).thenReturn(1L)
        whenever(closetDomainService.findAllByUserId(1L)).thenReturn(listOf(closet))
        val status = ItemStatusDto(true, true, false)
        whenever(itemDomainService.getStatusDataByItemId(eq(100L), any<User>(), any<List<Long>>())).thenReturn(status)
    }

    private fun prepareCacheMissData() {
        whenever(cacheService.findByKey(any())).thenReturn(null)
        whenever(itemImgDomainService.findAllByItemId(100L)).thenReturn(emptyList())
        whenever(itemLinkDomainService.findAllByItemId(100L)).thenReturn(emptyList())
        whenever(itemHashtagDomainService.findAllByItemId(100L)).thenReturn(emptyList())
    }

    private fun prepareCachedData(user: User) {
        val data = mock<ItemDetailFixData>()
        prepareCachedClassification(data)
        prepareCachedWriterAndAssets(data, user)
        whenever(cacheService.findByKey(any())).thenReturn(data)
    }

    private fun prepareCachedClassification(data: ItemDetailFixData) {
        val celeb = mock<Celeb>()
        val celebCategory = mock<CelebCategory>()
        whenever(celeb.celebCategory).thenReturn(celebCategory)
        val celebResponse = CelebSearchResponse.from(celeb)
        whenever(data.celeb).thenReturn(celebResponse)
        whenever(data.newCeleb).thenReturn(null)

        val brand = mock<Brand>()
        val brandResponse = BrandSearchResponse.from(brand)
        whenever(data.brand).thenReturn(brandResponse)
        whenever(data.newBrand).thenReturn(null)

        val category = mock<ItemCategory>()
        val categoryResponse = ItemCategoryDto.from(category)
        whenever(data.category).thenReturn(categoryResponse)
    }

    private fun prepareCachedWriterAndAssets(data: ItemDetailFixData, user: User) {
        val writer = UserInfoDto.of(user)
        whenever(data.writer).thenReturn(writer)
        whenever(data.imgList).thenReturn(emptyList())
        whenever(data.linkList).thenReturn(emptyList())
        whenever(data.hashTagList).thenReturn(emptyList())
    }

    private fun verifyCacheHitSkipsDataLoad() {
        verify(itemImgDomainService, never()).findAllByItemId(any())
        verify(itemLinkDomainService, never()).findAllByItemId(any())
        verify(itemHashtagDomainService, never()).findAllByItemId(any())
        verify(cacheService, never()).saveWithKey(any(), any<ItemDetailFixData>())
    }
}
