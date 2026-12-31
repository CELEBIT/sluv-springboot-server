package com.sluv.api.common.response

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.data.domain.Page

open class PaginationResponse<T>(
    @field:Schema(description = "다음 페이지 존재 여부")
    var hasNext: Boolean? = null,
    @field:Schema(description = "현재 page")
    var page: Int? = null,
    @field:Schema(description = "데이터들")
    var content: List<T>? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PaginationResponse<*>) return false

        return hasNext == other.hasNext && page == other.page && content == other.content
    }

    override fun hashCode(): Int = arrayOf(hasNext, page, content).contentHashCode()

    override fun toString(): String = "PaginationResponse(hasNext=$hasNext, page=$page, content=$content)"

    companion object {
        @JvmStatic
        fun <T> of(page: Page<*>, content: List<T>?): PaginationResponse<T> {
            val number = page.number
            val hasNext = page.hasNext()

            return PaginationResponse(hasNext, number, content)
        }
    }
}
