package com.sluv.api.celeb.dto.response

import com.sluv.domain.celeb.entity.NewCeleb
import io.swagger.v3.oas.annotations.media.Schema
import java.io.Serializable

data class NewCelebPostResponse(
    @field:Schema(description = "생성된 newCeleb의 Id")
    var newCelebId: Long? = null,
    @field:Schema(description = "생성된 newCeleb의 이름")
    var newCelebName: String? = null,
) : Serializable {
    companion object {
        @JvmStatic
        fun from(newCeleb: NewCeleb): NewCelebPostResponse {
            return NewCelebPostResponse(newCeleb.id, newCeleb.celebName)
        }
        private const val serialVersionUID: Long = -1673405945629090090L
    }
}
