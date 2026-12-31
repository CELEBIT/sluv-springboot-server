package com.sluv.api.item.helper

import com.sluv.api.comment.dto.response.CommentItemResponse
import com.sluv.api.item.dto.request.ItemPostReqDto
import com.sluv.api.item.dto.request.TempItemPostReqDto
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.repository.ClosetRepository
import com.sluv.domain.comment.entity.CommentItem
import com.sluv.domain.item.dto.ItemSaveDto
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.dto.TempItemSaveDto
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.repository.ItemImgRepository
import com.sluv.domain.item.repository.ItemRepository
import com.sluv.domain.item.repository.ItemScrapRepository
import com.sluv.domain.user.entity.User
import org.springframework.stereotype.Component

@Component
class ItemHelper(
    private val itemImgRepository: ItemImgRepository,
    private val itemScrapRepository: ItemScrapRepository,
    private val closetRepository: ClosetRepository,
    private val itemRepository: ItemRepository
) {

    fun convertItemToSimpleResDto(item: Item, user: User): ItemSimpleDto {
        val closetList = closetRepository.findAllByUserId(user.id)
        //        itemRepository.getItemSimpleResDto(user, )
        return ItemSimpleDto.of(
            item, itemImgRepository.findMainImg(item.id),
            itemScrapRepository.getItemScrapStatus(item, closetList)
        )
    }

    /**
     * CommentItem -> CommentItemResDto 변경하는 메소드
     *
     * @param commentItem
     * @return CommentItemResDto
     */
    fun getCommentItemResDto(commentItem: CommentItem, user: User?): CommentItemResponse? {
        val mainImg = itemImgRepository.findMainImg(commentItem.item.id)
        var closetList: List<Closet> = mutableListOf()
        if (user != null) {
            closetList = closetRepository.findAllByUserId(user.id)
        }
        val itemScrapStatus = itemScrapRepository.getItemScrapStatus(commentItem.item, closetList)

        return CommentItemResponse.of(commentItem, mainImg, itemScrapStatus)
    }

    fun convertItemPostReqDtoToItemSaveDto(dto: ItemPostReqDto): ItemSaveDto? {
        return ItemSaveDto.builder()
            .itemName(dto.itemName)
            .additionalInfo(dto.additionalInfo)
            .infoSource(dto.infoSource)
            .price(dto.price)
            .whenDiscovery(dto.whenDiscovery)
            .whereDiscovery(dto.whereDiscovery)
            .build()
    }

    fun convertTempItemPostReqDtoToTempItemSaveDto(dto: TempItemPostReqDto): TempItemSaveDto? {
        return TempItemSaveDto.builder()
            .itemName(dto.itemName)
            .additionalInfo(dto.additionalInfo)
            .infoSource(dto.infoSource)
            .price(dto.price)
            .whenDiscovery(dto.whenDiscovery)
            .whereDiscovery(dto.whereDiscovery)
            .build()
    }

}
