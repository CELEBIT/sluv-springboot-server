package com.sluv.admin.brand.dto.response

data class BrandPageResponse(
    val pageNumber: Int? = null,
    val totalPageSize: Int? = null,
    val content: List<BrandResponse?>? = null,
) {
    companion object {
        fun of(pageNumber: Int, totalPageSize: Int, content: List<BrandResponse?>?):
            BrandPageResponse = BrandPageResponse(
            pageNumber = pageNumber + 1,
            totalPageSize = totalPageSize,
            content = content,
        )
    }
}
