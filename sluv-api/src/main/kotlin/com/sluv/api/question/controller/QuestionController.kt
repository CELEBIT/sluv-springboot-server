package com.sluv.api.question.controller

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.question.dto.request.QuestionBuyPostReqDto
import com.sluv.api.question.dto.response.QuestionBuySimpleResDto
import com.sluv.api.question.dto.request.QuestionFindPostReqDto
import com.sluv.api.question.dto.response.QuestionGetDetailResDto
import com.sluv.api.question.dto.response.QuestionHomeResDto
import com.sluv.api.question.dto.request.QuestionHowaboutPostReqDto
import com.sluv.api.question.dto.response.QuestionPostResDto
import com.sluv.api.question.dto.request.QuestionRecommendPostReqDto
import com.sluv.api.question.dto.request.QuestionReportReqDto
import com.sluv.api.question.dto.request.QuestionVoteReqDto
import com.sluv.api.question.service.QuestionFeedService
import com.sluv.api.question.service.QuestionLikeService
import com.sluv.api.question.service.QuestionRankService
import com.sluv.api.question.service.QuestionReportService
import com.sluv.api.question.service.QuestionService
import com.sluv.api.question.service.QuestionVoteService
import com.sluv.api.question.service.QuestionWaitService
import com.sluv.common.annotation.CurrentUserId
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.exception.QuestionTypeNotFoundException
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
@RequestMapping("/app/question")
class QuestionController(
    private val questionService: QuestionService,
    private val questionFeedService: QuestionFeedService,
    private val questionLikeService: QuestionLikeService,
    private val questionRankService: QuestionRankService,
    private val questionReportService: QuestionReportService,
    private val questionVoteService: QuestionVoteService,
    private val questionWaitService: QuestionWaitService
) {

    @Operation(
        summary = "*찾아주세요 게시글 등록",
        description = "User 토큰 필요. 생성: id -> null. 수정: id -> 해당 Question Id"
    )
    @PostMapping("/find")
    fun postFind(@CurrentUserId userId: Long?, @RequestBody dto: QuestionFindPostReqDto):
        ResponseEntity<SuccessDataResponse<QuestionPostResDto>> {
        val response = questionService.postQuestionFind(userId, dto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*이중에뭐살까 게시글 등록",
        description = "User 토큰 필요. 생성: id -> null. 수정: id -> 해당 Question Id"
    )
    @PostMapping("/buy")
    fun postBuy(@CurrentUserId userId: Long?, @RequestBody dto: QuestionBuyPostReqDto):
        ResponseEntity<SuccessDataResponse<QuestionPostResDto>> {

        val response = questionService.postQuestionBuy(userId, dto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*이거어때 게시글 등록",
        description = "User 토큰 필요. 생성: id -> null. 수정: id -> 해당 Question Id"
    )
    @PostMapping("/how-about")
    fun postHowabout(@CurrentUserId userId: Long?, @RequestBody dto: QuestionHowaboutPostReqDto):
        ResponseEntity<SuccessDataResponse<QuestionPostResDto>> {

        val response = questionService.postQuestionHowabout(userId, dto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*추천해 줘 게시글 등록",
        description = "User 토큰 필요. 생성: id -> null. 수정: id -> 해당 Question Id"
    )
    @PostMapping("/recommend")
    fun postRecommend(@CurrentUserId userId: Long?, @RequestBody dto: QuestionRecommendPostReqDto):
        ResponseEntity<SuccessDataResponse<QuestionPostResDto>> {
        val response = questionService.postQuestionRecommend(userId, dto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "Question 게시글 삭제",
        description = "데이터를 삭제 X -> QuestionStatus 변경 (ACTIVE -> DELETE)"
    )
    @DeleteMapping("/{questionId}")
    fun deleteQuestion(@PathVariable("questionId") questionId: Long): ResponseEntity<SuccessResponse> {
        questionService.deleteQuestion(questionId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*Question 게시글 좋아요", description = "User 토큰 필요")
    @PostMapping("/{questionId}/like")
    fun postQuestionLike(@CurrentUserId userId: Long?, @PathVariable("questionId") questionId: Long):
        ResponseEntity<SuccessResponse> {
        questionLikeService.postQuestionLike(userId, questionId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(
        summary = "*Question 게시글 신고",
        description = "User 토큰 필요. 중복 신고 시 [QuestionReportDuplicate] 예외 발생"
    )
    @PostMapping("/{questionId}/report")
    fun postQuestionReport(
        @CurrentUserId userId: Long?,
        @PathVariable("questionId") questionId: Long,
        @RequestBody dto: QuestionReportReqDto
    ): ResponseEntity<SuccessResponse> {
        questionReportService.postQuestionReport(userId, questionId, dto)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*Question 게시글 상세조회", description = "User 토큰 필요")
    @GetMapping("/{questionId}")
    fun postQuestionReport(@CurrentUserId userId: Long?, @PathVariable("questionId") questionId: Long):
        ResponseEntity<SuccessDataResponse<QuestionGetDetailResDto>> {

        val response = questionService.getQuestionDetail(userId, questionId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(summary = "*QuestionBuy 게시글 투표", description = "User 토큰 필요. 좋아요 시스템과 동일.")
    @PostMapping("/{questionId}/vote")
    fun postQuestionVote(
        @CurrentUserId userId: Long?,
        @PathVariable("questionId") questionId: Long,
        @RequestBody dto: QuestionVoteReqDto
    ): ResponseEntity<SuccessResponse> {
        questionVoteService.postQuestionVote(userId, questionId, dto)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(
        summary = "*Question 기다리고 있어요",
        description = "qType에 따라 Question 타입 변경. questionId는 현재 Question은 제외하고 조회하기 위함."
    )
    @GetMapping("/wait")
    fun getWaitQuestionBuy(
        @CurrentUserId userId: Long?,
        @RequestParam("questionId") questionId: Long,
        @RequestParam("qType") qType: String
    ): ResponseEntity<SuccessDataResponse<List<QuestionSimpleResDto>?>> {
        val result = when (qType) {
            "Buy" -> questionWaitService.getWaitQuestionBuy(userId, questionId)
            "Find" -> questionWaitService.getWaitQuestionFind(userId, questionId)
            "How" -> questionWaitService.getWaitQuestionHowabout(userId, questionId)
            "Recommend" -> questionWaitService.getWaitQuestionRecommend(userId, questionId)
            else -> throw QuestionTypeNotFoundException()
        }

        return ResponseEntity.ok().body(SuccessDataResponse.from(result))
    }

    @Operation(
        summary = "Question 커뮤니티 게시글 종합 검색",
        description = "Pagination 적용. 최신순으로 조회"
    )
    @GetMapping("/total")
    fun getTotalQuestions(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<QuestionSimpleResDto>?>> {
        val response = questionFeedService.getTotalQuestions(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "QuestionFind 커뮤니티 게시글 검색",
        description = "Pagination 적용. Ordering: 최신순으로 조회. Filtering: celebId.\n isNewCeleb이 null일 경우 정식 셀럽으로 간주"
    )
    @GetMapping("/find")
    fun getFindQuestions(
        @CurrentUserId userId: Long?, @RequestParam("celebId") celebId: Long?,
        @RequestParam("isNewCeleb") isNewCeleb: Boolean?, pageable: Pageable?
    ): ResponseEntity<SuccessDataResponse<PaginationResponse<QuestionSimpleResDto>?>> {

        val response = questionFeedService.getFindQuestions(
            userId, celebId,
            isNewCeleb, pageable
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "QuestionBuy 커뮤니티 게시글 검색", description = "- Pagination 적용\n- Filtering: 전체, 진행중, 마감임박, 종료\n=Ordering=\n\n     * 전체 → 최신순\n\n     * 진행 중 → 최신순\n\n     * 종료 임박 → 종료 임박 순\n\n     * 종료 → 최신순\n\n"
    )
    @GetMapping("/buy")
    fun getBuyQuestions(
        @CurrentUserId userId: Long?, @RequestParam("voteStatus") voteStatus: String?,
        pageable: Pageable?
    ): ResponseEntity<SuccessDataResponse<PaginationResponse<QuestionBuySimpleResDto>?>> {
        val response = questionFeedService.getBuyQuestions(
            userId,
            voteStatus, pageable
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "QuestionHowabout 커뮤니티 게시글 검색",
        description = "Pagination 적용. Ordering 최신순"
    )
    @GetMapping("/howabout")
    fun getHowaboutQuestions(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<QuestionSimpleResDto>?>> {
        val response = questionFeedService.getHowaboutQuestions(
            userId, pageable
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "QuestionRecommend 커뮤니티 게시글 검색",
        description = "Pagination 적용. Ordering 최신순. Filtering 전체, 특정해시태그"
    )
    @GetMapping("/recommend")
    fun getRecommendQuestions(@CurrentUserId userId: Long?, @RequestParam hashtag: String?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<QuestionSimpleResDto>?>> {
        val response = questionFeedService.getRecommendQuestions(
            userId, hashtag, pageable
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "일간 핫 커뮤니티 게시글 검색",
        description = " 10개 조회. Ordering 인기순(조회수 + 좋아요 수 + 댓글 수). 매일 00시 00분 00초를 기준으로 업데이트"
    )
    @GetMapping("/dailyhot")
    fun getDailyHotQuestions(@CurrentUserId userId: Long?):
        ResponseEntity<SuccessDataResponse<List<QuestionHomeResDto>?>> {
        val response = questionRankService.getDailyHotQuestions(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "주간 핫 커뮤니티 게시글 검색",
        description = "Pagination 적용. Ordering 조회수 + 좋아요 수 + 댓글 수. Filtering 현재를 기점으로 일주일간 작성된 글"
    )
    @GetMapping("/weeklyhot")
    fun getWeeklyHotQuestions(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<QuestionSimpleResDto>?>> {
        val response = questionRankService.getWeeklyHotQuestions(
            userId, pageable
        )
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }
}
