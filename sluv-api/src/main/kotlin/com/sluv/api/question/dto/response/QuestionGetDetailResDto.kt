package com.sluv.api.question.dto.response

import com.sluv.api.celeb.dto.response.CelebChipResponse
import com.sluv.domain.question.entity.Question
import com.sluv.domain.user.dto.UserInfoDto
import com.sluv.domain.user.entity.User
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class QuestionGetDetailResDto(
    @field:Schema(description = "게시글의 Question 타입")
    var qType: String? = null,
    @field:Schema(description = "작성자 정보")
    var user: UserInfoDto? = null,
    @field:Schema(description = "게시글 제목")
    var title: String? = null,
    @field:Schema(description = "게시글 내용")
    var content: String? = null,
    @field:Schema(description = "게시글 이미지 Url 리스트")
    var imgList: List<QuestionImgResDto?>? = null,
    @field:Schema(description = "게시글 아이템 리스트")
    var itemList: List<QuestionItemResDto?>? = null,
    @field:Schema(description = "게시글 조회수")
    var searchNum: Long? = null,
    @field:Schema(description = "게시글 좋아요 수")
    var likeNum: Long? = null,
    @field:Schema(description = "게시글 댓글 수")
    var commentNum: Long? = null,
    @field:Schema(description = "게시글 작성 시간")
    var createdAt: LocalDateTime? = null,
    @field:Schema(description = "현재 유저가 게시글에 좋아요를 남겼는지 판단")
    var hasLike: Boolean? = null,
    @field:Schema(description = "현재 유저가 작성한 게시글인지 판단")
    var hasMine: Boolean? = null,
    @field:Schema(description = "게시글 투표 종료시간")
    var voteEndTime: LocalDateTime? = null,
    @field:Schema(description = "게시글 투표 총 투표수")
    var totalVoteNum: Long? = null,
    @field:Schema(description = "현재 유저의 투표 상태, null -> 투표 안함.")
    var voteStatus: Long? = null,
    @field:Schema(description = "게시글에 해당하는 Celeb")
    var celeb: CelebChipResponse? = null,
    @field:Schema(description = "게시글에 해당하는 NewCeleb")
    var newCeleb: CelebChipResponse? = null,
    @field:Schema(description = "QuestionRecommend Category 리스트")
    var recommendCategoryList: List<String?>? = null,
) {
    companion object {
        @JvmStatic
        fun of(
            question: Question,
            qType: String?,
            writer: User?,
            imgList: List<QuestionImgResDto?>?,
            itemList: List<QuestionItemResDto?>?,
            likeNum: Long?,
            commentNum: Long?,
            hasLike: Boolean?,
            hasMine: Boolean?,
            celeb: CelebChipResponse?,
            newCeleb: CelebChipResponse?,
            voteEndTime: LocalDateTime?,
            totalVoteNum: Long?,
            voteStatus: Long?,
            recommendCategoryList: List<String?>?
        ): QuestionGetDetailResDto {
            val author = UserInfoDto.of(writer)

            return QuestionGetDetailResDto(
                qType, author, question.title, question.content,
                imgList, itemList, question.searchNum, likeNum, commentNum, question.createdAt,
                hasLike, hasMine, voteEndTime, totalVoteNum, voteStatus,
                celeb, newCeleb, recommendCategoryList
            )
        }

    }
}
