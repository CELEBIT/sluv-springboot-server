package com.sluv.admin.brand.dto.response

import com.sluv.domain.brand.entity.NewBrand
import java.time.format.DateTimeFormatter

data class NewBrandResponse(
    val newBrandId: Long? = null,
    val name: String? = null,
    val createdAt: String? = null,
) {
    companion object {
        fun from(newBrand: NewBrand): NewBrandResponse {
            val dateTimeFormat = newBrand.createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            return NewBrandResponse(
                newBrandId = newBrand.id,
                name = newBrand.brandName,
                createdAt = dateTimeFormat,
            )
        }
    }
}
