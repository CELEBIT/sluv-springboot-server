package com.sluv.admin.item.dto.response

import com.fasterxml.jackson.annotation.JsonProperty
import com.sluv.domain.common.enums.ReportStatus
import com.sluv.domain.item.entity.ItemReport
import com.sluv.domain.item.enums.ItemReportReason
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class ItemReportDetailDto(
    val reporterId: Long? = null,
    val reporterNickname: String? = null,
    val reportedId: Long? = null,
    val reportedNickname: String? = null,
    val reportId: Long? = null,
    @field:Schema(description = "아이템 신고 이유(enums)")
    val reportReason: ItemReportReason? = null,
    @field:Schema(description = "신고 상세 내용")
    val content: String? = null,
    @field:Schema(description = "신고 접수 상태")
    val reportStatus: ReportStatus? = null,
    @field:Schema(description = "item 이미지 리스트")
    val imgList: List<ItemImgResDto?>? = null,
    @field:Schema(description = "item 링크 리스트")
    val linkList: List<ItemLinkResDto?>? = null,
    val celeb: CelebSearchResDto? = null,
    val brand: BrandSearchResDto? = null,
    val category: ItemCategoryDto? = null,
    @field:Schema(description = "추가정보")
    @get:JsonProperty("additional_info")
    val additionalInfo: String? = null,
    val color: String? = null,
    val name: String? = null,
    val price: Int? = null,
    @field:Schema(description = "발견 시간 ex)2021-11-20T09:10:20")
    val whenDiscovery: LocalDateTime? = null,
    @field:Schema(description = "발견 장소")
    val whereDiscovery: String? = null,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
) {
    companion object {
        fun of(itemReport: ItemReport, imgList: List<ItemImgResDto?>?, linkList: List<ItemLinkResDto?>?):
            ItemReportDetailDto {
            val response = reportFields(itemReport, imgList, linkList)
            return response.copy(
                celeb = CelebSearchResDto.from(itemReport.item.celeb),
                brand = BrandSearchResDto.from(itemReport.item.brand),
                category = ItemCategoryDto.from(itemReport.item.category),
                additionalInfo = itemReport.item.additionalInfo,
                color = itemReport.item.color,
                name = itemReport.item.name,
                price = itemReport.item.price,
                whenDiscovery = itemReport.item.whenDiscovery,
                whereDiscovery = itemReport.item.whereDiscovery,
                createdAt = itemReport.item.createdAt,
                updatedAt = itemReport.item.updatedAt,
            )
        }

        private fun reportFields(
            itemReport: ItemReport,
            imgList: List<ItemImgResDto?>?,
            linkList: List<ItemLinkResDto?>?,
        ): ItemReportDetailDto = ItemReportDetailDto(
            reporterId = itemReport.reporter.id,
            reporterNickname = itemReport.reporter.nickname,
            reportedId = itemReport.item.user.id,
            reportedNickname = itemReport.item.user.nickname,
            reportId = itemReport.id,
            reportReason = itemReport.itemReportReason,
            content = itemReport.content,
            reportStatus = itemReport.reportStatus,
            imgList = imgList,
            linkList = linkList,
        )
    }
}
