package com.sluv.api.item.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.item.dto.response.ItemCategoryChildResponseDto
import com.sluv.api.item.dto.response.ItemCategoryParentResponseDto
import com.sluv.domain.item.entity.ItemCategory
import com.sluv.domain.item.service.ItemCategoryDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ItemCategoryService(
    private val itemCategoryDomainService: ItemCategoryDomainService
) {

    @Transactional(readOnly = true)
    fun getItemCategory(): List<ItemCategoryParentResponseDto> {

        val childList = itemCategoryDomainService.findAllByParentNotNull()

        return itemCategoryDomainService.findAllByParentNull()
            .asSequence().map { parent: ItemCategory ->
                val childDtoList = childList.asSequence()
                    .filter { child: ItemCategory -> child.parent.id == parent.id }
                    .map { itemCategory: ItemCategory ->
                        ItemCategoryChildResponseDto.from(
                            itemCategory
                        )
                    }.toUnmodifiableList()

                ItemCategoryParentResponseDto.of(parent, childDtoList)
            }.toUnmodifiableList()
    }

}
