package com.sluv.api.item.dto.response

import com.sluv.api.brand.dto.response.NewBrandPostResponse
import com.sluv.api.celeb.dto.response.NewCelebPostResponse
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.celeb.dto.CelebDto
import com.sluv.domain.item.dto.ItemImgDto
import com.sluv.domain.item.dto.ItemLinkDto
import com.sluv.domain.item.entity.TempItem
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class TempItemResDto(
    @field:Schema(description = "item Id")
    var id: Long? = null,
    @field:Schema(description = "item 이미지 리스트")
    var imgList: List<ItemImgDto?>? = null,
    @field:Schema(description = "celeb")
    var celeb: CelebDto? = null,
    @field:Schema(description = "발견 시간 ex)2021-11-20T09:10:20")
    var whenDiscovery: LocalDateTime? = null,
    @field:Schema(description = "발견 장소")
    var whereDiscovery: String? = null,
    @field:Schema(description = "아이템 카테고리")
    var category: ItemCategoryDto? = null,
    @field:Schema(description = "브랜드")
    var brand: Brand? = null,
    @field:Schema(description = "아이템명")
    var itemName: String? = null,
    @field:Schema(description = "가격")
    var price: Int? = null,
    @field:Schema(description = "추가정보")
    var additionalInfo: String? = null,
    @field:Schema(description = "해쉬태그 리스트")
    var hashTagList: List<ItemHashtagResponseDto?>? = null,
    @field:Schema(description = "item 링크 리스트 ")
    var linkList: List<ItemLinkDto?>? = null,
    @field:Schema(description = "추가정보를 발견한 출처")
    var infoSource: String? = null,
    @field:Schema(description = "새로운 Celeb")
    var newCeleb: NewCelebPostResponse? = null,
    @field:Schema(description = "새로운 Brand")
    var newBrand: NewBrandPostResponse? = null,
    @field:Schema(description = "최신 update 시점")
    var updatedAt: LocalDateTime? = null,
) {
    companion object {
        @JvmStatic
        fun of(
            tempItem: TempItem, imgList: List<ItemImgDto>?, linkList: List<ItemLinkDto>?,
            hashtagList: List<ItemHashtagResponseDto>?
        ): TempItemResDto {
            val response = createWithAssociations(tempItem)
            response.id = tempItem.id
            response.imgList = imgList
            response.linkList = linkList

            copyItemDescription(response, tempItem)
            response.hashTagList = hashtagList

            return response
        }

        private fun createWithAssociations(item: TempItem): TempItemResDto {
            val celeb = item.celeb?.let(CelebDto::of)
            val category = item.category?.let(ItemCategoryDto::from)
            val brand = item.brand
            val newCeleb = item.newCeleb?.let(NewCelebPostResponse::from)
            val newBrand = item.newBrand?.let(NewBrandPostResponse::from)

            val response = TempItemResDto()
            response.celeb = celeb
            response.category = category
            response.brand = brand
            response.newCeleb = newCeleb
            response.newBrand = newBrand

            return response
        }

        private fun copyItemDescription(response: TempItemResDto, item: TempItem) {
            response.itemName = item.name
            response.whenDiscovery = item.whenDiscovery
            response.whereDiscovery = item.whereDiscovery
            response.price = item.price
            response.additionalInfo = item.additionalInfo
            response.infoSource = item.infoSource
            response.updatedAt = item.updatedAt
        }
    }
}
