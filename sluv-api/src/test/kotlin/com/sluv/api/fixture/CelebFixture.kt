package com.sluv.api.fixture

import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.entity.CelebCategory
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.celeb.enums.CelebStatus.ACTIVE
import com.sluv.domain.celeb.enums.NewCelebStatus

object CelebFixture {
    @JvmStatic
    fun 셀럽_생성(): Celeb {
        return Celeb.builder().celebCategory(CelebCategory()).celebNameKr("krName")
            .celebNameEn("enName").parent(Celeb()).celebStatus(ACTIVE).build()
    }

    @JvmStatic
    fun 셀럽_카테고리_생성(): CelebCategory {
        return CelebCategory.builder().name("celebCategory").parent(CelebCategory()).build()
    }

    @JvmStatic
    fun 뉴셀럽_생성(name: String?): NewCeleb {
        return NewCeleb.builder().celebName(name).newCelebStatus(NewCelebStatus.ACTIVE).build()
    }
}
