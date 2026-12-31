package com.sluv.api.domain.item.service

import com.sluv.api.item.dto.request.TempItemPostReqDto
import com.sluv.api.item.dto.response.TempItemResDto
import com.sluv.api.item.helper.ItemHelper
import com.sluv.api.item.service.TempItemService
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.brand.service.NewBrandDomainService
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.item.dto.ItemImgDto
import com.sluv.domain.item.dto.ItemLinkDto
import com.sluv.domain.item.dto.TempItemSaveDto
import com.sluv.domain.item.entity.TempItem
import com.sluv.domain.item.entity.TempItemImg
import com.sluv.domain.item.entity.TempItemLink
import com.sluv.domain.item.entity.hashtag.Hashtag
import com.sluv.domain.item.entity.hashtag.TempItemHashtag
import com.sluv.domain.item.service.ItemCategoryDomainService
import com.sluv.domain.item.service.TempItemDomainService
import com.sluv.domain.item.service.TempItemImgDomainService
import com.sluv.domain.item.service.TempItemLinkDomainService
import com.sluv.domain.item.service.hashtag.HashtagDomainService
import com.sluv.domain.item.service.hashtag.TempItemHashtagDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.UserDomainService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.invocation.InvocationOnMock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.test.util.ReflectionTestUtils

@ExtendWith(MockitoExtension::class)
class TempItemServiceBehaviorTest {
    @InjectMocks
    lateinit var tempItemService: TempItemService
    @Mock
    lateinit var userDomainService: UserDomainService
    @Mock
    lateinit var tempItemDomainService: TempItemDomainService
    @Mock
    lateinit var tempItemLinkDomainService: TempItemLinkDomainService
    @Mock
    lateinit var tempItemImgDomainService: TempItemImgDomainService
    @Mock
    lateinit var tempItemHashtagDomainService: TempItemHashtagDomainService
    @Mock
    lateinit var hashtagDomainService: HashtagDomainService
    @Mock
    lateinit var celebDomainService: CelebDomainService
    @Mock
    lateinit var itemCategoryDomainService: ItemCategoryDomainService
    @Mock
    lateinit var brandDomainService: BrandDomainService
    @Mock
    lateinit var newBrandDomainService: NewBrandDomainService
    @Mock
    lateinit var newCelebDomainService: NewCelebDomainService
    @Mock
    lateinit var itemHelper: ItemHelper

    private val image = mock<ItemImgDto>()
    private val link = mock<ItemLinkDto>()
    private val tag = mock<Hashtag>()

    @Test
    fun createsPartialDraftWithAbsentCollections() {
        // given
        val request = prepareRequest(null)

        // when
        val id = tempItemService.postTempItem(1L, request)

        // then
        assertThat(id).isEqualTo(100L)
        assertSavedDraft()
        verifyAbsentAssetReplacement()
        verifyNoInteractions(celebDomainService, brandDomainService, newCelebDomainService,
                newBrandDomainService, itemCategoryDomainService, hashtagDomainService)
    }

    @Test
    fun updatesDraftReplacingEachAssetKindInOrder() {
        // given
        val request = prepareRequestWithAssets()

        // when
        val id = tempItemService.postTempItem(1L, request)

        // then
        assertThat(id).isEqualTo(100L)
        assertSavedDraft()
        verifyOrderedAssetReplacement()
    }

    private fun prepareRequest(id: Long?): TempItemPostReqDto {
        val request = TempItemPostReqDto()
        request.id = id
        val user = User.builder().id(1L).build()
        whenever(userDomainService.findById(1L)).thenReturn(user)
        val data = TempItemSaveDto.builder().itemName("draft").build()
        whenever(itemHelper.convertTempItemPostReqDtoToTempItemSaveDto(request)).thenReturn(data)
        whenever(tempItemDomainService.saveTempItem(any<TempItem>())).thenAnswer { invocation -> persistDraft(invocation) }

        return request
    }

    private fun persistDraft(invocation: InvocationOnMock): TempItem {
        val item = invocation.getArgument<TempItem>(0)
        if (item.id == null) {
            ReflectionTestUtils.setField(item, "id", 100L)
        }
        return item
    }

    private fun prepareRequestWithAssets(): TempItemPostReqDto {
        val request = prepareRequest(100L)
        request.imgList = listOf(image)
        request.linkList = listOf(link)
        request.hashTagIdList = listOf(2L)
        val previous = TempItem.builder().id(100L).build()
        whenever(tempItemDomainService.findByIdOrNull(100L)).thenReturn(previous)
        whenever(hashtagDomainService.findById(2L)).thenReturn(tag)

        return request
    }

    private fun assertSavedDraft() {
        val saved = argumentCaptor<TempItem>()
        verify(tempItemDomainService).saveTempItem(saved.capture())
        val item = saved.firstValue
        assertThat(item.id).isEqualTo(100L)
        assertThat(item.name).isEqualTo("draft")
        val price: Int? = item.price
        assertThat(price).isNull()
    }

    private fun verifyAbsentAssetReplacement() {
        val calls = inOrder(tempItemImgDomainService, tempItemLinkDomainService, tempItemHashtagDomainService)
        calls.verify(tempItemImgDomainService).deleteAllByTempItemId(100L)
        calls.verify(tempItemLinkDomainService).deleteAllByTempItemId(100L)
        calls.verify(tempItemHashtagDomainService).deleteAllByTempItemId(100L)
        verify(tempItemImgDomainService, never()).saveTempItemImg(any(), any())
        verify(tempItemLinkDomainService, never()).saveTempItemLink(any(), any())
        verify(tempItemHashtagDomainService, never()).saveTempItemHashtag(any(), any())
        verifyNoMoreInteractions(tempItemImgDomainService, tempItemLinkDomainService, tempItemHashtagDomainService)
    }

