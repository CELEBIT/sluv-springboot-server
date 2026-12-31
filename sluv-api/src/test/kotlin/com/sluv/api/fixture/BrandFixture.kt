package com.sluv.api.fixture

import com.sluv.domain.brand.entity.Brand

object BrandFixture {
    @JvmStatic
    fun 브랜드_생성(krName: String?, enName: String?): Brand {
        return Brand.builder().brandKr(krName).brandEn(enName).build()
    }
}
