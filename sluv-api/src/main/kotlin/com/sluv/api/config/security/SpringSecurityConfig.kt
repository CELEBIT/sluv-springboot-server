package com.sluv.api.config.security

import com.sluv.api.config.security.filter.CustomAuthenticationEntryPoint
import com.sluv.api.config.security.filter.ExceptionHandlerFilter
import com.sluv.api.config.security.filter.JwtAuthenticationFilter
import com.sluv.common.jwt.JwtProvider
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.http.HttpMethod
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.User
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.provisioning.InMemoryUserDetailsManager
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
class SpringSecurityConfig(
    private val jwtProvider: JwtProvider,
    private val customAuthenticationEntryPoint: CustomAuthenticationEntryPoint
) {
    @Value("\${swagger.user}")
    private lateinit var swaggerUser: String

    @Value("\${swagger.password}")
    private lateinit var swaggerPassword: String

    private val exceptionHandlerFilter = ExceptionHandlerFilter()

    @Bean
    @Throws(Exception::class)
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        configureStateless(http)
        configureAccess(http)
        http.exceptionHandling { it.authenticationEntryPoint(customAuthenticationEntryPoint) }
            .addFilterBefore(JwtAuthenticationFilter(jwtProvider), UsernamePasswordAuthenticationFilter::class.java)
            .addFilterBefore(exceptionHandlerFilter, JwtAuthenticationFilter::class.java)

        return http.build()
    }

    private fun configureStateless(http: HttpSecurity) {
        http.csrf { it.disable() }
            .cors(Customizer.withDefaults())
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .formLogin { it.disable() }
            .httpBasic { it.disable() }
    }

    private fun configureAccess(http: HttpSecurity) {
        http.authorizeHttpRequests { requests ->
            requests.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/app/*/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/app/item/category").permitAll()
                .requestMatchers(HttpMethod.GET, "/app/item/hashtag").permitAll()
                .requestMatchers(*AUTH_URL).authenticated()
                .anyRequest().permitAll()
        }
    }

    @Bean
    @Order(1)
    @Throws(Exception::class)
    fun swaggerFilterChain(http: HttpSecurity): SecurityFilterChain {
        http.securityMatcher(*SWAGGER_URL)
            .csrf { it.disable() }
            .authorizeHttpRequests { it.anyRequest().authenticated() }
            .httpBasic(Customizer.withDefaults())

        return http.build()
    }

    @Bean
    fun userDetailsService(): InMemoryUserDetailsManager {
        val encodedPassword = passwordEncoder().encode(swaggerPassword)
        val user = User.withUsername(swaggerUser).password(encodedPassword).roles("SWAGGER").build()

        return InMemoryUserDetailsManager(user)
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder(8)
    }

    companion object {
        private val AUTH_URL = arrayOf(
            "/app/auth/auto-login", "/app/brand/recent", "/app/brand/recent/{brandId}",
            "/app/celeb/recent", "/app/celeb/recent/{celebId}", "/app/item/{ItemId}/like",
            "/app/item/temp", "/app/item/temp/{tempItemId}", "/app/user/celeb", "/app/user/profile", "/app/closet"
        )
        private val SWAGGER_URL = arrayOf("/swagger-ui/**", "/v3/api-docs/**")
    }
}