    private fun verifyOrderedAssetReplacement() {
        val calls = inOrder(tempItemImgDomainService, tempItemLinkDomainService,
                tempItemHashtagDomainService, hashtagDomainService)
        calls.verify(tempItemImgDomainService).deleteAllByTempItemId(100L)
        calls.verify(tempItemImgDomainService).saveTempItemImg(any<TempItem>(), eq(image))
        calls.verify(tempItemLinkDomainService).deleteAllByTempItemId(100L)
        calls.verify(tempItemLinkDomainService).saveTempItemLink(any<TempItem>(), eq(link))
        calls.verify(tempItemHashtagDomainService).deleteAllByTempItemId(100L)
        calls.verify(hashtagDomainService).findById(2L)
        calls.verify(tempItemHashtagDomainService).saveTempItemHashtag(any<TempItem>(), eq(tag))
    }

    @Test
    fun loadsPagedDraftsWithGroupedAssetsAndNullMissingGroups() {
        // given
        val pageable = PageRequest.of(0, 2)
        val items = preparePagedDrafts(pageable)

        // when
        val result = tempItemService.getTempItemList(1L, pageable)

        // then
        assertThat(result.hasNext).isTrue()
        assertThat(result.page).isZero()
        assertThat(result.countNum).isEqualTo(3L)
        val rows = requireNotNull(result.content)
        assertThat(rows.map { row -> row.id }).containsExactly(10L, 20L)
        assertGroupedAssets(rows[0])
        assertAbsentAssets(rows[1])
        verifyBatchLoads(items)
    }

    @Test
    fun loadsEmptyPageWithoutInventingContentOrSkippingBatchCalls() {
        // given
        val pageable = PageRequest.of(1, 2)
        prepareEmptyPage(pageable)

        // when
        val result = tempItemService.getTempItemList(1L, pageable)

        // then
        assertThat(result.hasNext).isFalse()
        assertThat(result.page).isEqualTo(1)
        assertThat(result.countNum).isZero()
        assertThat(result.content).isEmpty()
        verifyBatchLoads(emptyList())
    }

    private fun preparePagedDrafts(pageable: Pageable): List<TempItem> {
        val user = User.builder().id(1L).build()
        whenever(userDomainService.findById(1L)).thenReturn(user)
        val first = TempItem.builder().id(10L).name("one").build()
        val second = TempItem.builder().id(20L).name("two").build()
        val items = listOf(first, second)
        val page = PageImpl(items, pageable, 3L)
        whenever(tempItemDomainService.getTempItemList(user, pageable)).thenReturn(page)
        preparePagedAssets(first, items)

        return items
    }

    private fun preparePagedAssets(first: TempItem, items: List<TempItem>) {
        val firstImage = TempItemImg.builder().tempItem(first).tempItemImgUrl("a").build()
        val secondImage = TempItemImg.builder().tempItem(first).tempItemImgUrl("c").build()
        whenever(tempItemImgDomainService.getTempItemImages(items)).thenReturn(listOf(firstImage, secondImage))

        val firstLink = TempItemLink.builder().tempItem(first).tempItemLinkUrl("link").build()
        whenever(tempItemLinkDomainService.getTempItemLinks(items)).thenReturn(listOf(firstLink))
        val hashtag = Hashtag.builder().id(2L).content("tag").build()
        val relation = TempItemHashtag.builder().tempItem(first).hashtag(hashtag).build()
        whenever(tempItemHashtagDomainService.getTempItemHashtags(items)).thenReturn(listOf(relation))
    }

    private fun prepareEmptyPage(pageable: Pageable) {
        val user = User.builder().id(1L).build()
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(tempItemDomainService.getTempItemList(user, pageable)).thenReturn(Page.empty(pageable))
        whenever(tempItemImgDomainService.getTempItemImages(emptyList())).thenReturn(emptyList())
        whenever(tempItemLinkDomainService.getTempItemLinks(emptyList())).thenReturn(emptyList())
        whenever(tempItemHashtagDomainService.getTempItemHashtags(emptyList())).thenReturn(emptyList())
    }

    private fun assertGroupedAssets(row: TempItemResDto) {
        val images = requireNotNull(row.imgList)
        val links = requireNotNull(row.linkList)
        val hashtags = requireNotNull(row.hashTagList)

        assertThat(images.map { image -> image?.imgUrl }).containsExactly("a", "c")
        assertThat(links.map { link -> link?.itemLinkUrl }).containsExactly("link")
        assertThat(hashtags.map { hashtag -> hashtag?.hashtagId }).containsExactly(2L)
    }

    private fun assertAbsentAssets(row: TempItemResDto) {
        assertThat(row.imgList).isNull()
        assertThat(row.linkList).isNull()
        assertThat(row.hashTagList).isNull()
    }

    private fun verifyBatchLoads(items: List<TempItem>) {
        val calls = inOrder(tempItemImgDomainService, tempItemLinkDomainService, tempItemHashtagDomainService)
        calls.verify(tempItemImgDomainService).getTempItemImages(items)
        calls.verify(tempItemLinkDomainService).getTempItemLinks(items)
        calls.verify(tempItemHashtagDomainService).getTempItemHashtags(items)
        verifyNoMoreInteractions(tempItemImgDomainService, tempItemLinkDomainService, tempItemHashtagDomainService)
    }
}
