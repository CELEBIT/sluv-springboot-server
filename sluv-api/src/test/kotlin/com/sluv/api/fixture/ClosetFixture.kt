package com.sluv.api.fixture

import com.sluv.api.closet.dto.request.ClosetRequest
import com.sluv.api.closet.mapper.ClosetMapper
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.enums.ClosetStatus.PRIVATE
import com.sluv.domain.closet.enums.ClosetStatus.PUBLIC
import com.sluv.domain.user.entity.User

object ClosetFixture {
    @JvmStatic
    fun 공개_옷장_생성(user: User?, name: String?): Closet {
        val request = ClosetRequest(name, null, PUBLIC, null)
        val data = ClosetMapper.toClosetDomainDto(request)

        return Closet.toEntity(user, data)
    }

    @JvmStatic
    fun 비공개_옷장_생성(user: User?, name: String?): Closet {
        val request = ClosetRequest(name, null, PRIVATE, null)
        val data = ClosetMapper.toClosetDomainDto(request)

        return Closet.toEntity(user, data)
    }
}
