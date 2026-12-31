package com.sluv.api.question.service

import com.sluv.api.celeb.dto.response.CelebChipResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.moderation.service.QuestionModerationService
import com.sluv.api.moderation.service.QuestionModerationStatusService
import com.sluv.api.question.dto.internal.QuestionDetailContext
import com.sluv.api.question.dto.request.QuestionBuyPostReqDto
import com.sluv.api.question.dto.request.QuestionFindPostReqDto
import com.sluv.api.question.dto.request.QuestionHowaboutPostReqDto
import com.sluv.api.question.dto.request.QuestionRecommendPostReqDto
import com.sluv.api.question.dto.response.QuestionDetailTypeData
import com.sluv.api.question.dto.response.QuestionGetDetailResDto
import com.sluv.api.question.dto.response.QuestionPostResDto
import com.sluv.api.question.dto.response.QuestionVoteDataDto
import com.sluv.api.question.helper.QuestionImageManager
import com.sluv.api.question.helper.QuestionItemManager
import com.sluv.api.question.service.QuestionService
import com.sluv.api.question.service.QuestionVoteService
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionRecommend
import com.sluv.domain.question.entity.QuestionRecommendCategory
import com.sluv.domain.question.entity.QuestionVote
import com.sluv.domain.question.enums.QuestionStatus
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.question.service.QuestionLikeDomainService
import com.sluv.domain.question.service.QuestionRecommendCategoryDomainService
import com.sluv.domain.question.service.QuestionVoteDomainService
import com.sluv.domain.question.service.RecentQuestionDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.UserDomainService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class QuestionService(
    private val questionDomainService: QuestionDomainService,
    private val questionRecommendCategoryDomainService: QuestionRecommendCategoryDomainService,
    private val questionLikeDomainService: QuestionLikeDomainService,
    private val commentDomainService: CommentDomainService,
    private val celebDomainService: CelebDomainService,
    private val newCelebDomainService: NewCelebDomainService,
    private val recentQuestionDomainService: RecentQuestionDomainService,
    private val closetDomainService: ClosetDomainService,
    private val questionVoteDomainService: QuestionVoteDomainService,
    private val userDomainService: UserDomainService,
    private val questionImageManager: QuestionImageManager,
    private val questionItemManager: QuestionItemManager,
    private val questionVoteService: QuestionVoteService,
    private val questionModerationService: QuestionModerationService,
    private val questionModerationStatusService: QuestionModerationStatusService
) {

    @Transactional
    fun postQuestionFind(userId: Long?, dto: QuestionFindPostReqDto): QuestionPostResDto? {
        val user = userDomainService.findById(userId)
        log.info("찾아주세요 게시글 등록 or 수정 - 사용자 : {}, 질문 게시글 : {}, 질문 게시글 제목 : {}",
            user.id, dto.id, dto.title)

        val question = createFindQuestion(user, dto)
        val saved = questionDomainService.saveQuestion(question) as QuestionFind
        questionImageManager.saveImages(dto.imgList, saved)
        questionItemManager.saveItems(dto.itemList, saved)
        questionModerationService.createQuestionJobIfEnabled(saved)

        return QuestionPostResDto.from(saved.id)
    }

    @Transactional
    fun postQuestionBuy(userId: Long?, dto: QuestionBuyPostReqDto): QuestionPostResDto? {
        val user = userDomainService.findById(userId)
        log.info("이 중에 뭐 살까 게시글 등록 or 수정 - 사용자 : {}, 질문 게시글 : {}, 질문 게시글 제목 : {}",
            user.id, dto.id, dto.title)

        val status = getQuestionStatus(dto.id)
        val question = QuestionBuy.toEntity(user, dto.id, dto.title, dto.voteEndTime, status)
        val saved = questionDomainService.saveQuestion(question) as QuestionBuy
        questionImageManager.saveImages(dto.imgList, saved)
        questionItemManager.saveItems(dto.itemList, saved)
        questionModerationService.createQuestionJobIfEnabled(saved)

        return QuestionPostResDto.from(saved.id)
    }

    @Transactional
    fun postQuestionHowabout(userId: Long?, dto: QuestionHowaboutPostReqDto): QuestionPostResDto? {
        val user = userDomainService.findById(userId)
        log.info("이거 어때 게시글 등록 or 수정 - 사용자 : {}, 질문 게시글 : {}, 질문 게시글 제목 : {}",
            user.id, dto.id, dto.title)

        val status = getQuestionStatus(dto.id)
        val question = QuestionHowabout.toEntity(user, dto.id, dto.title, dto.content, status)
        val saved = questionDomainService.saveQuestion(question) as QuestionHowabout
        questionImageManager.saveImages(dto.imgList, saved)
        questionItemManager.saveItems(dto.itemList, saved)
        questionModerationService.createQuestionJobIfEnabled(saved)

        return QuestionPostResDto.from(saved.id)
    }

    @Transactional
    fun postQuestionRecommend(userId: Long?, dto: QuestionRecommendPostReqDto): QuestionPostResDto? {
        val user = userDomainService.findById(userId)
        log.info("추천해줘 게시글 등록 or 수정 - 사용자 : {}, 질문 게시글 : {}, 질문 게시글 제목 : {}",
            user.id, dto.id, dto.title)

        val status = getQuestionStatus(dto.id)
        val question = QuestionRecommend.toEntity(user, dto.id, dto.title, dto.content, status)
        val saved = questionDomainService.saveQuestion(question) as QuestionRecommend
        replaceRecommendCategories(saved, dto.categoryNameList)
        questionImageManager.saveImages(dto.imgList, saved)
        questionItemManager.saveItems(dto.itemList, saved)
        questionModerationService.createQuestionJobIfEnabled(saved)

        return QuestionPostResDto.from(saved.id)
    }

    @Transactional
    fun deleteQuestion(questionId: Long?) {
        QuestionService.log.info("질문 게시글 삭제 - 질문 게시글 : {}", questionId)
        val question = questionDomainService.findById(questionId)
        question.changeQuestionStatus(QuestionStatus.DELETED)
    }

    @Transactional
    fun getQuestionDetail(nowUserId: Long?, questionId: Long?): QuestionGetDetailResDto? {
        val question = questionDomainService.findById(questionId)
        val viewer = userDomainService.findById(nowUserId)
        val type = getQuestionTypeOrNull(question)
        val writer = userDomainService.findByIdOrNull(question.user.id)
        val closets = getClosets(viewer)
        val detail = loadDetailContext(questionId, question, viewer, type, writer, closets)

        recordQuestionView(viewer, type, question)
        return assembleDetail(detail)
    }

    private fun createFindQuestion(user: User, dto: QuestionFindPostReqDto): QuestionFind {
        val celebId = dto.celebId
        val celeb = celebId?.let { id -> celebDomainService.findByIdOrNull(id) }
        val newCelebId = dto.newCelebId
        val newCeleb = newCelebId?.let { id -> newCelebDomainService.findByNewCelebIdOrNull(id) }
        val status = getQuestionStatus(dto.id)

        return QuestionFind.toEntity(user, dto.id, dto.title, dto.content, celeb, newCeleb, status)
    }

    private fun replaceRecommendCategories(question: QuestionRecommend, names: List<String?>?) {
        questionRecommendCategoryDomainService.deleteAllByQuestionId(question.id)
        val requestedNames = names ?: throw NullPointerException()
        val categories = requestedNames.asSequence()
            .map { name -> QuestionRecommendCategory.toEntity(question, name) }.toUnmodifiableList()

        questionRecommendCategoryDomainService.saveAll(categories)
    }

    private fun loadDetailContext(
        questionId: Long?, question: Question, viewer: User?, type: String?, writer: User?, closets: List<Closet>?
    ): QuestionDetailContext {
        val images = questionImageManager.getQuestionImageResponses(questionId, getVoteDataResolver(questionId, type))
        val items = questionItemManager.getQuestionItemResponses(questionId, closets, getVoteDataResolver(questionId, type))
        val likeCount = questionLikeDomainService.countByQuestionId(questionId)
        val commentCount = commentDomainService.countByQuestionId(questionId)
        val hasLike = hasCurrentUserLike(viewer, questionId)
        val typeData = getQuestionDetailTypeData(question, type, viewer)

        return QuestionDetailContext(question, viewer, type, writer, images, items, likeCount, commentCount, hasLike, typeData)
    }

    private fun recordQuestionView(viewer: User?, type: String?, question: Question) {
        if (viewer == null) return

        recentQuestionDomainService.saveRecentQuestion(viewer, type, question)
        increaseQuestionViewNum(question)
    }

    private fun assembleDetail(detail: QuestionDetailContext): QuestionGetDetailResDto {
        val typeData = detail.typeData
        val isOwner = isOwnedBy(detail.viewer, detail.writer)

        return QuestionGetDetailResDto.of(
            detail.question, detail.type, detail.writer,
            detail.images, detail.items, detail.likeCount, detail.commentCount, detail.hasLike, isOwner,
            typeData.celeb, typeData.newCeleb, typeData.voteEndTime, typeData.totalVoteNum, typeData.voteStatus,
            typeData.recommendCategories
        )
    }

    private fun isOwnedBy(viewer: User?, writer: User?): Boolean {
        if (writer == null || viewer == null) return false

        val viewerId = viewer.id ?: throw NullPointerException()
        return viewerId == writer.id
    }

    private fun findCurrentVote(question: QuestionBuy, viewer: User?): QuestionVote? {
        if (viewer == null) return null

        return questionVoteDomainService.findByQuestionIdAndUserIdOrNull(question.id, viewer.id)
    }

    private fun getClosets(user: User?): List<Closet>? {
        if (user == null) {
            return mutableListOf()
        }

        return closetDomainService.findAllByUserId(user.id)
    }

    private fun getQuestionStatus(questionId: Long?): QuestionStatus? {
        if (questionId == null) {
            return questionModerationStatusService.getInitialQuestionStatus()
        }

        return questionModerationStatusService.getUpdateQuestionStatus()
    }

    private fun getVoteDataResolver(questionId: Long?, questionType: String?): (Int) -> QuestionVoteDataDto? {
        if ("Buy" != questionType) {
            return { _: Int -> null }
        }

        return { sortOrder: Int ->
            questionVoteService.getVoteData(
                questionId,
                sortOrder.toLong()
            )
        }
    }

    private fun hasCurrentUserLike(nowUser: User?, questionId: Long?): Boolean {
        return nowUser != null && questionLikeDomainService.existsByQuestionIdAndUserId(questionId, nowUser.id)
    }

    private fun getQuestionDetailTypeData(question: Question, questionType: String?, nowUser: User?):
        QuestionDetailTypeData {
        val type = questionType ?: throw NullPointerException()
        return when (type) {
            "Find" -> getFindQuestionDetailData(question as QuestionFind)
            "Buy" -> getBuyQuestionDetailData(question as QuestionBuy, nowUser)
            "Recommend" -> getRecommendQuestionDetailData(question.id)
            else -> QuestionDetailTypeData.empty()
        }
    }

    private fun getFindQuestionDetailData(question: QuestionFind): QuestionDetailTypeData {
        var celeb: CelebChipResponse? = null
        var newCeleb: CelebChipResponse? = null

        when {
            question.celeb != null -> {
                celeb = CelebChipResponse.from(question.celeb)
            }

            else -> {
                newCeleb = CelebChipResponse.from(question.newCeleb)
            }
        }

        return QuestionDetailTypeData.ofCeleb(celeb, newCeleb)
    }

    private fun getBuyQuestionDetailData(question: QuestionBuy, nowUser: User?): QuestionDetailTypeData {
        val vote = findCurrentVote(question, nowUser)
        val selectedOrder = vote?.voteSortOrder

        return QuestionDetailTypeData.ofVote(
            question.voteEndTime, questionVoteDomainService.countByQuestionId(question.id), selectedOrder
        )
    }

    private fun getRecommendQuestionDetailData(questionId: Long?): QuestionDetailTypeData {
        val recommendCategories = questionRecommendCategoryDomainService.findAllByQuestionId(questionId)
            .asSequence()
            .map { obj: QuestionRecommendCategory -> obj.name }
            .toUnmodifiableList()

        return QuestionDetailTypeData.fromRecommendCategories(recommendCategories)
    }

    private fun increaseQuestionViewNum(question: Question) {
        question.increaseSearchNum()
    }

    private fun getQuestionTypeOrNull(question: Question?): String? {
        when {
            question is QuestionFind -> {
                return "Find"
            }

            question is QuestionBuy -> {
                return "Buy"
            }

            question is QuestionHowabout -> {
                return "How"
            }

            question is QuestionRecommend -> {
                return "Recommend"
            }
        }
        return null
    }

    companion object {
        private val log: Logger =
            LoggerFactory.getLogger(QuestionService::class.java)

    }
}
