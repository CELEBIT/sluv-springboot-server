package com.sluv.api.search.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.search.dto.response.SearchItemCountResDto
import com.sluv.api.search.engine.SearchEngine
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.exception.QuestionTypeNotFoundException
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.search.dto.SearchFilterReqDto
import com.sluv.domain.user.dto.UserSearchInfoDto
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.FollowDomainService
import com.sluv.domain.user.service.UserDomainService
import java.util.Objects
import java.util.concurrent.CompletableFuture
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SearchEngineService(
    private val searchEngine: SearchEngine,
    private val searchService: SearchService,
    private val questionResponseAssembler: QuestionResponseAssembler,
    private val itemDomainService: ItemDomainService,
    private val userDomainService: UserDomainService,
    private val followDomainService: FollowDomainService,
    private val questionDomainService: QuestionDomainService
) {
    @Transactional
    @Async("asyncThreadPoolExecutor")
    fun getSearchItem(userId: Long?, keyword: String, dto: SearchFilterReqDto?, pageable: Pageable?):
        CompletableFuture<PaginationResponse<ItemSimpleDto>> {
        val user = userDomainService.findById(userId)
        val itemIds = searchEngine.getSearchItemIds(keyword)
        val itemPage = itemDomainService.getSearchItem(itemIds, dto, pageable)
        val content = itemDomainService.getItemSimpleDto(user, itemPage.content)

        recordSearch(userId, keyword)

        return CompletableFuture.completedFuture(PaginationResponse.of(itemPage, content))
    }

    @Transactional
    @Async("asyncThreadPoolExecutor")
    fun getSearchQuestion(userId: Long?, keyword: String, qType: String?, pageable: Pageable?):
        CompletableFuture<PaginationResponse<QuestionSimpleResDto>> {
        userDomainService.findById(userId)
        val questionIds = searchEngine.getSearchQuestionIds(keyword)
        val questionPage = findQuestionPage(questionIds, qType, pageable)
        val content = questionPage.asSequence().map { toQuestionResponse(it) }.toUnmodifiableList()

        recordSearch(userId, keyword)

        return CompletableFuture.completedFuture(PaginationResponse.of(questionPage, content))
    }

    private fun findQuestionPage(ids: List<Long?>, type: String?, pageable: Pageable?): Page<*> {
        return when (type) {
            null -> questionDomainService.getSearchQuestion(ids, pageable)
            "Buy" -> questionDomainService.getSearchQuestionBuy(ids, pageable)
            "Find" -> questionDomainService.getSearchQuestionFind(ids, pageable)
            "How" -> questionDomainService.getSearchQuestionHowabout(ids, pageable)
            "Recommend" -> questionDomainService.getSearchQuestionRecommend(ids, pageable)
            else -> throw QuestionTypeNotFoundException()
        }
    }

    private fun toQuestionResponse(value: Any?): QuestionSimpleResDto {
        val question = value as Question?

        return questionResponseAssembler.getQuestionSimpleResponseWithMainImage(question)
    }

    @Async("asyncThreadPoolExecutor")
    fun getSearchUser(userId: Long?, keyword: String, pageable: Pageable?):
        CompletableFuture<PaginationResponse<UserSearchInfoDto>> {
        val user = userDomainService.findById(userId)
        val userIds = searchEngine.getSearchUserIds(keyword)
        val userPage = userDomainService.getSearchUser(userIds, pageable)
        val content = userPage.asSequence().map { toUserResponse(user, it) }.toUnmodifiableList()

        recordSearch(userId, keyword)

        return CompletableFuture.completedFuture(PaginationResponse.of(userPage, content))
    }

    private fun toUserResponse(user: User, searchUser: User): UserSearchInfoDto {
        val followStatus = followDomainService.getFollowStatus(user, searchUser.id)
        val isCurrentUser = Objects.equals(searchUser.id, user.id)

        return UserSearchInfoDto.of(searchUser, followStatus, isCurrentUser)
    }

    @Transactional
    fun getSearchItemCount(keyword: String, dto: SearchFilterReqDto?): SearchItemCountResDto {
        val itemIds = searchEngine.getSearchItemIds(keyword)
        val count = itemDomainService.getSearchItemCount(itemIds, dto)

        return SearchItemCountResDto.from(count)
    }

    private fun recordSearch(userId: Long?, keyword: String) {
        searchService.postRecentSearch(userId, keyword)
        searchService.postSearchData(keyword)
    }
}
