package com.sluv.api.item.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.item.dto.response.ItemDetailFixData
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.infra.cache.CacheService
import java.util.function.Consumer
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ItemCacheService(
    private val itemDomainService: ItemDomainService,
    private val cacheService: CacheService<ItemDetailFixData>
) {

    private val ITEM_KEY_PREFIX = "item:"

    @Transactional
    @Async(value = "asyncThreadPoolExecutor")
    fun deleteAllItemCacheByUserId(userId: Long?) {

        val userItemIds = itemDomainService.findAllByUserId(userId).asSequence()
            .map { obj: Item -> obj.id }
            .toUnmodifiableList()

        userItemIds.forEach(Consumer { userItemId: Long -> cacheService.deleteByKey(ITEM_KEY_PREFIX + userItemId) })
    }

}
