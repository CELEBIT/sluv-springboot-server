package com.sluv.api.item.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationCountResponse
import com.sluv.api.item.dto.internal.TempItemRelationMaps
import com.sluv.api.item.dto.internal.TempItemSaveContext
import com.sluv.api.item.dto.request.TempItemPostReqDto
import com.sluv.api.item.dto.response.ItemHashtagResponseDto
import com.sluv.api.item.dto.response.TempItemCountResDto
import com.sluv.api.item.dto.response.TempItemResDto
import com.sluv.api.item.helper.ItemHelper
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.brand.service.NewBrandDomainService
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.item.dto.ItemImgDto
import com.sluv.domain.item.dto.ItemLinkDto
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
import java.util.function.Consumer
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TempItemService(
    private val userDomainService: UserDomainService,
    private val tempItemDomainService: TempItemDomainService,
    private val tempItemLinkDomainService: TempItemLinkDomainService,
    private val tempItemImgDomainService: TempItemImgDomainService,
    private val tempItemHashtagDomainService: TempItemHashtagDomainService,
    private val hashtagDomainService: HashtagDomainService,
    private val celebDomainService: CelebDomainService,
    private val itemCategoryDomainService: ItemCategoryDomainService,
    private val brandDomainService: BrandDomainService,
    private val newBrandDomainService: NewBrandDomainService,
    private val newCelebDomainService: NewCelebDomainService,
    private val itemHelper: ItemHelper
) {

    @Transactional
    fun postTempItem(userId: Long?, reqDto: TempItemPostReqDto): Long? {
        val user = userDomainService.findById(userId)
        val context = loadTempItemSaveContext(user, reqDto)
        val candidate = createTempItemEntity(context)
        val saved = tempItemDomainService.saveTempItem(candidate)

        replaceTempItemImages(candidate.id, saved, reqDto.imgList)
        replaceTempItemLinks(candidate.id, saved, reqDto.linkList)
        replaceTempItemHashtags(candidate.id, saved, reqDto.hashTagIdList)

        return saved.id
    }

    private fun loadTempItemSaveContext(user: User, request: TempItemPostReqDto): TempItemSaveContext {
        val celeb = request.celebId?.let(celebDomainService::findById)
        val brand = request.brandId?.let(brandDomainService::findById)
        val newCeleb = request.newCelebId?.let(newCelebDomainService::findById)
        val newBrand = request.newBrandId?.let(newBrandDomainService::findById)
        val category = request.categoryId?.let(itemCategoryDomainService::findById)

        val previous = request.id?.let(tempItemDomainService::findByIdOrNull)
        val data = itemHelper.convertTempItemPostReqDtoToTempItemSaveDto(request) ?: throw NullPointerException()

        return TempItemSaveContext(user, celeb, newCeleb, category, brand, newBrand, previous, data)
    }

    private fun createTempItemEntity(context: TempItemSaveContext): TempItem {
        val previous = context.previous
        if (previous != null) {
            return TempItem.toEntity(
                previous.id, context.user, context.celeb, context.newCeleb, context.category,
                context.brand, context.newBrand, context.data
            )
        }

        return TempItem.toEntity(
            context.user, context.celeb, context.newCeleb, context.category,
            context.brand, context.newBrand, context.data
        )
    }

    private fun replaceTempItemImages(sourceId: Long?, saved: TempItem, images: List<ItemImgDto?>?) {
        tempItemImgDomainService.deleteAllByTempItemId(sourceId)
        if (images == null) return

        images.forEach { image -> tempItemImgDomainService.saveTempItemImg(saved, image) }
    }

    private fun replaceTempItemLinks(sourceId: Long?, saved: TempItem, links: List<ItemLinkDto?>?) {
        tempItemLinkDomainService.deleteAllByTempItemId(sourceId)
        if (links == null) return

        links.forEach { link -> tempItemLinkDomainService.saveTempItemLink(saved, link) }
    }

    private fun replaceTempItemHashtags(sourceId: Long?, saved: TempItem, hashtagIds: List<Long?>?) {
        tempItemHashtagDomainService.deleteAllByTempItemId(sourceId)
        if (hashtagIds == null) return

        hashtagIds.forEach { hashtagId ->
            val hashtag = hashtagDomainService.findById(hashtagId)
            tempItemHashtagDomainService.saveTempItemHashtag(saved, hashtag)
        }
    }

    @Transactional(readOnly = true)
    fun getTempItemList(userId: Long?, pageable: Pageable?): PaginationCountResponse<TempItemResDto> {
        val user = userDomainService.findById(userId)
        val page = tempItemDomainService.getTempItemList(user, pageable)
        val relations = loadTempItemRelations(page.content)
        val responses = page.content.asSequence().map { item -> toTempItemResponse(item, relations) }.toUnmodifiableList()

        return PaginationCountResponse(page.hasNext(), page.number, responses, page.totalElements)
    }

    private fun loadTempItemRelations(items: List<TempItem>): TempItemRelationMaps {
        val images = tempItemImgDomainService.getTempItemImages(items)
        val links = tempItemLinkDomainService.getTempItemLinks(items)
        val hashtags = tempItemHashtagDomainService.getTempItemHashtags(items)

        val imageMap = groupTempItemImages(images)
        val linkMap = groupTempItemLinks(links)
        val hashtagMap = groupTempItemHashtags(hashtags)

        return TempItemRelationMaps(imageMap, linkMap, hashtagMap)
    }

    private fun groupTempItemImages(images: List<TempItemImg>): Map<Long, List<ItemImgDto>> {
        val grouped = hashMapOf<Long, MutableList<ItemImgDto>>()
        images.forEach { image ->
            val owner = image.tempItem
            val ownerId = owner.id ?: throw NullPointerException()
            val values = grouped.getOrPut(ownerId) { mutableListOf() }
            val dto = ItemImgDto.of(image)
            values.add(dto)
        }

        return grouped
    }

    private fun groupTempItemLinks(links: List<TempItemLink>): Map<Long, List<ItemLinkDto>> {
        val grouped = hashMapOf<Long, MutableList<ItemLinkDto>>()
        links.forEach { link ->
            val owner = link.tempItem
            val ownerId = owner.id ?: throw NullPointerException()
            val values = grouped.getOrPut(ownerId) { mutableListOf() }
            val dto = ItemLinkDto.of(link)
            values.add(dto)
        }

        return grouped
    }

    private fun groupTempItemHashtags(hashtags: List<TempItemHashtag>): Map<Long, List<Hashtag?>> {
        val grouped = hashMapOf<Long, MutableList<Hashtag?>>()
        hashtags.forEach { relation ->
            val owner = relation.tempItem
            val ownerId = owner.id ?: throw NullPointerException()
            val values = grouped.getOrPut(ownerId) { mutableListOf() }
            values.add(relation.hashtag)
        }

        return grouped
    }

    private fun toTempItemResponse(item: TempItem, relations: TempItemRelationMaps): TempItemResDto {
        val itemId: Long? = item.id
        val sourceHashtags = relations.hashtags[itemId]
        val hashtags = sourceHashtags?.asSequence()?.map { hashtag ->
            ItemHashtagResponseDto.from(hashtag ?: throw NullPointerException())
        }?.toList()

        return TempItemResDto.of(item, relations.images[itemId], relations.links[itemId], hashtags)
    }

    @Transactional
    fun deleteTempItem(tempItemId: Long?) {
        // 관련된 삭제
        // 1. tempItemImg 삭제
        tempItemImgDomainService.deleteAllByTempItemId(tempItemId)
        // 2. tempItemLink 삭제
        tempItemLinkDomainService.deleteAllByTempItemId(tempItemId)
        // 3. tempItemHashtag 삭제
        tempItemHashtagDomainService.deleteAllByTempItemId(tempItemId)

        // tempItem 삭제
        tempItemDomainService.deleteById(tempItemId)
    }

    @Transactional
    fun deleteAllTempItem(userId: Long?) {
        // 1. 해당 유저의 모든 TempItem 조회
        val tempItemList = tempItemDomainService.findAllExceptLast(userId)

        // 2. 모든 TempItem에 대한 관련된 삭제
        tempItemList.forEach(Consumer { tempItem: TempItem ->
            // 2-1. tempItemImg 삭제
            tempItemImgDomainService.deleteAllByTempItemId(tempItem.id)
            // 2-2. tempItemLink 삭제ㅎ
            tempItemLinkDomainService.deleteAllByTempItemId(tempItem.id)
            // 2-3. tempItemHashtag 삭제
            tempItemHashtagDomainService.deleteAllByTempItemId(tempItem.id)
            // 3. TempItem 삭제
            tempItemDomainService.deleteById(tempItem.id)

        })

    }

    @Transactional(readOnly = true)
    fun countTempItemCount(userId: Long?): TempItemCountResDto? {
        return TempItemCountResDto.from(tempItemDomainService.countByUserId(userId))
    }

}
