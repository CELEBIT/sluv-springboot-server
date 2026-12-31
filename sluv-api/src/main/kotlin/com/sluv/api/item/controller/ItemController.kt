package com.sluv.api.item.controller

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.item.dto.response.ItemDetailResDto
import com.sluv.api.item.dto.request.ItemPostReqDto
import com.sluv.api.item.dto.response.ItemPostResDto
import com.sluv.api.item.service.ItemService
import com.sluv.common.annotation.CurrentUserId
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.exception.StandardNotFoundException
import com.sluv.domain.search.dto.SearchFilterReqDto
import io.swagger.v3.oas.annotations.Operation
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/item")
class ItemController(
    private val itemService: ItemService
) {

    /**
     * 아이템 상세조회
     */
    @Operation(summary = "*특정 아이템 게시글 상세조회", description = "User 토큰 필요")
    @GetMapping("/{itemId}")
    fun getItemDetail(@CurrentUserId userId: Long?, @PathVariable("itemId") itemId: Long):
        ResponseEntity<SuccessDataResponse<ItemDetailResDto>> {
        val response = itemService.getItemDetail(userId, itemId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    /**
     * 같은 셀럽 아이템 리스트 -> 10개 같은 브랜드 아이템 리스트 -> 10개
     */
    @Operation(summary = "*같은 셀럽 아이템 리스트 조회", description = "User 토큰 필요")
    @GetMapping("/sameCelebItem")
    fun getSameCelebItem(@CurrentUserId userId: Long?, @RequestParam("itemId") itemId: Long):
        ResponseEntity<SuccessDataResponse<List<ItemSimpleDto>?>> {
        val response = itemService.getSameCelebItems(userId, itemId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    /**
     * 같은 브랜드의 아이템 -> 브랜드를 기준으로 최신 아이템 검색 -> 10개
     */
    @Operation(summary = "*같은 브랜드의 아이템 리스트 조회", description = "User 토큰 필요")
    @GetMapping("/sameBrandItem")
    fun getSameBrandItem(@CurrentUserId userId: Long?, @RequestParam("itemId") itemId: Long):
        ResponseEntity<SuccessDataResponse<List<ItemSimpleDto>?>> {
        val response = itemService.getSameBrandItem(userId, itemId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    /**
     * 함께 스크랩한 아이템 -> 10개
     */
    @Operation(summary = "*함께 스크랩한 아이템 리스트 조회", description = "User 토큰 필요")
    @GetMapping("/togetherScrap")
    fun getTogetherScrapItem(@CurrentUserId userId: Long?, @RequestParam("itemId") itemId: Long):
        ResponseEntity<SuccessDataResponse<List<ItemSimpleDto>?>> {
        val response = itemService.getTogetherScrapItem(userId, itemId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*최근 본 아이템 조회",
        description = "User 토큰 필요. Pagination 적용. 최근 본 순서로 정렬."
    )
    @GetMapping("/recent")
    fun getRecentItem(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>?>> {
        val response = itemService.getRecentItem(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*찜한 아이템 조회",
        description = "User 토큰 필요. Pagination 적용. 스크랩한 최신순으로 정렬."
    )
    @GetMapping("/scrap")
    fun getScrapItem(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>?>> {
        val response = itemService.getScrapItem(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*아이템 등록 및 수정", description = "User 토큰 필요")
    @PostMapping("")
    fun postItem(@CurrentUserId userId: Long?, @RequestBody reqDto: ItemPostReqDto):
        ResponseEntity<SuccessDataResponse<ItemPostResDto>> {
        val response = itemService.postItem(userId, reqDto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "아이템 게시글 좋아요", description = "User 토큰 필요")
    @PostMapping("/{itemId}/like")
    fun postItemLike(@CurrentUserId userId: Long?, @PathVariable("itemId") itemId: Long):
        ResponseEntity<SuccessResponse> {
        itemService.postItemLike(userId, itemId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "아이템 게시글 삭제")
    @DeleteMapping("/{itemId}")
    fun deleteItem(@PathVariable("itemId") itemId: Long): ResponseEntity<SuccessResponse> {
        itemService.deleteItem(itemId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    /* 홈페이지 기능 */
    /**
     * 초반: 좋아요 수, 스크랩 수, 조회수를 모두 합산하여 높은 순서 + 착용 최신순으로 정렬 후반: 유저별 검색기록, 관심셀럽을 기준으로 조회
     */
    @Operation(summary = "*유저별 추천 인기 아이템 조회", description = "User 토큰 필요. Pagination 적용.")
    @GetMapping("/recommend")
    fun getRecommendItem(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>?>> {
        val response = itemService.getRecommendItem(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*핫한 셀럽들이 선택한 여름나기 아이템 조회",
        description = "User 토큰 필요. Pagination 적용. Ordering -> 최신순, 인기순, 저가순, 고가순. Filtering -> Price, Color."
    )
    @GetMapping("/summer")
    fun getSummerItem(@CurrentUserId userId: Long?, pageable: Pageable, dto: SearchFilterReqDto?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>?>> {
        val response = itemService.getSummerItem(userId, pageable, dto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*지금 당장 구매가능한 아이템 조회",
        description = "User 토큰 필요. Pagination 적용. Filtering -> Category, Price, Color"
    )
    @GetMapping("/nowBuy")
    fun getNowBuyItem(@CurrentUserId userId: Long?, pageable: Pageable, dto: SearchFilterReqDto?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>?>> {
        val response = itemService.getNowBuyItem(userId, pageable, dto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*실시간 뉴 아이템 조회",
        description = "WhenDiscovery 기준 아이템 조회. User 토큰 필요. Pagination 적용."
    )
    @GetMapping("/new")
    fun getNewItem(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>?>> {
        val response = itemService.getNewItem(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*주목해야할 럭셔리 무드 아이템 조회",
        description = "User 토큰 필요. Pagination 적용."
    )
    @GetMapping("/luxury")
    fun getLuxuryItem(@CurrentUserId userId: Long?, pageable: Pageable, dto: SearchFilterReqDto?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>?>> {
        val response = itemService.getLuxuryItem(userId, pageable, dto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*가성비 좋은 선물 아이템 조회", description = "User 토큰 필요. Pagination 적용.")
    @GetMapping("/efficient")
    fun getEfficientItem(@CurrentUserId userId: Long?, pageable: Pageable, filterReqDto: SearchFilterReqDto?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>?>> {
        val response = itemService.getEfficientItem(userId, pageable, filterReqDto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Deprecated("")
    @Operation(summary = "*일간/주간 HOT 아이템 조회", description = "User 토큰 필요. 정적으로 21개 조회.")
    @GetMapping("/hotItem")
    fun getHotItem(@CurrentUserId userId: Long?, @RequestParam("standard") standard: String):
        ResponseEntity<SuccessDataResponse<List<ItemSimpleDto>?>> {
        val result: List<ItemSimpleDto>?
        when {
            standard == "주간" -> {
                result = itemService.getWeekHotItem(userId)
            }

            standard == "일간" -> {
                result = itemService.getDayHotItem(userId)
            }

            else -> {
                throw StandardNotFoundException()
            }
        }

        return ResponseEntity.ok().body(SuccessDataResponse.from(result))
    }

    /**
     * 셀럽 변경은 백오피스 개발시 다시 적용 예정
     */
    @Operation(
        summary = "*요즘 Hot Celeb의 아이템 조회",
        description = "User 토큰 필요. Pagination 적용. Filtering 적용. Ordering 적용."
    )
    @GetMapping("/hotCeleb")
    fun getHotCelebItem(@CurrentUserId userId: Long?, pageable: Pageable, dto: SearchFilterReqDto?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>?>> {
        val response = itemService.getHotCelebItem(userId, pageable, dto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    /**
     * 현재 실시간 -> 24시간 기준 추가 예정 10개가 안되면 최신순으로 랜덤으로 채우기
     */
    @Operation(
        summary = "*큐레이션 아이템 조회",
        description = "오늘 올라온 관심 셀럽의 아이템을 인기 순으로 검색. User 토큰 필요. 정적으로 10개."
    )
    @GetMapping("/curation")
    fun getCurationItem(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<List<ItemSimpleDto>?>> {
        val response = itemService.getCurationItem(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    /**
     * 전체 아이템 중 랜덤으로 4개 조회, 홈 회면 접속 할 때마다 리프레쉬
     */
    @Operation(summary = "*이 아이템은 어때요 아이템 조회", description = "User 토큰 필요.")
    @GetMapping("/howabout")
    fun getHowAboutItem(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<List<ItemSimpleDto>?>> {
        val response = itemService.getHowAboutItem(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*트랜드 셀럽의 아이템", description = "홈 화면 직접 선정한 셀럽의 아이템 조회")
    @GetMapping("/trend")
    fun getTrendItems(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<List<ItemSimpleDto>?>> {
        val response = itemService.getTrendItems(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

}
