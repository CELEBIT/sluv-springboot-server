package com.sluv.api.convention

import com.sluv.api.admin.dto.response.AdminUserTokenResponse
import com.sluv.api.brand.dto.request.NewBrandPostRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class DtoKotlinValueContractTest {
    @Test
    fun requestsWithSameValuesHaveValueEquality() {
        // given
        val first = NewBrandPostRequest("brand")
        val second = NewBrandPostRequest("brand")

        // when
        val sameValue = first == second

        // then
        assertEquals(true, sameValue)
        assertEquals(first.hashCode(), second.hashCode())
    }

    @Test
    fun requestsWithSameValuesAreDeduplicatedInASet() {
        // given
        val first = NewBrandPostRequest("brand")
        val second = NewBrandPostRequest("brand")

        // when
        val requests = setOf(first, second)

        // then
        assertEquals(1, requests.size)
    }

    @Test
    fun responsesWithSameValuesHaveEqualHashes() {
        // given
        val first = AdminUserTokenResponse.from("token")
        val second = AdminUserTokenResponse.from("token")

        // when
        val responses = setOf(first, second)

        // then
        assertEquals(first, second)
        assertEquals(first.hashCode(), second.hashCode())
        assertEquals(1, responses.size)
    }

    @Test
    fun responsesWithDifferentValuesAreDifferent() {
        // given
        val first = AdminUserTokenResponse.from("first")
        val second = AdminUserTokenResponse.from("second")

        // when
        val sameValue = first == second

        // then
        assertEquals(false, sameValue)
        assertNotEquals(first, second)
    }
}
