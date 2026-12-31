package com.sluv.api.search.dto.response

import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.celeb.dto.response.CelebSearchResponse
import com.sluv.api.item.dto.response.ItemKeywordSearchResDto
import io.swagger.v3.oas.annotations.media.Schema

data class SearchKeywordTotalResDto(
    @field:Schema(description = "조회된 Celeb 리스트")
    var celebList: List<CelebSearchResponse?>? = null,
    @field:Schema(description = "조회된 Brand 리스트")
    var brandList: List<BrandSearchResponse?>? = null,
    @field:Schema(description = "조회된 Item 리스트")
    var itemList: List<ItemKeywordSearchResDto?>? = null,
) {
    companion object {
        @JvmStatic
        fun of(celebList: List<CelebSearchResponse?>?, brandList: List<BrandSearchResponse?>?, itemList: List<ItemKeywordSearchResDto?>?): SearchKeywordTotalResDto {
            return SearchKeywordTotalResDto(celebList, brandList, itemList)
        }
    }
}
