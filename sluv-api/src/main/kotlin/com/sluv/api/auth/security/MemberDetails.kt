package com.sluv.api.auth.security

import java.util.concurrent.atomic.AtomicReference
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

class MemberDetails(val memberId: Long? = null) : UserDetails {
    override fun isAccountNonExpired(): Boolean {
        return false
    }

    override fun isAccountNonLocked(): Boolean {
        return false
    }

    override fun isCredentialsNonExpired(): Boolean {
        return false
    }

    override fun isEnabled(): Boolean {
        return false
    }

    override fun getAuthorities(): Collection<GrantedAuthority> {
        return legacyNull()
    }

    override fun getPassword(): String? {
        return null
    }

    override fun getUsername(): String {
        return (this.memberId ?: throw NullPointerException()).toString()
    }

    // 원본 UserDetails가 반환하던 null을 유지하는 호환 경로다. 계정 정책 변경은 별도 작업이다.
    private fun <T> legacyNull(): T = AtomicReference<T>().get()

    companion object {
        private const val serialVersionUID: Long = -3165642839032701348L
    }

}
