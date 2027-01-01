package com.sluv.admin.common.service

import com.sluv.domain.admin.service.AdminDomainService
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserDetailsServiceImpl(
    private val adminDomainService: AdminDomainService
) : UserDetailsService {
    @Transactional(readOnly = true)
    override fun loadUserByUsername(email: String): UserDetails {
        val admin = adminDomainService.findByEmail(email)
        return User.builder().username(admin.email).password(admin.pwd)
            .authorities(SimpleGrantedAuthority("USER")).build()
    }
}
