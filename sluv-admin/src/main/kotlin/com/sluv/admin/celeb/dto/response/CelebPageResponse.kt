package com.sluv.admin.celeb.dto.response

data class CelebPageResponse(
    val pageNumber: Int? = null,
    val totalPageSize: Int? = null,
    val content: List<CelebResponse?>? = null,
) {
    companion object {
        fun of(pageNumber: Int, totalPageSize: Int, content: List<CelebResponse?>?):
            CelebPageResponse = CelebPageResponse(
            pageNumber = pageNumber + 1,
            totalPageSize = totalPageSize,
            content = content,
        )
    }
}
