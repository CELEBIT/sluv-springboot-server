package com.sluv.api.config

import com.sluv.common.annotation.CurrentUserId

class SwaggerHandlerFixture {
    fun call(@CurrentUserId userId: Long?, query: String?) {
    }
}
