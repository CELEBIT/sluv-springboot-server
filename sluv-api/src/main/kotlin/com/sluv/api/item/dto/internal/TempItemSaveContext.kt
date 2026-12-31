package com.sluv.api.item.dto.internal

import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.item.dto.TempItemSaveDto
import com.sluv.domain.item.entity.ItemCategory
import com.sluv.domain.item.entity.TempItem
import com.sluv.domain.user.entity.User

internal data class TempItemSaveContext(
    val user: User,
    val celeb: Celeb?,
    val newCeleb: NewCeleb?,
    val category: ItemCategory?,
    val brand: Brand?,
    val newBrand: NewBrand?,
    val previous: TempItem?,
    val data: TempItemSaveDto
)
