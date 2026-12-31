package com.sluv.api.common.contract

import com.sluv.api.common.utils.PasswordEncoderUtil
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class PasswordEncoderContractTest {
    @Test
    fun passwordEncoderKeepsExistingMatchContract() {
        // given
        val password = "example-password"
        // when
        val encoded = PasswordEncoderUtil.encodePassword(password)
        // then
        assertTrue(PasswordEncoderUtil.matches(password, encoded))
        assertFalse(PasswordEncoderUtil.matches("another-password", encoded))
    }
}
