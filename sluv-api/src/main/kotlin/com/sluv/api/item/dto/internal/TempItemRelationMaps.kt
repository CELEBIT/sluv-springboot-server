package com.sluv.api.item.dto.internal

import com.sluv.domain.item.dto.ItemImgDto
import com.sluv.domain.item.dto.ItemLinkDto
import com.sluv.domain.item.entity.hashtag.Hashtag

internal data class TempItemRelationMaps(
    val images: Map<Long, List<ItemImgDto>>,
    val links: Map<Long, List<ItemLinkDto>>,
    val hashtags: Map<Long, List<Hashtag?>>
)
