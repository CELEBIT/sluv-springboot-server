package com.sluv.admin.management

import com.sluv.admin.management.dto.request.ManagementEditRequest
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.CelebCategory
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.ItemCategory
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.enums.QuestionStatus
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserStatus
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import org.springframework.web.server.ResponseStatusException

@DataJpaTest(properties = ["spring.jpa.hibernate.ddl-auto=create-drop"])
@ContextConfiguration(classes = [ManagementPersistenceConfig::class])
@ActiveProfiles("management-persistence-test")
class ManagementPersistenceTest {
    @Autowired
    private lateinit var em: TestEntityManager

    @Autowired
    private lateinit var service: ManagementService

    @Test
    fun allSixResourceTypesCanBeReadAndEditedWithoutLosingRelations() {
        // given
        val entities = persistResources()
        val brand = entities.getValue("brand") as Brand
        val question = entities.getValue("question") as QuestionFind
        val item = entities.getValue("item") as Item
        val comment = entities.getValue("comment") as Comment
        // when
        updateResources(entities)
        em.flush()
        em.clear()
        // then
        assertThat(checkNotNull(em.find(Item::class.java, item.id)).brand.id).isEqualTo(brand.id)
        assertThat(checkNotNull(em.find(Comment::class.java, comment.id)).question.id).isEqualTo(question.id)
        assertThat(service.detail("comment", comment.id).source.highlightedComment).isEqualTo("수정 댓글")
    }

    @Test
    fun listSupportsSearchStatusAndAccuratePagination() {
        // given
        val author = user("author")
        em.persist(QuestionFind.toEntity(author, null, "검색 대상 첫번째", "본문", null, null))
        val blocked = QuestionFind.toEntity(author, null, "검색 대상 두번째", "본문", null, null, QuestionStatus.BLOCKED)
        em.persist(blocked)
        em.flush()
        // when
        val result = service.list("question", "검색 대상", "BLOCKED", 0, 1)
        // then
        assertThat(result.totalElements).isEqualTo(1)
        assertThat(result.hasNext).isFalse()
        assertThat(result.content[0].id).isEqualTo(blocked.id)
        assertThat(service.list("question", "없는 검색어", null, 0, 20).content).isEmpty()
    }

    @Test
    fun staleVersionUnknownFieldsAndSelfParentAreRejected() {
        // given
        val brand = em.persist(Brand.of("기존", "Original", null))
        em.flush()
        val before = service.detail("brand", brand.id)
        // when
        service.edit("brand", brand.id, ManagementEditRequest(before.version, mapOf("krName" to "수정")))
        // then
        assertThatThrownBy {
            service.edit("brand", brand.id, ManagementEditRequest(before.version, mapOf("krName" to "덮어쓰기")))
        }.isInstanceOfSatisfying(ResponseStatusException::class.java) { error ->
            assertThat(error.statusCode.value()).isEqualTo(409)
        }
        assertUnknownFieldsRejected(brand.id)
        assertSelfParentRejected()
    }

    private fun user(name: String): User {
        val user = User.builder().nickname(name).email("$name@test.example")
            .snsType(SnsType.ETC).userStatus(UserStatus.ACTIVE).build()
        return em.persist(user)
    }

    private fun persistResources(): Map<String, Any> {
        val author = user("author")
        val brand = em.persist(Brand.of("브랜드", "Brand", null))
        val category = em.persist(CelebCategory.builder().name("배우").build())
        val celeb = em.persist(Celeb.of("셀럽", "Celeb", category, null))
        val itemCategory = em.persist(ItemCategory.builder().name("상의").build())
        val item = em.persist(Item.builder().user(author).brand(brand).celeb(celeb)
            .category(itemCategory).name("아이템").price(1000).build())
        val question = em.persist(QuestionFind.toEntity(author, null, "질문", "원본 본문", celeb, null))
        val comment = em.persist(Comment.toEntity(author, question, "댓글"))
        em.flush()
        return mapOf("member" to author, "brand" to brand, "celeb" to celeb,
            "item" to item, "question" to question, "comment" to comment)
    }

    private fun updateResources(entities: Map<String, Any>) {
        update("brand", (entities.getValue("brand") as Brand).id, "krName", "수정 브랜드")
        update("celeb", (entities.getValue("celeb") as Celeb).id, "krName", "수정 셀럽")
        update("member", (entities.getValue("member") as User).id, "nickname", "changed")
        update("item", (entities.getValue("item") as Item).id, "price", "2500")
        update("question", (entities.getValue("question") as QuestionFind).id, "content", "수정 본문")
        update("comment", (entities.getValue("comment") as Comment).id, "content", "수정 댓글")
    }

    private fun update(kind: String, id: Long, key: String, value: String) {
        val original = service.detail(kind, id)
        val result = service.edit(kind, id, ManagementEditRequest(original.version, mapOf(key to value)))
        assertThat(result.fields[key]).isEqualTo(value)
        assertThat(result.version).isNotEqualTo(original.version)
    }

    private fun assertUnknownFieldsRejected(id: Long) {
        val current = service.detail("brand", id)
        assertThatThrownBy {
            service.edit("brand", id, ManagementEditRequest(current.version, mapOf("id" to "999")))
        }.isInstanceOf(ResponseStatusException::class.java)
    }

    private fun assertSelfParentRejected() {
        val category = em.persist(CelebCategory.builder().name("그룹").build())
        val celeb = em.persist(Celeb.of("셀럽", "Celeb", category, null))
        em.flush()
        val detail = service.detail("celeb", celeb.id)
        assertThatThrownBy {
            service.edit("celeb", celeb.id,
                ManagementEditRequest(detail.version, mapOf("parentId" to celeb.id.toString())))
        }.isInstanceOf(ResponseStatusException::class.java)
    }
}
