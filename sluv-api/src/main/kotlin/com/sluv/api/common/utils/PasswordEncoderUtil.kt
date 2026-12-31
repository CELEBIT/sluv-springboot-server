package com.sluv.api.common.utils

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

class PasswordEncoderUtil {
    companion object {
        private val passwordEncoder = BCryptPasswordEncoder()

        @JvmStatic
        fun encodePassword(password: String?): String? {
            return passwordEncoder.encode(password)
        }

        @JvmStatic
        fun matches(password: String?, encodedPassword: String?): Boolean {
            return passwordEncoder.matches(password, encodedPassword)
        }
    }
}
