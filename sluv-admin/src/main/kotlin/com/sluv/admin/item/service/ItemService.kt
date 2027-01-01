package com.sluv.admin.item.service

import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.admin.item.dto.response.HotItemResDto
import com.sluv.admin.user.dto.response.UserCountByCategoryResDto
import com.sluv.domain.item.service.ItemDomainService
import org.springframework.stereotype.Service

@Service
class ItemService(
    private val itemDomainService: ItemDomainService
) {
    fun getItemCountByCelebCategoryParent(): UserCountByCategoryResDto {
        val items = itemDomainService.getAllItemWithCelebCategory()
        val categories = items.map { it.celeb.celebCategory }.map { it.parent ?: it }
        val counts = categories.groupingBy { (it.name ?: throw NullPointerException()) }.foldTo(
            hashMapOf(),
            0L,
        ) { count, _ -> count + 1 }
        return UserCountByCategoryResDto.of(counts, items.size.toLong())
    }

    fun getItemCountByCelebCategoryChild(parentCategory: String?): UserCountByCategoryResDto {
        val items = itemDomainService.getAllItemWithCelebCategory()
        val categories = items.map { it.celeb.celebCategory }.filter { it.parent != null }
            .filter { it.parent.name.equals(parentCategory) }
        val counts = categories.groupingBy { (it.name ?: throw NullPointerException()) }.foldTo(
            hashMapOf(),
            0L,
        ) { count, _ -> count + 1 }
        return UserCountByCategoryResDto.of(counts, items.size.toLong())
    }

    fun getTop3HotItem(): List<HotItemResDto> =
        itemDomainService.getTop3HotItem().asSequence().map { HotItemResDto.from(it) }.toUnmodifiableList()
}
