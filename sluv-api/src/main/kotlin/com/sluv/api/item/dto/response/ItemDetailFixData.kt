package com.sluv.api.item.dto.response

import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.brand.dto.response.NewBrandPostResponse
import com.sluv.api.celeb.dto.response.CelebSearchResponse
import com.sluv.api.celeb.dto.response.NewCelebPostResponse
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.item.dto.ItemImgDto
import com.sluv.domain.item.dto.ItemLinkDto
import com.sluv.domain.item.entity.Item
import com.sluv.domain.user.dto.UserInfoDto
import java.io.Serializable
import java.time.LocalDateTime

data class ItemDetailFixData(
    var imgList: List<ItemImgDto?>? = null,
    var celeb: CelebSearchResponse? = null,
    var newCeleb: NewCelebPostResponse? = null,
    var category: ItemCategoryDto? = null,
    var itemName: String? = null,
    var brand: BrandSearchResponse? = null,
    var newBrand: NewBrandPostResponse? = null,
    var linkList: List<ItemLinkDto?>? = null,
    var writer: UserInfoDto? = null,
    var whenDiscovery: LocalDateTime? = null,
    var whereDiscovery: String? = null,
    var price: Int? = null,
    var additionalInfo: String? = null,
    var hashTagList: List<ItemHashtagResponseDto?>? = null,
    var infoSource: String? = null,
    var color: String? = null,
) : Serializable {
    companion object {
        private const val serialVersionUID: Long = -5062282089743232548L

        @JvmStatic
        fun of(
            item: Item, celeb: CelebSearchResponse?, newCeleb: NewCeleb?,
            brand: BrandSearchResponse?, newBrand: NewBrand?, itemCategory: ItemCategoryDto?,
            writerInfo: UserInfoDto?, imgList: List<ItemImgDto>?, linkList: List<ItemLinkDto>?,
            hashtagList: List<ItemHashtagResponseDto>?
        ): ItemDetailFixData {
            val newCelebResponse = newCeleb?.let(NewCelebPostResponse::from)
            val newBrandResponse = newBrand?.let(NewBrandPostResponse::from)
            val response = ItemDetailFixData()
            response.imgList = imgList
            copyClassification(response, celeb, newCelebResponse, brand, newBrandResponse, itemCategory)

            response.linkList = linkList
            response.writer = writerInfo
            copyItemDetails(response, item)
            response.hashTagList = hashtagList

            return response
        }

        private fun copyClassification(
            response: ItemDetailFixData, celeb: CelebSearchResponse?, newCeleb: NewCelebPostResponse?,
            brand: BrandSearchResponse?, newBrand: NewBrandPostResponse?, category: ItemCategoryDto?
        ) {
            response.celeb = celeb
            response.newCeleb = newCeleb
            response.category = category
            response.brand = brand
            response.newBrand = newBrand
        }

        private fun copyItemDetails(response: ItemDetailFixData, item: Item) {
            response.itemName = item.name
            response.whenDiscovery = item.whenDiscovery
            response.whereDiscovery = item.whereDiscovery
            response.price = item.price
            response.additionalInfo = item.additionalInfo
            response.infoSource = item.infoSource
            response.color = item.color
        }
    }
}
