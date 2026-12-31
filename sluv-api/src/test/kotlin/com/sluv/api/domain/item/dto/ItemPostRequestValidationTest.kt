package com.sluv.api.domain.item.dto

import com.sluv.api.item.dto.request.ItemPostReqDto
import jakarta.validation.Validation
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

class ItemPostRequestValidationTest {
    private val validatorFactory = Validation.buildDefaultValidatorFactory()
    private val validator = validatorFactory.validator

    @AfterEach
    fun closeValidatorFactory() {
        validatorFactory.close()
    }

    @Test
    fun requiresCategoryAndItemName() {
        // given
        val request = ItemPostReqDto()
        // when
        val violations = validator.validate(request)
        // then
        assertEquals(setOf("categoryId", "itemName"), violations.map { it.propertyPath.toString() }.toSet())
        assertTrue(violations.all { it.constraintDescriptor.annotation is NotNull })
    }

    @Test
    fun acceptsMaximumTextLengthsAndMissingOptionalFields() {
        // given
        val request = ItemPostReqDto(
            categoryId = 17L,
            itemName = "x".repeat(100),
            whereDiscovery = "x".repeat(100),
            color = "x".repeat(45),
        )
        // when
        val violations = validator.validate(request)
        // then
        assertTrue(violations.isEmpty())
    }

    @ParameterizedTest(name = "{1}: 최대 길이 초과")
    @MethodSource("overlongFields")
    fun rejectsTextAboveMaximumLength(request: ItemPostReqDto, field: String) {
        // given: 필수 필드는 유효하고 한 필드만 최대 길이를 초과한 요청
        // when
        val violations = validator.validate(request)
        // then
        assertEquals(setOf(field), violations.map { it.propertyPath.toString() }.toSet())
        assertTrue(violations.all { it.constraintDescriptor.annotation is Size })
    }

    companion object {
        @JvmStatic
        fun overlongFields(): List<Arguments> = listOf(
            Arguments.of(ItemPostReqDto(categoryId = 17L, itemName = "x".repeat(101)), "itemName"),
            Arguments.of(
                ItemPostReqDto(categoryId = 17L, itemName = "item", whereDiscovery = "x".repeat(101)),
                "whereDiscovery",
            ),
            Arguments.of(ItemPostReqDto(categoryId = 17L, itemName = "item", color = "x".repeat(46)), "color"),
        )
    }
}
