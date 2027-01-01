package com.sluv.admin.review

import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.admin.review.dto.internal.CatalogGroup
import com.sluv.admin.review.dto.internal.ReviewPageState
import com.sluv.admin.review.dto.response.ReviewContextPage
import com.sluv.admin.review.dto.response.ReviewSource
import com.sluv.admin.review.dto.response.SourceLink
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.InterestedCeleb
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.entity.CommentReport
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.ItemLink
import com.sluv.domain.item.entity.ItemReport
import com.sluv.domain.item.entity.TempItem
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.entity.QuestionItem
import com.sluv.domain.question.entity.QuestionReport
import com.sluv.domain.user.entity.UserReport
import jakarta.persistence.EntityManager
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
@Transactional(readOnly = true)
class ReviewContextService(
    private val em: EntityManager
) {
    fun catalog(kind: String, id: Long, page: Int, size: Int): ReviewContextPage {
        validate(page, size)
        val celeb = isCeleb(kind)
        val state = ReviewPageState(page.toLong() * size)
        groups(celeb).forEach { group -> collectGroup(group, id, size, state) }
        return ReviewContextPage(
            state.content,
            page,
            (page + 1).toLong() * size < state.total, state.total, catalogNotice(celeb),
        )
    }

    private fun isCeleb(kind: String): Boolean = when (kind) {
        "celeb" -> true
        "brand" -> false
        else -> throw badRequest()
    }

    private fun groups(celeb: Boolean): List<CatalogGroup> {
        val field = when { celeb -> "newCeleb"; else -> "newBrand" }
        val groups = mutableListOf(CatalogGroup("Item", "s.$field.id = :id"))
        if (celeb) groups.add(CatalogGroup("QuestionFind", "s.newCeleb.id = :id"))
        groups.add(CatalogGroup("TempItem", "s.$field.id = :id"))
        if (celeb) groups.add(CatalogGroup("InterestedCeleb", "s.newCeleb.id = :id"))
        return groups
    }

    private fun collectGroup(group: CatalogGroup, id: Long, size: Int, state: ReviewPageState) {
        val from = " from ${group.entity} s where ${group.predicate}"
        val count = em.createQuery("select count(s)$from", Long::class.javaObjectType)
            .setParameter("id", id).singleResult
        state.total += count
        if (state.skip >= count) {
            state.skip -= count
            return
        }
        collectRows(from, id, size, state)
        state.skip = 0
    }

    private fun collectRows(from: String, id: Long, size: Int, state: ReviewPageState) {
        val remaining = size - state.content.size
        if (remaining <= 0) return
        val rows = em.createQuery("select s$from order by s.createdAt desc, s.id desc")
            .setParameter("id", id).setFirstResult(state.skip.toInt()).setMaxResults(remaining).resultList
        rows.forEach { row -> state.content.add(source((row ?: throw NullPointerException()))) }
    }

    private fun catalogNotice(celeb: Boolean): String {
        if (celeb) return "현재 연결된 게시글·임시저장 글과 관심셀럽 선택 정보입니다. 최초 신청 글 및 회원가입/마이페이지 중 선택 경로를 구분하는 기록은 없습니다."
        return "현재 이 요청에 연결된 글입니다. 최초 신청 글을 별도로 기록한 정보는 아니며, 임시저장 글도 포함됩니다."
    }

    fun report(kind: String, id: Long): ReviewContextPage {
        if (id < 1) throw badRequest()
        val source = reportSource(kind, id)
        val notice = when (kind) {
            "user" -> "회원 신고에는 게시글 출처가 저장되어 있지 않습니다. 대상 회원의 프로필을 표시합니다."
            else -> "원본의 현재 상태입니다. 신고 접수 당시의 스냅샷은 아닙니다."
        }
        return ReviewContextPage(java.util.List.of(source), 0, false, 1, notice)
    }

    private fun reportSource(kind: String, id: Long): ReviewSource = when (kind) {
        "item" -> item(require(ItemReport::class.java, id).item)
        "question" -> question(require(QuestionReport::class.java, id).question)
        "comment" -> comment(require(CommentReport::class.java, id).comment)
        "user" -> userReport(id)
        else -> throw badRequest()
    }

    fun managedSource(kind: String, id: Long): ReviewSource = when (kind) {
        "item" -> item(require(Item::class.java, id))
        "question" -> question(require(Question::class.java, id))
        "comment" -> comment(require(Comment::class.java, id))
        else -> throw badRequest()
    }

    private fun userReport(id: Long): ReviewSource {
        val user = require(UserReport::class.java, id).reported
        val images = when { user.profileImgUrl == null -> emptyList(); else -> java.util.List.of(user.profileImgUrl) }
        return ReviewSource("PROFILE", user.id, user.nickname, null, user.id, user.nickname,
            user.userStatus.name, null, images, java.util.Map.of("회원 상태", user.userStatus.name), emptyList())
    }

    private fun comment(comment: Comment): ReviewSource {
        val parent = question(comment.question)
        return ReviewSource(parent.type, parent.id, parent.title, parent.content, parent.authorId,
            parent.authorName, parent.status, parent.createdAt, parent.images, parent.metadata, parent.links,
            comment.id, comment.content, comment.user.nickname, comment.parent?.content)
    }

    private fun source(row: Any): ReviewSource = when (row) {
        is InterestedCeleb -> interest(row)
        is Item -> item(row)
        is Question -> question(row)
        else -> draft(row as TempItem)
    }

    private fun interest(interest: InterestedCeleb): ReviewSource {
        val user = interest.user
        val details = linkedMapOf<String, String>()
        add(details, "요청 셀럽", interest.newCeleb?.celebName)
        add(details, "선택 회원", user.nickname + " (#" + user.id + ")")
        add(details, "설정 가능한 위치", "회원가입 / 마이페이지")
        add(details, "선택 경로", "구분 기록 없음")
        return ReviewSource("INTEREST", interest.id, user.nickname + "님의 관심셀럽",
            "이 회원이 해당 뉴셀럽을 관심셀럽으로 선택했습니다. 게시글 없이 관심셀럽 설정에서 생성된 요청일 수도 있습니다.",
            user.id, user.nickname, user.userStatus.name, interest.createdAt, emptyList(), details, emptyList())
    }

    private fun item(item: Item): ReviewSource {
        val details = itemDetails(item)
        val images = em.createQuery(
            "select i.itemImgUrl from ItemImg i where i.item.id = :id order by i.sortOrder, i.id", String::class.java,
        ).setParameter("id", item.id).resultList
        val links = em.createQuery("select l from ItemLink l where l.item.id = :id order by l.id", ItemLink::class.java)
            .setParameter("id", item.id).resultList.asSequence().map { SourceLink(it.linkName, it.itemLinkUrl) }
            .toUnmodifiableList()
        return ReviewSource("ITEM", item.id, item.name, item.additionalInfo, item.user.id,
            item.user.nickname, item.itemStatus.name, item.createdAt, images, details, links)
    }

    private fun itemDetails(item: Item): MutableMap<String, String> {
        val details = linkedMapOf<String, String>()
        add(details, "브랜드", brandName(item.brand) { item.newBrand })
        add(details, "셀럽", celebName(item.celeb) { item.newCeleb })
        add(details, "카테고리", item.category?.name)
        add(details, "가격", item.price.toString() + "원")
        add(details, "색상", item.color)
        add(details, "발견 장소", item.whereDiscovery)
        add(details, "발견 시각", item.whenDiscovery)
        add(details, "정보 출처", item.infoSource)
        return details
    }

    private fun draft(item: TempItem): ReviewSource {
        val details = linkedMapOf<String, String>()
        add(details, "브랜드", brandName(item.brand) { item.newBrand })
        add(details, "셀럽", celebName(item.celeb) { item.newCeleb })
        add(details, "가격", item.price?.let { "$it" + "원" })
        add(details, "발견 장소", item.whereDiscovery)
        add(details, "정보 출처", item.infoSource)
        val images = em.createQuery(
            "select i.tempItemImgUrl from TempItemImg i where i.tempItem.id = :id order by i.sortOrder, i.id",
            String::class.java,
        ).setParameter("id", item.id).resultList
        return ReviewSource("DRAFT", item.id, item.name, item.additionalInfo, item.user.id,
            item.user.nickname, item.itemStatus.name, item.createdAt, images, details, emptyList())
    }

    private fun question(question: Question): ReviewSource {
        val details = linkedMapOf<String, String>()
        if (question is QuestionFind) add(details, "셀럽", celebName(question.celeb) { question.newCeleb })
        val images = em.createQuery(
            "select i.imgUrl from QuestionImg i where i.question.id = :id order by i.sortOrder, i.id", String::class.java,
        ).setParameter("id", question.id).resultList
        val linked = em.createQuery(
            "select i from QuestionItem i where i.question.id = :id order by i.sortOrder, i.id", QuestionItem::class.java,
        ).setParameter("id", question.id).resultList
        val allImages = ArrayList(images)
        linked.forEach { reference -> appendReference(reference, details, allImages) }
        return ReviewSource("QUESTION", question.id, question.title, question.content, question.user.id,
            question.user.nickname, question.questionStatus.name, question.createdAt, allImages, details, emptyList())
    }

    private fun appendReference(
        reference: QuestionItem,
        details: MutableMap<String, String>,
        images: MutableList<String>,
    ) {
        add(details, "연결 아이템 #" + reference.item.id, reference.item.name)
        images.addAll(em.createQuery(
            "select i.itemImgUrl from ItemImg i where i.item.id = :id order by i.sortOrder, i.id", String::class.java,
        ).setParameter("id", reference.item.id).resultList)
    }

    private fun brandName(brand: Brand?, fallback: () -> NewBrand?): String? {
        if (brand != null) return brand.brandKr
        return fallback()?.brandName
    }

    private fun celebName(celeb: Celeb?, fallback: () -> NewCeleb?): String? {
        if (celeb != null) return celeb.celebNameKr
        return fallback()?.celebName
    }

    private fun add(map: MutableMap<String, String>, key: String, value: Any?) {
        if (value != null && value.toString().any { !Character.isWhitespace(it) }) map[key] = value.toString()
    }

    private fun <T : Any> require(type: Class<T>, id: Long): T =
        em.find(type, id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "대상을 찾을 수 없습니다.")

    private fun validate(page: Int, size: Int) {
        val invalidRange = page < 0 || size < 1 || size > 20
        if (invalidRange || page.toLong() * size > Int.MAX_VALUE) throw badRequest()
    }

    private fun badRequest(): ResponseStatusException =
        ResponseStatusException(HttpStatus.BAD_REQUEST, "조회 조건이 올바르지 않습니다.")
}
