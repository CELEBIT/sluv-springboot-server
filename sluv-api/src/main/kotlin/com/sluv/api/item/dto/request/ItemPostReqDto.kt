package com.sluv.api.item.dto.request

import com.sluv.domain.item.dto.ItemImgDto
import com.sluv.domain.item.dto.ItemLinkDto
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class ItemPostReqDto(
    @field:Schema(description = "Item id(PK)")
    var id: Long? = null,
    @field:Schema(description = "item 이미지 리스트")
    var imgList: List<ItemImgDto?>? = null,
    @field:Schema(description = "celebId")
    var celebId: Long? = null,
    @field:Schema(description = "발견 시간 ex)2021-11-20T09:10:20")
    var whenDiscovery: LocalDateTime? = null,
    @field:Size(max = 100)
    @field:Schema(description = "발견 장소")
    var whereDiscovery: String? = null,
    @field:NotNull
    @field:Schema(description = "아이템 카테고리 Id")
    var categoryId: Long? = null,
    @field:Schema(description = "브랜드 Id")
    var brandId: Long? = null,
    @field:NotNull
    @field:Size(max = 100)
    @field:Schema(description = "아이템명")
    var itemName: String? = null,
    @field:Schema(description = "가격")
    var price: Int? = null,
    @field:Size(max = 45)
    @field:Schema(description = "색")
    var color: String? = null,
    @field:Schema(description = "추가정보")
    var additionalInfo: String? = null,
    @field:Schema(description = "해쉬태그 Id 리스트")
    var hashTagIdList: List<Long?>? = null,
    @field:Schema(description = "item 링크 리스트")
    var linkList: List<ItemLinkDto?>? = null,
    @field:Schema(description = "추가정보를 발견한 출처")
    var infoSource: String? = null,
    @field:Schema(description = "새로운 Celeb Id")
    var newCelebId: Long? = null,
    @field:Schema(description = "새로운 Brand Id")
    var newBrandId: Long? = null,
)
