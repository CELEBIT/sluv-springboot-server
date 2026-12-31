package com.sluv.api.item.dto.response

import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.brand.dto.response.NewBrandPostResponse
import com.sluv.api.celeb.dto.response.CelebSearchResponse
import com.sluv.api.celeb.dto.response.NewCelebPostResponse
import com.sluv.domain.item.dto.ItemImgDto
import com.sluv.domain.item.dto.ItemLinkDto
import com.sluv.domain.item.entity.Item
import com.sluv.domain.user.dto.UserInfoDto
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class ItemDetailResDto(
    @field:Schema(description = "item 이미지 리스트")
    var imgList: List<ItemImgDto?>? = null,
    @field:Schema(description = "celeb")
    var celeb: CelebSearchResponse? = null,
    @field:Schema(description = "새로운 Celeb")
    var newCeleb: NewCelebPostResponse? = null,
    @field:Schema(description = "아이템 카테고리")
    var category: ItemCategoryDto? = null,
    @field:Schema(description = "아이템명")
    var itemName: String? = null,
    @field:Schema(description = "브랜드")
    var brand: BrandSearchResponse? = null,
    @field:Schema(description = "새로운 Brand")
    var newBrand: NewBrandPostResponse? = null,
    @field:Schema(description = "좋아요 수")
    var likeNum: Int? = null,
    @field:Schema(description = "좋아요 여부")
    var likeStatus: Boolean? = null,
    @field:Schema(description = "스크랩 수")
    var scrapNum: Int? = null,
    @field:Schema(description = "스크랩 여부")
    var scrapStatus: Boolean? = null,
    @field:Schema(description = "조회수")
    var viewNum: Long? = null,
    @field:Schema(description = "item 링크 리스트")
    var linkList: List<ItemLinkDto?>? = null,
    @field:Schema(description = "게시글 작성자")
    var writer: UserInfoDto? = null,
    @field:Schema(description = "발견 시간 ex)2021-11-20T09:10:20")
    var whenDiscovery: LocalDateTime? = null,
    @field:Size(max = 100)
    @field:Schema(description = "발견 장소")
    var whereDiscovery: String? = null,
    @field:Schema(description = "가격")
    var price: Int? = null,
    @field:Schema(description = "추가정보")
    var additionalInfo: String? = null,
    @field:Schema(description = "해쉬태그 리스트")
    var hashTagList: List<ItemHashtagResponseDto?>? = null,
    @field:Schema(description = "추가정보를 발견한 출처")
    var infoSource: String? = null,
    @field:Schema(description = "색")
    var color: String? = null,
    @field:Schema(description = "팔로우 여부")
    var followStatus: Boolean? = null,
    @field:Schema(description = "현재 유저가 작성한 글인지 판단")
    var hasMine: Boolean? = null,
) {
    companion object {
        @JvmStatic
        fun of(
            item: Item, celeb: CelebSearchResponse?, newCeleb: NewCelebPostResponse?,
            brand: BrandSearchResponse?, newBrand: NewBrandPostResponse?, itemCategory: ItemCategoryDto?,
            likeNum: Int?, likeStatus: Boolean?, scrapNum: Int?, scrapStatus: Boolean?, viewNum: Long?,
            writerInfo: UserInfoDto?, followStatus: Boolean?, hasMine: Boolean?, imgList: List<ItemImgDto?>?,
            linkList: List<ItemLinkDto?>?, hashtagList: List<ItemHashtagResponseDto?>?
        ): ItemDetailResDto {
            val response = ItemDetailResDto()
            response.imgList = imgList
            copyClassification(response, celeb, newCeleb, brand, newBrand, itemCategory)
            copyCounters(response, likeNum, likeStatus, scrapNum, scrapStatus, viewNum)

            response.linkList = linkList
            response.writer = writerInfo
            copyItemDetails(response, item)
            response.hashTagList = hashtagList
            response.followStatus = followStatus
            response.hasMine = hasMine

            return response
        }

        private fun copyClassification(
            response: ItemDetailResDto, celeb: CelebSearchResponse?, newCeleb: NewCelebPostResponse?,
            brand: BrandSearchResponse?, newBrand: NewBrandPostResponse?, category: ItemCategoryDto?
        ) {
            response.celeb = celeb
            response.newCeleb = newCeleb
            response.category = category
            response.brand = brand
            response.newBrand = newBrand
        }

        private fun copyCounters(
            response: ItemDetailResDto, likeNum: Int?, likeStatus: Boolean?,
            scrapNum: Int?, scrapStatus: Boolean?, viewNum: Long?
        ) {
            response.likeNum = likeNum
            response.likeStatus = likeStatus
            response.scrapNum = scrapNum
            response.scrapStatus = scrapStatus
            response.viewNum = viewNum
        }

        private fun copyItemDetails(response: ItemDetailResDto, item: Item) {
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
