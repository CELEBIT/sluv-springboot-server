package com.sluv.api.domain.item.service

import com.sluv.api.item.dto.request.ItemPostReqDto
import com.sluv.api.item.dto.response.ItemDetailFixData
import com.sluv.api.item.helper.ItemHelper
import com.sluv.api.item.service.ItemService
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.brand.service.NewBrandDomainService
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.InterestedCeleb
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.InterestedCelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.item.dto.*
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.ItemCategory
import com.sluv.domain.item.enums.ItemStatus
import com.sluv.domain.item.service.*
import com.sluv.domain.item.service.hashtag.HashtagDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.service.FollowDomainService
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.ai.AiModelService
import com.sluv.infra.alarm.service.ItemAlarmService
import com.sluv.infra.cache.CacheService
import com.sluv.infra.counter.view.ViewCounter
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.NullSource
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.ArgumentMatchers.anyString
import org.mockito.InOrder
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class ItemServiceBehaviorTest {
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
    lateinit var hashtagDomainService: HashtagDomainService
    @Mock
    lateinit var celebDomainService: CelebDomainService
    @Mock
    lateinit var interestedCelebDomainService: InterestedCelebDomainService
    @Mock
    lateinit var itemCategoryDomainService: ItemCategoryDomainService
    @Mock
    lateinit var brandDomainService: BrandDomainService
    @Mock
    lateinit var userDomainService: UserDomainService
    @Mock
    lateinit var userBlockDomainService: UserBlockDomainService
    @Mock
    lateinit var recentItemDomainService: RecentItemDomainService
    @Mock
    lateinit var newBrandDomainService: NewBrandDomainService
    @Mock
    lateinit var newCelebDomainService: NewCelebDomainService
    @Mock
    lateinit var itemLikeDomainService: ItemLikeDomainService
    @Mock
    lateinit var followDomainService: FollowDomainService
    @Mock
    lateinit var closetDomainService: ClosetDomainService
    @Mock
    lateinit var itemScrapDomainService: ItemScrapDomainService
    @Mock
    lateinit var aiModelService: AiModelService
    @Mock
    lateinit var cacheService: CacheService<ItemDetailFixData>
    @Mock
    lateinit var viewCounter: ViewCounter
    @Mock
    lateinit var itemAlarmService: ItemAlarmService
    @Mock
    lateinit var itemHelper: ItemHelper

    private val storedItem = Item.builder().id(100L).viewNum(42L).build()

    @Test
    fun createsItemAndNotifiesFollowers() {
        // given
        val request = preparePost(null)

        // when
        val result = itemService.postItem(1L, request)

        // then
        assertEquals(100L, result.itemId)
        assertSavedItem(null, 0L)
        val calls = verifyPostSequence()
        calls.verify(itemAlarmService).sendAlarmAboutFollowItem(1L, 100L)
        verify(cacheService, never()).deleteByKey(anyString())
    }

    @Test
    fun updatesItemPreservingViewsAndSkippingCreationNotice() {
        // given
        val request = preparePost(100L)
        val previous = Item.builder().id(100L).viewNum(42L).build()
        whenever(itemDomainService.findById(100L)).thenReturn(previous)

        // when
        val result = itemService.postItem(1L, request)

        // then
        assertEquals(100L, result.itemId)
        assertSavedItem(100L, 42L)
        verify(cacheService).deleteByKey("item:100")
        verifyPostSequence()
        verify(itemAlarmService, never()).sendAlarmAboutFollowItem(any<Long>(), any<Long>())
    }

    private fun preparePost(id: Long?): ItemPostReqDto {
        val request = ItemPostReqDto()
        request.id = id
        request.categoryId = 2L
        request.itemName = "shirt"
        request.price = 100
        request.imgList = emptyList()
        val user = User.builder().id(1L).build()
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(itemCategoryDomainService.findById(2L)).thenReturn(mock<ItemCategory>())
        val data = ItemSaveDto.builder().itemName("shirt").price(100).build()
        whenever(itemHelper.convertItemPostReqDtoToItemSaveDto(request)).thenReturn(data)
        whenever(itemDomainService.saveItem(any<Item>())).thenReturn(storedItem)

        return request
    }

    private fun assertSavedItem(expectedId: Long?, expectedViewNum: Long) {
        val saved = argumentCaptor<Item>()
        verify(itemDomainService).saveItem(saved.capture())
        val item = saved.firstValue
        val actualId: Long? = item.id
        assertThat(actualId).isEqualTo(expectedId)
        assertEquals(expectedViewNum, item.viewNum)
        assertEquals("shirt", item.name)
        assertEquals(100, item.price)
    }

    private fun verifyPostSequence(): InOrder {
        val calls = inOrder(itemImgDomainService, itemLinkDomainService,
                itemHashtagDomainService, aiModelService, itemAlarmService)
        calls.verify(itemImgDomainService).deleteAllByItemId(100L)
        calls.verify(itemLinkDomainService).deleteAllByItemId(100L)
        calls.verify(itemHashtagDomainService).deleteAllByItemId(100L)
        calls.verify(aiModelService).getItemColor(storedItem)

        return calls
    }

    @Test
    fun readsAnonymousDetailWithoutMemberSideEffects() {
        // given
        prepareAnonymousDetail()

        // when
        val result = itemService.getItemDetail(null, 100L)

        // then
        assertEquals(false, result.hasMine)
        assertEquals(11L, result.viewNum)
        verify(recentItemDomainService, never()).saveRecentItem(any<Item>(), anyOrNull<User>())
        verify(closetDomainService, never()).findAllByUserId(any<Long>())
        verify(itemDomainService).getStatusDataByItemId(100L, null, emptyList())
    }

    private fun prepareAnonymousDetail() {
        val item = Item.builder().id(100L).viewNum(10L).itemStatus(ItemStatus.ACTIVE).build()
        whenever(userDomainService.findByIdOrNull(null)).thenReturn(null)
        whenever(itemDomainService.findByIdForDetail(100L)).thenReturn(item)
        whenever(cacheService.findByKey("item:100")).thenReturn(ItemDetailFixData())
        whenever(itemDomainService.getCountDataByItemId(100L)).thenReturn(ItemCountDto(1, 2))
        val status = ItemStatusDto(false, false, false)
        whenever(itemDomainService.getStatusDataByItemId(100L, null, emptyList())).thenReturn(status)
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = [99L])
    fun getsDefaultCurationWhenUserAbsent(userId: Long?) {
        // given
        whenever(userDomainService.findByIdOrNull(userId)).thenReturn(null)
        val celebs = listOf(mock<Celeb>())
        whenever(celebDomainService.findTop10Celeb()).thenReturn(celebs)
        val expected = prepareCurationResult(null, celebs, emptyList())

        // when
        val actual = itemService.getCurationItem(userId)

        // then
        assertSame(expected, actual)
        verify(interestedCelebDomainService, never()).findInterestedCelebByUser(any<User>())
        verify(userBlockDomainService, never()).getAllBlockedUser(anyOrNull<Long>())
    }

    @Test
    fun usesMemberInterestsAndBlockedIdsForCuration() {
        // given
        val expected = prepareMemberCuration()

        // when
        val actual = itemService.getCurationItem(1L)

        // then
        assertSame(expected, actual)
        verify(celebDomainService, never()).findTop10Celeb()
    }

    private fun prepareMemberCuration(): List<ItemSimpleDto> {
        val user = User.builder().id(1L).build()
        val celeb = mock<Celeb>()
        whenever(userDomainService.findByIdOrNull(1L)).thenReturn(user)
        val interests = listOf(
                InterestedCeleb.builder().celeb(celeb).build(), InterestedCeleb.builder().build())
        whenever(interestedCelebDomainService.findInterestedCelebByUser(user)).thenReturn(interests)

        val blocked = User.builder().id(2L).build()
        val entry = UserBlock.builder().blockedUser(blocked).build()
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(listOf(entry))

        return prepareCurationResult(user, listOf(celeb), listOf(2L))
    }

    private fun prepareCurationResult(user: User?, celebs: List<Celeb>, blockedIds: List<Long>): List<ItemSimpleDto> {
        val items = listOf(storedItem)
        val content = listOf(mock<ItemSimpleDto>())
        whenever(itemDomainService.getCurationItem(user, celebs, blockedIds)).thenReturn(items)
        whenever(itemDomainService.getItemSimpleDto(user, items)).thenReturn(content)

        return content
    }

    @ParameterizedTest
    @ValueSource(booleans = [true, false])
    fun findsSameCelebUsingRegisteredOrNewCeleb(registered: Boolean) {
        // given
        val expected = prepareSameCeleb(registered)

        // when
        val actual = itemService.getSameCelebItems(1L, 100L)

        // then
        assertSame(expected, actual)
    }

    private fun prepareSameCeleb(registered: Boolean): List<ItemSimpleDto> {
        val user = prepareSearcher()
        var celeb: Celeb? = null
        if (registered) {
            celeb = Celeb.builder().id(7L).build()
        }
        val newCeleb = NewCeleb.builder().id(8L).build()
        val item = Item.builder().celeb(celeb).newCeleb(newCeleb).build()
        whenever(itemDomainService.getItemByIdWithCelebAndBrand(100L)).thenReturn(item)

        val targetId = expectedCelebId(registered)
        val items = listOf(storedItem)
        val content = listOf(mock<ItemSimpleDto>())
        whenever(itemDomainService.findSameCelebItem(100L, targetId, registered, listOf(2L))).thenReturn(items)
        whenever(itemDomainService.getItemSimpleDto(user, items)).thenReturn(content)

        return content
    }

    private fun prepareSearcher(): User {
        val user = User.builder().id(1L).build()
        val blocked = User.builder().id(2L).build()
        val entry = UserBlock.builder().blockedUser(blocked).build()
        whenever(userDomainService.findByIdOrNull(1L)).thenReturn(user)
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(listOf(entry))

        return user
    }

    @ParameterizedTest
    @ValueSource(booleans = [true, false])
    fun findsSameBrandUsingRegisteredOrNewBrand(registered: Boolean) {
        // given
        val expected = prepareSameBrand(registered)

        // when
        val actual = itemService.getSameBrandItem(1L, 100L)

        // then
        assertSame(expected, actual)
    }

    private fun prepareSameBrand(registered: Boolean): List<ItemSimpleDto> {
        val user = prepareSearcher()
        var brand: Brand? = null
        if (registered) {
            brand = Brand.builder().id(17L).build()
        }
        val newBrand = NewBrand.builder().id(18L).build()
        val item = Item.builder().brand(brand).newBrand(newBrand).build()
        whenever(itemDomainService.getItemByIdWithCelebAndBrand(100L)).thenReturn(item)

        val targetId = expectedBrandId(registered)
        val items = listOf(storedItem)
        val content = listOf(mock<ItemSimpleDto>())
        whenever(itemDomainService.findSameBrandItem(100L, targetId, registered, listOf(2L))).thenReturn(items)
        whenever(itemDomainService.getItemSimpleDto(user, items)).thenReturn(content)

        return content
    }

    private fun expectedCelebId(registered: Boolean): Long = when {
        registered -> 7L
        else -> 8L
    }

    private fun expectedBrandId(registered: Boolean): Long = when {
        registered -> 17L
        else -> 18L
    }
}
