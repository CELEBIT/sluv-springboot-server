package com.sluv.api.fixture

import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.ItemCategory
import com.sluv.domain.item.enums.ItemStatus.ACTIVE
import com.sluv.domain.user.entity.User
import java.time.LocalDateTime

object ItemFixture {
    @JvmStatic
    fun 기본_아이템_생성(
        user: User?, celeb: Celeb?, newCeleb: NewCeleb?,
        itemCategory: ItemCategory?, brand: Brand?, newBrand: NewBrand?,
        name: String?, discoveredAt: LocalDateTime?, where: String?,
        additionalInfo: String?, infoSource: String?
    ): Item {
        val builder = Item.builder().user(user).celeb(celeb).newCeleb(newCeleb)
            .category(itemCategory).brand(brand).newBrand(newBrand)

        return builder.name(name).whenDiscovery(discoveredAt).whereDiscovery(where)
            .price(0).color(null).additionalInfo(additionalInfo).infoSource(infoSource)
            .itemStatus(ACTIVE).build()
    }

    @JvmStatic
    fun 아이템_카테고리_생성(name: String?, parent: ItemCategory?): ItemCategory {
        return ItemCategory.builder().name(name).parent(parent).build()
    }
}
