package com.sluv.api.item.service

import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.celeb.dto.response.CelebSearchResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.item.dto.internal.ItemSaveContext
import com.sluv.api.item.dto.request.ItemPostReqDto
import com.sluv.api.item.dto.response.HotPlaceResDto
import com.sluv.api.item.dto.response.ItemCategoryDto
import com.sluv.api.item.dto.response.ItemDetailFixData
import com.sluv.api.item.dto.response.ItemDetailResDto
import com.sluv.api.item.dto.response.ItemHashtagResponseDto
import com.sluv.api.item.dto.response.ItemPostResDto
import com.sluv.api.item.helper.ItemHelper
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.brand.service.NewBrandDomainService
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.InterestedCelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.item.dto.ItemCountDto
import com.sluv.domain.item.dto.ItemImgDto
import com.sluv.domain.item.dto.ItemLinkDto
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.dto.ItemStatusDto
import com.sluv.domain.item.entity.Item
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
import com.sluv.domain.search.dto.SearchFilterReqDto
import com.sluv.domain.user.dto.UserInfoDto
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.service.FollowDomainService
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.ai.AiModelService
import com.sluv.infra.alarm.service.ItemAlarmService
import com.sluv.infra.cache.CacheService
import com.sluv.infra.counter.view.ViewCounter
import java.util.Collections
import java.util.Random
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ItemService(
    private val itemDomainService: ItemDomainService,
    private val itemImgDomainService: ItemImgDomainService,
    private val itemLinkDomainService: ItemLinkDomainService,
    private val itemHashtagDomainService: ItemHashtagDomainService,
    private val hashtagDomainService: HashtagDomainService,
    private val celebDomainService: CelebDomainService,
    private val interestedCelebDomainService: InterestedCelebDomainService,
    private val itemCategoryDomainService: ItemCategoryDomainService,
    private val brandDomainService: BrandDomainService,
    private val userDomainService: UserDomainService,
    private val userBlockDomainService: UserBlockDomainService,
    private val recentItemDomainService: RecentItemDomainService,
    private val newBrandDomainService: NewBrandDomainService,
    private val newCelebDomainService: NewCelebDomainService,
    private val itemLikeDomainService: ItemLikeDomainService,
    private val followDomainService: FollowDomainService,
    private val closetDomainService: ClosetDomainService,
    private val itemScrapDomainService: ItemScrapDomainService,
    private val aiModelService: AiModelService,
    private val cacheService: CacheService<ItemDetailFixData>,
    private val viewCounter: ViewCounter,
    private val itemAlarmService: ItemAlarmService,
    private val itemHelper: ItemHelper
) {

    private val ITEM_KEY_PREFIX = "item:"

    @Transactional
    fun postItem(userId: Long?, reqDto: ItemPostReqDto): ItemPostResDto {
        val user = userDomainService.findById(userId)
        evictEditedItem(reqDto.id)
        val context = loadItemSaveContext(user, reqDto)
        val postItem = createItemEntity(context)
        val newItem = itemDomainService.saveItem(postItem)

        replaceItemRelations(newItem, reqDto)
        aiModelService.getItemColor(newItem)
        notifyNewItem(reqDto.id, user, newItem)

        return ItemPostResDto.from(newItem.id)
    }

    private fun evictEditedItem(itemId: Long?) {
        if (itemId == null) return

        cacheService.deleteByKey(ITEM_KEY_PREFIX + itemId)
    }

    private fun loadItemSaveContext(user: User, request: ItemPostReqDto): ItemSaveContext {
        val celeb = request.celebId?.let(celebDomainService::findById)
        val brand = request.brandId?.let(brandDomainService::findById)
        val newCeleb = request.newCelebId?.let(newCelebDomainService::findById)
        val newBrand = request.newBrandId?.let(newBrandDomainService::findById)
        val category = itemCategoryDomainService.findById(request.categoryId)

        val previousItem = request.id?.let(itemDomainService::findById)
        val data = itemHelper.convertItemPostReqDtoToItemSaveDto(request) ?: throw NullPointerException()

        return ItemSaveContext(user, celeb, newCeleb, category, brand, newBrand, previousItem, data)
    }

    private fun createItemEntity(context: ItemSaveContext): Item {
        val previousItem = context.previousItem
        if (previousItem != null) {
            return Item.toEntity(
                previousItem.id, context.user, context.celeb, context.newCeleb, context.category,
                context.brand, context.newBrand, context.data, previousItem.viewNum
            )
        }

        return Item.toEntity(
            context.user, context.celeb, context.newCeleb, context.category,
            context.brand, context.newBrand, context.data
        )
    }

    private fun replaceItemRelations(item: Item, request: ItemPostReqDto) {
        itemImgDomainService.deleteAllByItemId(item.id)
        itemLinkDomainService.deleteAllByItemId(item.id)
        itemHashtagDomainService.deleteAllByItemId(item.id)

        val images = request.imgList ?: throw NullPointerException()
        images.forEach { image -> itemImgDomainService.saveItemImg(item, image) }
        request.linkList?.forEach { link -> itemLinkDomainService.saveItemLink(item, link) }
        saveItemHashtags(item, request.hashTagIdList)
    }

    private fun saveItemHashtags(item: Item, hashtagIds: List<Long?>?) {
        if (hashtagIds == null) return

        hashtagIds.forEach { hashtagId ->
            val hashtag = hashtagDomainService.findById(hashtagId)
            itemHashtagDomainService.saveItemHashtag(item, hashtag)
        }
    }

    private fun notifyNewItem(itemId: Long?, user: User, item: Item) {
        if (itemId != null) return

        itemAlarmService.sendAlarmAboutFollowItem(user.id, item.id)
    }

    @Transactional(readOnly = true)
    fun getTopPlace(): List<HotPlaceResDto> {

        return itemDomainService.findTopPlace().asSequence()
            .map { placeName: String -> HotPlaceResDto.from(placeName) }.toUnmodifiableList()
    }

    @Transactional
    fun getItemDetail(userId: Long?, itemId: Long?): ItemDetailResDto {
        val user = userDomainService.findByIdOrNull(userId)
        val item = itemDomainService.findByIdForDetail(itemId)
        validateActiveItem(item, itemId)
        val fixedData = loadOrCacheItemDetail(item, itemId)
        val counts = itemDomainService.getCountDataByItemId(itemId)

        val closetIds = recordRecentItemAndGetClosetIds(item, user)
        val status = itemDomainService.getStatusDataByItemId(itemId, user, closetIds)
        increaseViewNum(item)
        val hasMine = isOwnItem(item, user)

        return assembleItemDetail(item, fixedData, counts, status, hasMine)
    }

    private fun isOwnItem(item: Item, user: User?): Boolean {
        if (user == null) return false

        val author = item.user
        val authorId = author.id ?: throw NullPointerException()

        return authorId == user.id
    }

    private fun validateActiveItem(item: Item, itemId: Long?) {
        if (item.itemStatus == ItemStatus.ACTIVE) return

        log.error("ItemId: {}'s status: {}", itemId, item.itemStatus)
        throw ItemNotActiveException()
    }

    private fun loadOrCacheItemDetail(item: Item, itemId: Long?): ItemDetailFixData {
        val key = ITEM_KEY_PREFIX + itemId
        val cached = cacheService.findByKey(key)
        if (cached != null) return cached

        val data = getItemDetailFixData(item)
        cacheService.saveWithKey(key, data)

        return data
    }

    private fun recordRecentItemAndGetClosetIds(item: Item, user: User?): List<Long> {
        if (user == null) return mutableListOf()

        recentItemDomainService.saveRecentItem(item, user)
        val closets = closetDomainService.findAllByUserId(user.id)

        return closets.asSequence().map { closet -> closet.id }.toUnmodifiableList()
    }

    private fun assembleItemDetail(
        item: Item, fixed: ItemDetailFixData,
        counts: ItemCountDto, status: ItemStatusDto, hasMine: Boolean
    ): ItemDetailResDto {
        return ItemDetailResDto.of(
            item,
            fixed.celeb, fixed.newCeleb, fixed.brand, fixed.newBrand, fixed.category,
            counts.likeCount(), status.likeStatus(), counts.scrapCount(), status.scrapStatus(), item.viewNum,
            fixed.writer, status.followStatus(), hasMine,
            fixed.imgList, fixed.linkList, fixed.hashTagList
        )
    }

    private fun loadItemDetailImages(itemId: Long?): List<ItemImgDto> {
        val images = itemImgDomainService.findAllByItemId(itemId)

        return images.asSequence().map(ItemImgDto::of).toUnmodifiableList()
    }

    private fun loadItemDetailLinks(itemId: Long?): List<ItemLinkDto> {
        val links = itemLinkDomainService.findAllByItemId(itemId)

        return links.asSequence().map(ItemLinkDto::of).toUnmodifiableList()
    }

    private fun loadItemDetailHashtags(itemId: Long?): List<ItemHashtagResponseDto> {
        val hashtags = itemHashtagDomainService.findAllByItemId(itemId)

        return hashtags.asSequence().map(ItemHashtagResponseDto::from).toUnmodifiableList()
    }

    private fun increaseViewNum(item: Item) {
        item.increaseViewNum()
    }

    private fun getItemDetailFixData(item: Item): ItemDetailFixData {
        val itemId = item.id
        val category = ItemCategoryDto.from(item.category)
        val celeb = item.celeb?.let(CelebSearchResponse::from)
        val brand = item.brand?.let(BrandSearchResponse::from)
        val writer = UserInfoDto.of(item.user)

        val images = loadItemDetailImages(itemId)
        val links = loadItemDetailLinks(itemId)
        val hashtags = loadItemDetailHashtags(itemId)

        return ItemDetailFixData.of(
            item, celeb, item.newCeleb, brand, item.newBrand, category, writer,
            images, links, hashtags
        )
    }

    @Transactional
    fun postItemLike(userId: Long?, itemId: Long?) {
        val user = userDomainService.findById(userId)
        val item = itemDomainService.findById(itemId)

        val likeExist = itemLikeDomainService.existsByUserIdAndItemId(user.id, itemId)
        when {
            !likeExist -> {
                itemLikeDomainService.saveItemLike(item, user)
                itemAlarmService.sendAlarmAboutItemLike(user.id, item.id)
            }

            else -> {
                itemLikeDomainService.deleteByUserIdAndItemId(user.id, itemId)
            }
        }

    }

    @Transactional
    fun deleteItem(itemId: Long?) {
        val item = itemDomainService.findById(itemId)

        item.changeStatus(ItemStatus.DELETED)
        itemDomainService.saveItem(item)
        cacheService.deleteByKey(ITEM_KEY_PREFIX + itemId)
    }

    @Transactional(readOnly = true)
    fun getRecentItem(userId: Long?, pageable: Pageable?): PaginationResponse<ItemSimpleDto>? {
        val user = userDomainService.findById(userId)
        val recentItemPage = itemDomainService.getRecentItem(user, pageable)
        val itemSimpleDtos = itemDomainService.getItemSimpleDto(
            user,
            recentItemPage.content
        )
        return PaginationResponse.of(recentItemPage, itemSimpleDtos)

    }

    @Transactional(readOnly = true)
    fun getScrapItem(userId: Long?, pageable: Pageable?): PaginationResponse<ItemSimpleDto>? {
        val user = userDomainService.findById(userId)
        // User, Closet, Item 조인하여 ItemPage 조회
        val itemPage = itemDomainService.getAllScrapItem(user, pageable)
        val itemSimpleDtos = itemDomainService.getItemSimpleDto(user, itemPage.content)
        return PaginationResponse.of(itemPage, itemSimpleDtos)
    }

    @Transactional(readOnly = true)
    fun getRecommendItem(userId: Long?, pageable: Pageable?): PaginationResponse<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        var blockUserIds: List<Long> = mutableListOf()
        if (userId != null) {
            blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
                .map { userBlock: UserBlock -> userBlock.blockedUser.id }
                .toUnmodifiableList()
        }

        val recommendItemPage = itemDomainService.getRecommendItemPage(blockUserIds, pageable)

        val content =
            itemDomainService.getItemSimpleDto(user, recommendItemPage.content)

        return PaginationResponse.of(recommendItemPage, content)
    }

    /**
     * 핫한 셀럽들이 선택한 여름나기 아이템 조회
     */
    @Transactional(readOnly = true)
    fun getSummerItem(userId: Long?, pageable: Pageable, dto: SearchFilterReqDto?): PaginationResponse<ItemSimpleDto>? {
        // itemPage 조회
        val itemPage = itemDomainService.getCelebSummerItem(pageable, dto)
        val user = userDomainService.findByIdOrNull(userId)
        // Content 조립
        val content = itemDomainService.getItemSimpleDto(user, itemPage.content)

        return PaginationResponse.of(itemPage, content)
    }

    /**
     * 지금 당장 구매가능한 아이템 조회
     */
    @Transactional(readOnly = true)
    fun getNowBuyItem(userId: Long?, pageable: Pageable, dto: SearchFilterReqDto?): PaginationResponse<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        var blockUserIds: List<Long> = mutableListOf()
        if (userId != null) {
            blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
                .map { userBlock: UserBlock -> userBlock.blockedUser.id }
                .toUnmodifiableList()
        }
        val itemPage = itemDomainService.getNowBuyItem(blockUserIds, pageable, dto)
        val content = itemDomainService.getItemSimpleDto(user, itemPage.content)
        return PaginationResponse.of(itemPage, content)
    }

    @Transactional(readOnly = true)
    fun getNewItem(userId: Long?, pageable: Pageable?): PaginationResponse<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        var blockUserIds: List<Long> = mutableListOf()
        if (userId != null) {
            blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
                .map { userBlock: UserBlock -> userBlock.blockedUser.id }
                .toUnmodifiableList()
        }

        // itemPage 조회
        val itemPage = itemDomainService.getNewItem(blockUserIds, pageable)

        // Content 조립
        val content = itemDomainService.getItemSimpleDto(user, itemPage.content)

        return PaginationResponse.of(itemPage, content)
    }

    @Transactional(readOnly = true)
    fun getLuxuryItem(userId: Long?, pageable: Pageable, dto: SearchFilterReqDto?): PaginationResponse<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        var blockUserIds: List<Long> = mutableListOf()
        if (userId != null) {
            blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
                .map { userBlock: UserBlock -> userBlock.blockedUser.id }
                .toUnmodifiableList()
        }

        val itemPage = itemDomainService.getLuxuryItem(blockUserIds, pageable, dto)
        val content = itemDomainService.getItemSimpleDto(user, itemPage.content)
        return PaginationResponse.of(itemPage, content)
    }

    @Transactional(readOnly = true)
    fun getEfficientItem(userId: Long?, pageable: Pageable, filterReqDto: SearchFilterReqDto?):
        PaginationResponse<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        var blockUserIds: List<Long> = mutableListOf()
        if (userId != null) {
            blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
                .map { userBlock: UserBlock -> userBlock.blockedUser.id }
                .toUnmodifiableList()
        }

        val itemPage = itemDomainService.getEfficientItem(blockUserIds, pageable, filterReqDto)
        val content = itemDomainService.getItemSimpleDto(user, itemPage.content)
        return PaginationResponse.of(itemPage, content)
    }

    @Transactional(readOnly = true)
    fun getWeekHotItem(userId: Long?): List<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        val itemPage = itemDomainService.weekHotItem
        return itemDomainService.getItemSimpleDto(user, itemPage)
    }

    @Transactional(readOnly = true)
    fun getDayHotItem(userId: Long?): List<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        val itemPage = itemDomainService.dayHotItem
        return itemDomainService.getItemSimpleDto(user, itemPage)
    }

    /**
     * 요즘 핫한 셀럽의 Item 조회
     */
    @Transactional(readOnly = true)
    fun getHotCelebItem(userId: Long?, pageable: Pageable, dto: SearchFilterReqDto?):
        PaginationResponse<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        val celebId = 510L

        val itemPage = itemDomainService.getHotCelebItem(celebId, pageable, dto)

        val content = itemDomainService.getItemSimpleDto(user, itemPage.content)

        return PaginationResponse.of(itemPage, content)
    }

    @Transactional(readOnly = true)
    fun getCurationItem(userId: Long?): List<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        val celebs = findCurationCelebs(user)
        val blockedIds = when {
            user != null -> loadBlockedUserIds(userId)
            else -> mutableListOf()
        }
        val items = itemDomainService.getCurationItem(user, celebs, blockedIds)

        return itemDomainService.getItemSimpleDto(user, items)
    }

    private fun findCurationCelebs(user: User?): List<Celeb> {
        if (user == null) return celebDomainService.findTop10Celeb()

        val interests = interestedCelebDomainService.findInterestedCelebByUser(user)

        return interests.mapNotNull { interest -> interest.celeb }
    }

    private fun loadBlockedUserIds(userId: Long?): List<Long> {
        val blocks = userBlockDomainService.getAllBlockedUser(userId)

        return blocks.asSequence().map { block ->
            val blockedUser = block.blockedUser
            blockedUser.id
        }.toUnmodifiableList()
    }

    @Transactional(readOnly = true)
    fun getHowAboutItem(userId: Long?): List<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        var blockUserIds: List<Long> = mutableListOf()
        if (userId != null) {
            blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
                .map { userBlock: UserBlock -> userBlock.blockedUser.id }
                .toUnmodifiableList()
        }

        val items = itemDomainService.getAllByItemStatus(blockUserIds, ItemStatus.ACTIVE)
        Collections.shuffle(items, Random())
        return itemDomainService.getItemSimpleDto(user, items.subList(0, 4))
    }

    @Transactional(readOnly = true)
    fun getSameCelebItems(userId: Long?, itemId: Long?): List<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        val blockedIds = userId?.let(::loadBlockedUserIds) ?: mutableListOf()
        val item = itemDomainService.getItemByIdWithCelebAndBrand(itemId)
        val sameCelebItems = findSameCelebItems(item, itemId, blockedIds)

        return itemDomainService.getItemSimpleDto(user, sameCelebItems)
    }

    private fun findSameCelebItems(item: Item, itemId: Long?, blockedIds: List<Long>): List<Item> {
        val celeb = item.celeb
        val isRegisteredCeleb = celeb != null
        val targetId = when {
            celeb != null -> celeb.id
            else -> {
                val newCeleb = item.newCeleb
                newCeleb.id
            }
        }

        return itemDomainService.findSameCelebItem(itemId, targetId, isRegisteredCeleb, blockedIds)
    }

    @Transactional(readOnly = true)
    fun getSameBrandItem(userId: Long?, itemId: Long?): List<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        val blockedIds = userId?.let(::loadBlockedUserIds) ?: mutableListOf()
        val item = itemDomainService.getItemByIdWithCelebAndBrand(itemId)
        val sameBrandItems = findSameBrandItems(item, itemId, blockedIds)

        return itemDomainService.getItemSimpleDto(user, sameBrandItems)
    }

    private fun findSameBrandItems(item: Item, itemId: Long?, blockedIds: List<Long>): List<Item> {
        val brand = item.brand
        val isRegisteredBrand = brand != null
        val targetId = when {
            brand != null -> brand.id
            else -> {
                val newBrand = item.newBrand
                newBrand.id
            }
        }

        return itemDomainService.findSameBrandItem(itemId, targetId, isRegisteredBrand, blockedIds)
    }

    @Transactional(readOnly = true)
    fun getTogetherScrapItem(userId: Long?, itemId: Long?): List<ItemSimpleDto>? {
        val user = userDomainService.findByIdOrNull(userId)
        var blockUserIds: List<Long> = mutableListOf()
        if (userId != null) {
            blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
                .map { userBlock: UserBlock -> userBlock.blockedUser.id }
                .toUnmodifiableList()
        }

        val recentAddClosets = closetDomainService.getRecentAddCloset(itemId)
        val sameClosetItems = itemDomainService.getSameClosetItems(itemId, recentAddClosets, blockUserIds)
        return itemDomainService.getItemSimpleDto(user, sameClosetItems)
    }

    @Transactional(readOnly = true)
    fun getTrendItems(userId: Long?, pageable: Pageable?): List<ItemSimpleDto>? {
        val user = userDomainService.findById(userId)
        var blockUserIds: List<Long> = mutableListOf()
        if (userId != null) {
            blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
                .map { userBlock: UserBlock -> userBlock.blockedUser.id }
                .toUnmodifiableList()
        }

        val itemPage = itemDomainService.getTrendItems(blockUserIds, pageable)
        return itemDomainService.getItemSimpleDto(user, itemPage.content)
    }

    companion object {
        private val log: Logger =
            LoggerFactory.getLogger(ItemService::class.java)

    }
}
