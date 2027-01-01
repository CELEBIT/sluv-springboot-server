package com.sluv.admin.management

import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.admin.management.dto.internal.ManagementSpec
import com.sluv.admin.management.dto.request.ManagementEditRequest
import com.sluv.admin.management.dto.response.ManagementDetail
import com.sluv.admin.management.dto.response.ManagementListing
import com.sluv.admin.management.dto.response.ManagementRow
import com.sluv.admin.review.ReviewContextService
import com.sluv.admin.review.dto.response.ReviewSource
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.CelebCategory
import com.sluv.domain.celeb.enums.CelebStatus
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.enums.CommentStatus
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.enums.ItemStatus
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.enums.QuestionStatus
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserStatus
import jakarta.persistence.EntityManager
import jakarta.persistence.LockModeType
import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.HexFormat
import java.util.Locale
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
@Transactional(readOnly = true)
class ManagementService(
    private val em: EntityManager,
    private val contexts: ReviewContextService
) {
    private fun spec(kind: String): ManagementSpec = when (kind) {
        "celeb" -> ManagementSpec(Celeb::class.java, "celebNameKr", "celebStatus")
        "brand" -> ManagementSpec(Brand::class.java, "brandKr", null)
        "member" -> ManagementSpec(User::class.java, "nickname", "userStatus")
        "item" -> ManagementSpec(Item::class.java, "name", "itemStatus")
        "question" -> ManagementSpec(Question::class.java, "title", "questionStatus")
        "comment" -> ManagementSpec(Comment::class.java, "content", "commentStatus")
        else -> throw invalid("지원하지 않는 관리 대상입니다.")
    }

    fun list(kind: String, keyword: String?, status: String?, page: Int, size: Int): ManagementListing {
        val spec = spec(kind)
        validatePage(page, size)
        val conditions = mutableListOf<String>()
        val params = hashMapOf<String, Any>()
        addKeywordFilter(kind, keyword, spec, conditions, params)
        addStatusFilter(kind, status, spec, conditions, params)
        val from = fromClause(spec, conditions)
        val total = count(from, params)
        val rows = rows(from, params, page, size)
        val content = rows.asSequence().map { row((it ?: throw NullPointerException())) }.toUnmodifiableList()
        return ManagementListing(content, page, (page.toLong() + 1) * size < total, total)
    }

    private fun validatePage(page: Int, size: Int) {
        val invalidRange = page < 0 || size < 1 || size > 50
        if (invalidRange || page.toLong() * size > Int.MAX_VALUE) throw invalid("페이지 범위를 확인해주세요.")
    }

    private fun fromClause(spec: ManagementSpec, conditions: List<String>): String {
        val from = " from ${spec.type.simpleName} s"
        if (conditions.isNotEmpty()) return from + " where " + conditions.joinToString(" and ")
        return from
    }

    private fun addKeywordFilter(
        kind: String,
        keyword: String?,
        spec: ManagementSpec,
        conditions: MutableList<String>,
        params: MutableMap<String, Any>,
    ) {
        if (keyword == null || keyword.all { Character.isWhitespace(it) }) return
        val base = "lower(s.${spec.title}) like :keyword escape '!'"
        val condition = keywordCondition(kind, base)
        conditions.add(condition)
        val normalized = keyword.trim { it <= ' ' }.lowercase(Locale.ROOT)
        val escaped = normalized.replace("!", "!!").replace("%", "!%").replace("_", "!_")
        params["keyword"] = "%$escaped%"
    }

    private fun keywordCondition(kind: String, base: String): String = when (kind) {
        "celeb" -> "($base or lower(s.celebNameEn) like :keyword escape '!')"
        "brand" -> "($base or lower(s.brandEn) like :keyword escape '!')"
        else -> base
    }

    private fun addStatusFilter(
        kind: String,
        status: String?,
        spec: ManagementSpec,
        conditions: MutableList<String>,
        params: MutableMap<String, Any>,
    ) {
        if (status == null || status.all { Character.isWhitespace(it) }) return
        if (spec.status == null) throw invalid("상태 필터를 지원하지 않습니다.")
        conditions.add("s.${spec.status} = :status")
        params["status"] = status(kind, status)
    }

    private fun count(from: String, params: Map<String, Any>): Long {
        val query = em.createQuery("select count(s)$from", Long::class.javaObjectType)
        params.forEach { (key, value) -> query.setParameter(key, value) }
        return query.singleResult
    }

    private fun rows(from: String, params: Map<String, Any>, page: Int, size: Int): List<*> {
        val query = em.createQuery("select s$from order by s.createdAt desc,s.id desc")
        params.forEach { (key, value) -> query.setParameter(key, value) }
        return query.setFirstResult(page * size).setMaxResults(size).resultList
    }

    fun detail(kind: String, id: Long): ManagementDetail = detail(kind, require(kind, id, false))

    @Transactional
    fun edit(kind: String, id: Long, request: ManagementEditRequest?): ManagementDetail {
        val entity = require(kind, id, true)
        val before = detail(kind, entity)
        validateEdit(before, request)
        val fields = LinkedHashMap(before.fields)
        (request?.fields ?: throw invalid("수정 정보를 확인해주세요.")).forEach { (key, value) -> fields[key] = value ?: "" }
        editEntity(kind, id, entity, fields)
        em.flush()
        return detail(kind, entity)
    }

    private fun validateEdit(before: ManagementDetail, request: ManagementEditRequest?) {
        val fields = request?.fields ?: throw invalid("수정 정보를 확인해주세요.")
        val version = request.version ?: throw invalid("수정 정보를 확인해주세요.")
        if (before.version != version) throw ResponseStatusException(
            HttpStatus.CONFLICT, "다른 변경이 먼저 반영되었습니다. 최신 정보를 다시 불러와주세요.",
        )
        if (!before.fields.keys.containsAll(fields.keys)) throw invalid("수정할 수 없는 항목이 포함되어 있습니다.")
    }

    private fun editEntity(kind: String, id: Long, entity: Any, fields: Map<String, String>) {
        when (kind) {
            "celeb" -> editCeleb(entity as Celeb, fields)
            "brand" -> editBrand(entity as Brand, fields)
            "member" -> editUser(entity as User, id, fields)
            "item" -> editItem(entity as Item, fields)
            "question" -> editQuestion(entity as Question, fields)
            "comment" -> editComment(entity as Comment, fields)
        }
    }

    private fun editBrand(brand: Brand, fields: Map<String, String>) {
        brand.adminEdit(required(fields, "krName", 300), required(fields, "enName", 300), url(fields["imageUrl"]))
    }

    private fun editQuestion(question: Question, fields: Map<String, String>) {
        val title = required(fields, "title", 255)
        val content = text(fields, "content", 1001)
        val status = status("question", fields["status"]) as QuestionStatus
        question.adminEdit(title, content, status)
    }

    private fun editComment(comment: Comment, fields: Map<String, String>) {
        val content = required(fields, "content", 1001)
        val status = status("comment", fields["status"]) as CommentStatus
        comment.adminEdit(content, status)
    }

    private fun editCeleb(celeb: Celeb, fields: Map<String, String>) {
        val parent = optional(Celeb::class.java, fields["parentId"])
        validateParent(celeb, parent)
        val category = requiredRelation(CelebCategory::class.java, fields["categoryId"])
        celeb.adminEdit(required(fields, "krName", 255), required(fields, "enName", 255), category, parent,
            status("celeb", fields["status"]) as CelebStatus)
    }

    private fun validateParent(celeb: Celeb, parent: Celeb?) {
        val visited = hashSetOf<Long>()
        var current = parent
        while (current != null) {
            if (current.id == celeb.id || !visited.add(current.id)) throw invalid("그룹 연결이 순환할 수 없습니다.")
            current = current.parent
        }
    }

    private fun editUser(user: User, id: Long, fields: Map<String, String>) {
        val nickname = required(fields, "nickname", 45)
        val duplicates = em.createQuery(
            "select count(u) from User u where u.nickname = :name and u.id <> :id",
            Long::class.javaObjectType,
        )
            .setParameter("name", nickname).setParameter("id", id).singleResult
        if (duplicates > 0) throw invalid("이미 사용 중인 닉네임입니다.")
        user.adminEdit(nickname, url(fields["profileImgUrl"]), status("member", fields["status"]) as UserStatus)
    }

    private fun editItem(item: Item, fields: Map<String, String>) {
        val price = price(fields["price"])
        item.adminEdit(required(fields, "name", 100), price, text(fields, "color", 45),
            text(fields, "whereDiscovery", 100), text(fields, "additionalInfo", 20000),
            text(fields, "infoSource", 20000), status("item", fields["status"]) as ItemStatus)
    }

    private fun price(value: String?): Int {
        val price = try { (value ?: throw NullPointerException()).toInt() } catch (error: Exception) {
            throw invalid("가격은 0 이상의 정수로 입력해주세요.")
        }
        if (price < 0) throw invalid("가격은 0 이상의 정수로 입력해주세요.")
        return price
    }

    private fun detail(kind: String, entity: Any): ManagementDetail {
        val fields = linkedMapOf<String, String>()
        val row = row(entity)
        val source = detailFields(kind, entity, row, fields)
        return ManagementDetail(row.id, fields, version(fields), source)
    }

    private fun detailFields(kind: String, entity: Any, row: ManagementRow, fields: MutableMap<String, String>):
        ReviewSource =
        when (kind) {
            "celeb" -> celebDetail(entity as Celeb, row, fields)
            "brand" -> brandDetail(entity as Brand, fields)
            "member" -> memberDetail(entity as User, row, fields)
            "item" -> itemDetail(entity as Item, row, fields)
            "question" -> questionDetail(entity as Question, row, fields)
            "comment" -> commentDetail(entity as Comment, row, fields)
            else -> throw invalid("지원하지 않는 관리 대상입니다.")
        }

    private fun celebDetail(celeb: Celeb, row: ManagementRow, fields: MutableMap<String, String>): ReviewSource {
        put(fields, "krName", celeb.celebNameKr)
        put(fields, "enName", celeb.celebNameEn)
        put(fields, "categoryId", celeb.celebCategory.id)
        put(fields, "parentId", celeb.parent?.id)
        put(fields, "status", celeb.celebStatus)
        val metadata = linkedMapOf<String, String?>()
        metadata["영문 이름"] = celeb.celebNameEn
        metadata["카테고리"] = celeb.celebCategory.name
        metadata["그룹"] = when { celeb.parent == null -> "없음"; else -> celeb.parent.celebNameKr }
        return ReviewSource("CELEB", celeb.id, celeb.celebNameKr, null, null, null,
            row.status, row.createdAt, emptyList(), metadata, emptyList())
    }

    private fun brandDetail(brand: Brand, fields: MutableMap<String, String>): ReviewSource {
        put(fields, "krName", brand.brandKr)
        put(fields, "enName", brand.brandEn)
        put(fields, "imageUrl", brand.brandImgUrl)
        val images = imageList(brand.brandImgUrl)
        return ReviewSource("BRAND", brand.id, brand.brandKr, null, null, null, "ACTIVE", brand.createdAt,
            images, java.util.Map.of("영문 이름", brand.brandEn), emptyList())
    }

    private fun memberDetail(user: User, row: ManagementRow, fields: MutableMap<String, String>): ReviewSource {
        put(fields, "nickname", user.nickname)
        put(fields, "profileImgUrl", user.profileImgUrl)
        put(fields, "status", user.userStatus)
        return ReviewSource("PROFILE", user.id, user.nickname, null, user.id, user.nickname, row.status,
            user.createdAt, imageList(user.profileImgUrl), java.util.Map.of("회원 ID", user.id.toString()), emptyList())
    }

    private fun imageList(url: String?): List<String> {
        if (url == null || url.all { Character.isWhitespace(it) }) return emptyList()
        return java.util.List.of(url)
    }

    private fun itemDetail(item: Item, row: ManagementRow, fields: MutableMap<String, String>): ReviewSource {
        put(fields, "name", item.name)
        put(fields, "price", item.price)
        put(fields, "color", item.color)
        put(fields, "whereDiscovery", item.whereDiscovery)
        put(fields, "additionalInfo", item.additionalInfo)
        put(fields, "infoSource", item.infoSource)
        put(fields, "status", item.itemStatus)
        return contexts.managedSource("item", row.id)
    }

    private fun questionDetail(question: Question, row: ManagementRow, fields: MutableMap<String, String>):
        ReviewSource {
        put(fields, "title", question.title)
        put(fields, "content", question.content)
        put(fields, "status", question.questionStatus)
        return contexts.managedSource("question", row.id)
    }

    private fun commentDetail(comment: Comment, row: ManagementRow, fields: MutableMap<String, String>): ReviewSource {
        put(fields, "content", comment.content)
        put(fields, "status", comment.commentStatus)
        return contexts.managedSource("comment", row.id)
    }

    private fun row(entity: Any): ManagementRow = when (entity) {
        is Celeb -> ManagementRow(entity.id, entity.celebNameKr, entity.celebStatus.name, null, entity.createdAt)
        is Brand -> ManagementRow(entity.id, entity.brandKr, "ACTIVE", null, entity.createdAt)
        is User -> ManagementRow(entity.id, entity.nickname, entity.userStatus.name, null, entity.createdAt)
        is Item -> ManagementRow(entity.id, entity.name, entity.itemStatus.name, entity.user.nickname, entity.createdAt)
        is Question -> ManagementRow(
            entity.id,
            entity.title,
            entity.questionStatus.name,
            entity.user.nickname,
            entity.createdAt,
        )
        else -> commentRow(entity as Comment)
    }

    private fun commentRow(comment: Comment): ManagementRow =
        ManagementRow(comment.id, comment.content, comment.commentStatus.name, comment.user.nickname, comment.createdAt)

    private fun require(kind: String, id: Long, lock: Boolean): Any {
        if (id < 1) throw invalid("ID를 확인해주세요.")
        val type = spec(kind).type
        val entity = find(type, id, lock)
        return entity ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "대상을 찾을 수 없습니다.")
    }

    private fun find(type: Class<*>, id: Long, lock: Boolean): Any? {
        if (lock) return em.find(type, id, LockModeType.PESSIMISTIC_WRITE)
        return em.find(type, id)
    }

    private fun <T : Any> optional(type: Class<T>, id: String?): T? {
        if (id == null || id.all { Character.isWhitespace(it) }) return null
        try {
            val value = id.toLong()
            if (value < 1) throw invalid("연결 정보를 확인해주세요.")
            return em.find(type, value) ?: throw invalid("연결할 대상을 찾을 수 없습니다.")
        } catch (error: NumberFormatException) {
            throw invalid("연결 정보를 확인해주세요.")
        }
    }

    private fun <T : Any> requiredRelation(type: Class<T>, id: String?): T =
        optional(type, id) ?: throw invalid("카테고리를 선택해주세요.")

    private fun status(kind: String, value: String?): Any {
        try {
            return when (kind) {
                "celeb" -> CelebStatus.valueOf((value ?: throw NullPointerException()))
                "member" -> UserStatus.valueOf((value ?: throw NullPointerException()))
                "item" -> ItemStatus.valueOf((value ?: throw NullPointerException()))
                "question" -> QuestionStatus.valueOf((value ?: throw NullPointerException()))
                "comment" -> CommentStatus.valueOf((value ?: throw NullPointerException()))
                else -> throw invalid("상태를 변경할 수 없습니다.")
            }
        } catch (error: IllegalArgumentException) {
            throw invalid("상태를 확인해주세요.")
        } catch (error: NullPointerException) {
            throw invalid("상태를 확인해주세요.")
        }
    }

    private fun put(fields: MutableMap<String, String>, key: String, value: Any?) {
        fields[key] = value?.toString() ?: ""
    }

    private fun required(fields: Map<String, String>, key: String, max: Int): String {
        val value = text(fields, key, max).trim { it <= ' ' }
        if (value.isEmpty()) throw invalid("필수 항목을 입력해주세요.")
        return value
    }

    private fun text(fields: Map<String, String>, key: String, max: Int): String {
        val value = fields.getOrDefault(key, "")
        if (value.length > max) throw invalid("입력 길이를 초과했습니다.")
        return value
    }

    private fun url(value: String?): String? {
        if (value == null || value.all { Character.isWhitespace(it) }) return null
        try {
            val uri = URI.create(value)
            if (uri.scheme !in setOf("http", "https") || uri.host == null) throw invalid("이미지 URL을 확인해주세요.")
            return value
        } catch (error: IllegalArgumentException) {
            throw invalid("이미지 URL을 확인해주세요.")
        }
    }

    private fun version(fields: Map<String, String>): String {
        try {
            val input = fields.entries.joinToString("") { "${it.key.length}:${it.key}${it.value.length}:${it.value}" }
            val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(StandardCharsets.UTF_8))
            return HexFormat.of().formatHex(digest)
        } catch (error: Exception) {
            throw IllegalStateException(error)
        }
    }

    private fun invalid(message: String):
        ResponseStatusException = ResponseStatusException(HttpStatus.BAD_REQUEST, message)
}
