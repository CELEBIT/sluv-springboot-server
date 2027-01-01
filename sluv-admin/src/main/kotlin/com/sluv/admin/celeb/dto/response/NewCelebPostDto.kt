package com.sluv.admin.celeb.dto.response

import com.sluv.domain.celeb.entity.NewCeleb
import java.time.format.DateTimeFormatter

data class NewCelebPostDto(
    val newCelebId: Long? = null,
    val name: String? = null,
    val createdAt: String? = null,
) {
    companion object {
        fun from(newCeleb: NewCeleb): NewCelebPostDto {
            val dateTimeFormat = newCeleb.createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            return NewCelebPostDto(
                newCelebId = newCeleb.id,
                name = newCeleb.celebName,
                createdAt = dateTimeFormat,
            )
        }
    }
}
