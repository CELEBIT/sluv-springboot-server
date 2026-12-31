package com.sluv.api.domain.question.helper

import com.sluv.api.question.helper.QuestionImageManager
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.comment.repository.CommentRepository
import com.sluv.domain.item.entity.Item
import com.sluv.domain.question.dto.QuestionImgSimpleDto
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionRecommend
import com.sluv.domain.question.entity.QuestionRecommendCategory
import com.sluv.domain.question.repository.QuestionLikeRepository
import com.sluv.domain.question.repository.QuestionRecommendCategoryRepository
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.repository.UserRepository
import java.util.Optional
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class QuestionResponseAssemblerTest {

    @InjectMocks
    private lateinit var questionResponseAssembler: QuestionResponseAssembler

    @Mock
    private lateinit var questionImageManager: QuestionImageManager

    @Mock
    private lateinit var questionLikeRepository: QuestionLikeRepository

    @Mock
    private lateinit var questionRecommendCategoryRepository: QuestionRecommendCategoryRepository

    @Mock
    private lateinit var commentRepository: CommentRepository

    @Mock
    private lateinit var userRepository: UserRepository

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("Buy 질문 응답에 질문 이미지와 아이템 대표 이미지를 포함한다.")
    fun getQuestionSimpleResponseWithBuyTest() {
        // given
        val writer = createUser(10L)
        val question = createSimpleResponseWithBuyQuestion(writer)
        prepareSimpleResponseWithBuy(question, writer)

        // when
        val response = questionResponseAssembler.getQuestionSimpleResponse(question)

        // then
        assertThat(response.qType).isEqualTo("Buy")
        assertThat(response.id).isEqualTo(question.id)
        assertThat(response.user.id).isEqualTo(writer.id)
        assertThat(response.getLikeNum()).isEqualTo(2L)
        assertThat(response.getCommentNum()).isEqualTo(3L)
        assertThat(response.imgList).hasSize(1)
        assertThat(response.imgList.get(0).getImgUrl()).isEqualTo("https://question-image.test/1.jpg")
        assertThat(response.getItemImgList()).hasSize(1)
        assertThat(response.getItemImgList().get(0).getImgUrl()).isEqualTo("https://item-image.test/1.jpg")
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("Find 질문 응답에 셀럽 이름을 포함하고 이미지/카테고리는 조회하지 않는다.")
    fun getQuestionSimpleResponseWithFindTest() {
        // given
        val writer = createUser(10L)
        val question = createSimpleResponseWithFindQuestion(writer)
        prepareSimpleResponseWithFind(question, writer)

        // when
        val response = questionResponseAssembler.getQuestionSimpleResponse(question)

        // then
        assertThat(response.qType).isEqualTo("Find")
        assertThat(response.getCelebName()).isEqualTo("부모 셀럽 자식 셀럽")
        assertThat(response.imgList).isNull()
        assertThat(response.getItemImgList()).isNull()
        assertThat(response.getCategoryName()).isNull()
        Mockito.verify(questionRecommendCategoryRepository, Mockito.never())
            .findAllByQuestionId(question.id)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("대표 이미지가 필요한 Find 질문 응답에는 질문 대표 이미지와 아이템 대표 이미지를 포함한다.")
    fun getQuestionSimpleResponseWithMainImageAndFindTest() {
        // given
        val writer = createUser(10L)
        val question = createSimpleResponseWithMainImageAndFindQuestion(writer)
        prepareSimpleResponseWithMainImageAndFind(question, writer)

        // when
        val response = questionResponseAssembler.getQuestionSimpleResponseWithMainImage(question)

        // then
        assertThat(response.qType).isEqualTo("Find")
        assertThat(response.imgList).hasSize(2)
        assertThat(response.imgList.get(0).getImgUrl()).isEqualTo("https://question-image.test/main.jpg")
        assertThat(response.imgList.get(1).getImgUrl()).isEqualTo("https://item-image.test/main.jpg")
        assertThat(response.getItemImgList()).isEmpty()
        assertThat(response.getCategoryName()).isNull()
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("How 질문 응답은 공통 응답 값만 포함한다.")
    fun getQuestionSimpleResponseWithHowTest() {
        // given
        val writer = createUser(10L)
        val question = createSimpleResponseWithHowQuestion(writer)
        prepareSimpleResponseWithHow(question, writer)

        // when
        val response = questionResponseAssembler.getQuestionSimpleResponse(question)

        // then
        assertThat(response.qType).isEqualTo("How")
        assertThat(response.getLikeNum()).isEqualTo(5L)
        assertThat(response.getCommentNum()).isEqualTo(6L)
        assertThat(response.imgList).isNull()
        assertThat(response.getItemImgList()).isNull()
        assertThat(response.getCategoryName()).isNull()
        Mockito.verify(questionRecommendCategoryRepository, Mockito.never())
            .findAllByQuestionId(question.id)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("Recommend 질문 응답에 카테고리 이름 목록을 포함한다.")
    fun getQuestionSimpleResponseWithRecommendTest() {
        // given
        val writer = createUser(10L)
        val question = createSimpleResponseWithRecommendQuestion(writer)
        prepareSimpleResponseWithRecommend(question, writer)

        // when
        val response = questionResponseAssembler.getQuestionSimpleResponse(question)

        // then
        assertThat(response.qType).isEqualTo("Recommend")
        assertThat(response.getCategoryName()).containsExactly("상의", "아우터")
        assertThat(response.imgList).isNull()
        assertThat(response.getItemImgList()).isNull()
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("대표 이미지가 필요한 Buy 질문 응답에는 모든 질문 이미지와 모든 아이템 대표 이미지를 분리해서 포함한다.")
    fun getQuestionSimpleResponseWithMainImageAndBuyTest() {
        // given
        val writer = createUser(10L)
        val question = createSimpleResponseWithMainImageAndBuyQuestion(writer)
        prepareSimpleResponseWithMainImageAndBuy(question, writer)

        // when
        val response = questionResponseAssembler.getQuestionSimpleResponseWithMainImage(question)

        // then
        assertThat(response.qType).isEqualTo("Buy")
        assertThat(response.imgList).hasSize(1)
        assertThat(response.imgList.get(0).getImgUrl()).isEqualTo("https://question-image.test/1.jpg")
        assertThat(response.getItemImgList()).hasSize(1)
        assertThat(response.getItemImgList().get(0).getImgUrl()).isEqualTo("https://item-image.test/1.jpg")
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("대표 이미지가 필요한 Recommend 질문 응답에는 카테고리 이름을 포함한다.")
    fun getQuestionSimpleResponseWithMainImageAndRecommendTest() {
        // given
        val writer = createUser(10L)
        val question = createSimpleResponseWithMainImageAndRecommendQuestion(writer)
        prepareSimpleResponseWithMainImageAndRecommend(question, writer)

        // when
        val response = questionResponseAssembler.getQuestionSimpleResponseWithMainImage(question)

        // then
        assertThat(response.qType).isEqualTo("Recommend")
        assertThat(response.imgList).hasSize(1)
        assertThat(response.imgList.get(0).getImgUrl()).isEqualTo("https://question-image.test/recommend.jpg")
        assertThat(response.getCategoryName()).containsExactly("상의", "신발")
        assertThat(response.getItemImgList()).isEmpty()
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("홈 질문 응답은 Buy 질문의 질문 이미지와 아이템 대표 이미지를 합쳐 정렬한다.")
    fun getQuestionHomeResponseWithBuyTest() {
        // given
        val writer = createUser(10L)
        val question = createHomeResponseWithBuyQuestion(writer)
        prepareHomeResponseWithBuy(question, writer)

        // when
        val response = questionResponseAssembler.getQuestionHomeResponse(question)

        // then
        assertThat(response.qType).isEqualTo("Buy")
        assertThat(response.imgList).extracting("imgUrl")
            .containsExactly("https://item-image.test/1.jpg", "https://question-image.test/2.jpg")
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("모든 이미지가 필요한 질문 응답에는 질문 이미지와 아이템 대표 이미지를 분리해서 포함한다.")
    fun getQuestionSimpleResponseWithImagesTest() {
        // given
        val writer = createUser(10L)
        val question = createSimpleResponseWithImagesQuestion(writer)
        prepareSimpleResponseWithImages(question, writer)

        // when
        val response = questionResponseAssembler.getQuestionSimpleResponseWithImages(question)

        // then
        assertThat(response.qType).isEqualTo("Recommend")
        assertThat(response.imgList).hasSize(1)
        assertThat(response.getItemImgList()).hasSize(1)
        assertThat(response.getCategoryName()).containsExactly("상의", "신발")
        assertThat(response.getLikeNum()).isEqualTo(3L)
        assertThat(response.getCommentNum()).isEqualTo(4L)
    }

    private fun createUser(id: Long): User {
        return User.builder()
            .id(id)
            .email("test@sluv.com")
            .nickname("작성자")
            .snsType(SnsType.ETC)
            .profileImgUrl("https://profile.test/profile.jpg")
            .build()
    }

    private fun createItem(id: Long): Item? {
        return Item.builder()
            .id(id)
            .name("아이템")
            .price(10000)
            .build()
    }

    private fun createCeleb(id: Long, parent: Celeb?, name: String): Celeb? {
        return Celeb.builder()
            .id(id)
            .parent(parent)
            .celebNameKr(name)
            .celebNameEn(name)
            .build()
    }

    private fun prepareSimpleResponseWithBuy(question: QuestionBuy, writer: User) {
        Mockito.`when`(questionImageManager.getQuestionImages(question))
            .thenReturn(java.util.List.of(QuestionImgSimpleDto("https://question-image.test/1.jpg", 1L)))
        Mockito.`when`(questionImageManager.getBuyItemMainImages(question))
            .thenReturn(java.util.List.of(QuestionImgSimpleDto("https://item-image.test/1.jpg", 1L)))
        Mockito.`when`(questionLikeRepository.countByQuestionId(question.id)).thenReturn(2L)
        Mockito.`when`(commentRepository.countByQuestionId(question.id)).thenReturn(3L)
        Mockito.`when`(userRepository.findById(writer.id)).thenReturn(Optional.of(writer))

    }

    private fun createSimpleResponseWithBuyQuestion(writer: User): QuestionBuy {
        val question = QuestionBuy.builder()
            .id(1L)
            .user(writer)
            .title("질문 제목")
            .content("질문 내용")
            .build()
        return question
    }

    private fun prepareSimpleResponseWithFind(question: QuestionFind, writer: User) {
        Mockito.`when`(questionImageManager.getQuestionImages(question)).thenReturn(null)
        Mockito.`when`(questionImageManager.getBuyItemMainImages(question)).thenReturn(null)
        Mockito.`when`(questionLikeRepository.countByQuestionId(question.id)).thenReturn(1L)
        Mockito.`when`(commentRepository.countByQuestionId(question.id)).thenReturn(4L)
        Mockito.`when`(userRepository.findById(writer.id)).thenReturn(Optional.of(writer))

    }

    private fun createSimpleResponseWithFindQuestion(writer: User): QuestionFind {
        val parentCeleb = createCeleb(1L, null, "부모 셀럽")
        val childCeleb = createCeleb(2L, parentCeleb, "자식 셀럽")
        val question = QuestionFind.builder()
            .id(2L)
            .user(writer)
            .title("질문 제목")
            .content("질문 내용")
            .celeb(childCeleb)
            .build()
        return question
    }

    private fun prepareSimpleResponseWithMainImageAndFind(question: QuestionFind, writer: User) {
        Mockito.`when`(questionImageManager.getQuestionImagesWithMainImage(question))
            .thenReturn(
                java.util.List.of(
                    QuestionImgSimpleDto("https://question-image.test/main.jpg", 1L),
                    QuestionImgSimpleDto("https://item-image.test/main.jpg", 1L)
                )
            )
        Mockito.`when`(questionImageManager.getItemMainImagesForCard(question)).thenReturn(java.util.List.of())
        Mockito.`when`(questionLikeRepository.countByQuestionId(question.id)).thenReturn(1L)
        Mockito.`when`(commentRepository.countByQuestionId(question.id)).thenReturn(2L)
        Mockito.`when`(userRepository.findById(writer.id)).thenReturn(Optional.of(writer))

    }

    private fun createSimpleResponseWithMainImageAndFindQuestion(writer: User): QuestionFind {
        val celeb = createCeleb(2L, null, "셀럽")
        val question = QuestionFind.builder()
            .id(5L)
            .user(writer)
            .title("질문 제목")
            .content("질문 내용")
            .celeb(celeb)
            .build()
        return question
    }

    private fun prepareSimpleResponseWithHow(question: QuestionHowabout, writer: User) {
        Mockito.`when`(questionImageManager.getQuestionImages(question)).thenReturn(null)
        Mockito.`when`(questionImageManager.getBuyItemMainImages(question)).thenReturn(null)
        Mockito.`when`(questionLikeRepository.countByQuestionId(question.id)).thenReturn(5L)
        Mockito.`when`(commentRepository.countByQuestionId(question.id)).thenReturn(6L)
        Mockito.`when`(userRepository.findById(writer.id)).thenReturn(Optional.of(writer))

    }

    private fun createSimpleResponseWithHowQuestion(writer: User): QuestionHowabout {
        val question = QuestionHowabout.builder()
            .id(3L)
            .user(writer)
            .title("질문 제목")
            .content("질문 내용")
            .build()
        return question
    }

    private fun prepareSimpleResponseWithRecommend(question: QuestionRecommend, writer: User) {
        val categories = java.util.List.of(
            QuestionRecommendCategory.toEntity(question, "상의"),
            QuestionRecommendCategory.toEntity(question, "아우터")
        )

        Mockito.`when`(questionImageManager.getQuestionImages(question)).thenReturn(null)
        Mockito.`when`(questionImageManager.getBuyItemMainImages(question)).thenReturn(null)
        Mockito.`when`(questionRecommendCategoryRepository.findAllByQuestionId(question.id))
            .thenReturn(categories)
        Mockito.`when`(questionLikeRepository.countByQuestionId(question.id)).thenReturn(7L)
        Mockito.`when`(commentRepository.countByQuestionId(question.id)).thenReturn(8L)
        Mockito.`when`(userRepository.findById(writer.id)).thenReturn(Optional.of(writer))

    }

    private fun createSimpleResponseWithRecommendQuestion(writer: User): QuestionRecommend {
        val question = QuestionRecommend.builder()
            .id(4L)
            .user(writer)
            .title("질문 제목")
            .content("질문 내용")
            .build()
        return question
    }

    private fun prepareSimpleResponseWithMainImageAndBuy(question: QuestionBuy, writer: User) {
        Mockito.`when`(questionImageManager.getQuestionImagesWithMainImage(question))
            .thenReturn(java.util.List.of(QuestionImgSimpleDto("https://question-image.test/1.jpg", 1L)))
        Mockito.`when`(questionImageManager.getItemMainImagesForCard(question))
            .thenReturn(java.util.List.of(QuestionImgSimpleDto("https://item-image.test/1.jpg", 1L)))
        Mockito.`when`(questionLikeRepository.countByQuestionId(question.id)).thenReturn(3L)
        Mockito.`when`(commentRepository.countByQuestionId(question.id)).thenReturn(4L)
        Mockito.`when`(userRepository.findById(writer.id)).thenReturn(Optional.of(writer))

    }

    private fun createSimpleResponseWithMainImageAndBuyQuestion(writer: User): QuestionBuy {
        val question = QuestionBuy.builder()
            .id(6L)
            .user(writer)
            .title("질문 제목")
            .content("질문 내용")
            .build()
        return question
    }

    private fun prepareSimpleResponseWithMainImageAndRecommend(question: QuestionRecommend, writer: User) {
        val categories = java.util.List.of(
            QuestionRecommendCategory.toEntity(question, "상의"),
            QuestionRecommendCategory.toEntity(question, "신발")
        )

        Mockito.`when`(questionImageManager.getQuestionImagesWithMainImage(question))
            .thenReturn(java.util.List.of(QuestionImgSimpleDto("https://question-image.test/recommend.jpg", 1L)))
        Mockito.`when`(questionImageManager.getItemMainImagesForCard(question)).thenReturn(java.util.List.of())
        Mockito.`when`(questionRecommendCategoryRepository.findAllByQuestionId(question.id))
            .thenReturn(categories)
        Mockito.`when`(questionLikeRepository.countByQuestionId(question.id)).thenReturn(5L)
        Mockito.`when`(commentRepository.countByQuestionId(question.id)).thenReturn(6L)
        Mockito.`when`(userRepository.findById(writer.id)).thenReturn(Optional.of(writer))

    }

    private fun createSimpleResponseWithMainImageAndRecommendQuestion(writer: User): QuestionRecommend {
        val question = QuestionRecommend.builder()
            .id(7L)
            .user(writer)
            .title("질문 제목")
            .content("질문 내용")
            .build()
        return question
    }

    private fun prepareHomeResponseWithBuy(question: QuestionBuy, writer: User) {
        Mockito.`when`(questionImageManager.getQuestionImagesForHome(question))
            .thenReturn(
                java.util.List.of(
                    QuestionImgSimpleDto("https://item-image.test/1.jpg", 1L),
                    QuestionImgSimpleDto("https://question-image.test/2.jpg", 2L)
                )
            )
        Mockito.`when`(userRepository.findById(writer.id)).thenReturn(Optional.of(writer))

    }

    private fun createHomeResponseWithBuyQuestion(writer: User): QuestionBuy {
        val question = QuestionBuy.builder()
            .id(9L)
            .user(writer)
            .title("질문 제목")
            .content("질문 내용")
            .build()
        return question
    }

    private fun prepareSimpleResponseWithImages(question: QuestionRecommend, writer: User) {
        val categories = java.util.List.of(
            QuestionRecommendCategory.toEntity(question, "상의"),
            QuestionRecommendCategory.toEntity(question, "신발")
        )

        Mockito.`when`(questionImageManager.getAllQuestionImages(question))
            .thenReturn(java.util.List.of(QuestionImgSimpleDto("https://question-image.test/all.jpg", 1L)))
        Mockito.`when`(questionImageManager.getAllItemMainImages(question))
            .thenReturn(java.util.List.of(QuestionImgSimpleDto("https://item-image.test/all.jpg", 2L)))
        Mockito.`when`(questionRecommendCategoryRepository.findAllByQuestionId(question.id))
            .thenReturn(categories)
        Mockito.`when`(questionLikeRepository.countByQuestionId(question.id)).thenReturn(3L)
        Mockito.`when`(commentRepository.countByQuestionId(question.id)).thenReturn(4L)
        Mockito.`when`(userRepository.findById(writer.id)).thenReturn(Optional.of(writer))

    }

    private fun createSimpleResponseWithImagesQuestion(writer: User): QuestionRecommend {
        val question = QuestionRecommend.builder()
            .id(10L)
            .user(writer)
            .title("질문 제목")
            .content("질문 내용")
            .build()
        return question
    }
}
