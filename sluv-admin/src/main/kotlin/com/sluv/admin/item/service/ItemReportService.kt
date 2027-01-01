package com.sluv.admin.item.service

import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.admin.common.response.PaginationResponse
import com.sluv.admin.common.service.ReportProcessingService
import com.sluv.admin.item.dto.response.ItemImgResDto
import com.sluv.admin.item.dto.response.ItemLinkResDto
import com.sluv.admin.item.dto.response.ItemReportDetailDto
import com.sluv.admin.item.dto.response.ItemReportInfoDto
import com.sluv.admin.item.dto.response.UpdateItemReportResDto
import com.sluv.domain.common.enums.ReportStatus
import com.sluv.domain.item.enums.ItemStatus
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.item.service.ItemLinkDomainService
import com.sluv.domain.item.service.ItemReportDomainService
import com.sluv.domain.user.exception.InvalidReportStatusException
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ItemReportService(
    private val itemDomainService: ItemReportDomainService,
    private val itemImgDomainService: ItemImgDomainService,
    private val itemLinkDomainService: ItemLinkDomainService,
    private val reportProcessingService: ReportProcessingService
) {
    @Transactional(readOnly = true)
    fun getAllItemReport(pageable: Pageable, reportStatus: ReportStatus?): PaginationResponse<ItemReportInfoDto> {
        val itemReportPage = itemDomainService.getAllItemReport(pageable, reportStatus)
        val content = itemReportPage.content.asSequence()
        .map { ItemReportInfoDto.from(it) }
        .toUnmodifiableList()
        return PaginationResponse.of(itemReportPage, content)
    }

    @Transactional(readOnly = true)
    fun getItemReportDetail(itemReportId: Long?): ItemReportDetailDto {
        val itemReport = itemDomainService.getItemReportDetail(itemReportId)
        val imgList = itemImgDomainService.findAllByItemId(itemReport.item.id)
        .asSequence()
        .map { ItemImgResDto.from(it) }
        .toUnmodifiableList()
        
        val linkList = itemLinkDomainService.findAllByItemId(itemReport.item.id)
        .asSequence()
        .map { ItemLinkResDto.from(it) }
        .toUnmodifiableList()
        
        return ItemReportDetailDto.of(itemReport, imgList, linkList)
    }

    @Transactional
    fun updateItemReportStatus(itemReportId: Long?, reportStatus: ReportStatus?): UpdateItemReportResDto {
        if (reportStatus == ReportStatus.WAITING) {
        throw InvalidReportStatusException()
        }
        
        val itemReport = itemDomainService.findById(itemReportId)
        
        if (itemReport.reportStatus != ReportStatus.WAITING) {
        throw InvalidReportStatusException()
        }
        
        val reportedUser = itemReport.item.user
        val reporterUser = itemReport.reporter
        
        itemReport.changeItemReportStatus(reportStatus)
        
        if (reportStatus == ReportStatus.COMPLETE) {
        itemReport.item.changeItemStatus(ItemStatus.BLOCKED)
        }
        reportProcessingService.processReport(reportedUser, reporterUser, itemReport.content, reportStatus)
        
        return UpdateItemReportResDto.from(itemReport.reportStatus)
    }
}
