package com.sluv.api.closet.dto.response

data class ClosetListCountResponse(val closetCount: Long? = null, val closetList: List<ClosetResponse?>? = null) {
    companion object {
        @JvmStatic
        fun of(closetCount: Long?, closetList: List<ClosetResponse>?): ClosetListCountResponse {
            return ClosetListCountResponse(closetCount, closetList)
        }
    }
}
