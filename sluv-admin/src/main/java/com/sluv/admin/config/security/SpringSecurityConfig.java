package com.sluv.admin.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/*
 * Spring Security 설정 파일
 */

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
@RequiredArgsConstructor
public class SpringSecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        RequestMatcher jsonRequest = request -> request.getRequestURI().startsWith("/backoffice/")
                || (request.getHeader("Accept") != null && request.getHeader("Accept").contains("application/json"));
        http
                .authorizeHttpRequests((request) -> request // 허용 범위 설정
                        .requestMatchers("/admin/login").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exceptions -> exceptions.defaultAuthenticationEntryPointFor(
                        (request, response, exception) -> {
                            response.setStatus(401);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"isSuccess\":false,\"message\":\"로그인이 필요합니다.\"}");
                        }, jsonRequest)
                        .defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/admin/login"), request -> true))
                .csrf(csrf -> csrf.disable())
                .cors(org.springframework.security.config.Customizer.withDefaults())
                .formLogin(formLogin -> {
                    formLogin.loginPage("/admin/login")
                            .defaultSuccessUrl("/admin/home", true)
                            .failureUrl("/admin/login?error=true")
                            .usernameParameter("email")
                            .passwordParameter("password")
                            .loginProcessingUrl("/admin/login-process")
                            .successHandler((request, response, authentication) -> {
                                if (jsonRequest.matches(request)) {
                                    response.setContentType("application/json;charset=UTF-8");
                                    response.getWriter().write("{\"isSuccess\":true}");
                                } else response.sendRedirect(request.getContextPath() + "/admin/home");
                            })
                            .failureHandler((request, response, exception) -> {
                                if (jsonRequest.matches(request)) {
                                    response.setStatus(401);
                                    response.setContentType("application/json;charset=UTF-8");
                                    response.getWriter().write("{\"isSuccess\":false,\"message\":\"이메일 또는 비밀번호를 확인해주세요.\"}");
                                } else response.sendRedirect(request.getContextPath() + "/admin/login?error=true");
                            });
                })
                .logout(logout -> {
                    logout.logoutUrl("/admin/logout-process")
                            .logoutSuccessHandler((request, response, authentication) -> {
                                if (jsonRequest.matches(request)) {
                                    response.setContentType("application/json;charset=UTF-8");
                                    response.getWriter().write("{\"isSuccess\":true}");
                                } else response.sendRedirect(request.getContextPath() + "/admin/login?logout");
                            });
                })
                .httpBasic(basic -> basic.disable());
//                .sessionManagement((session) -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // 비밀번호 암호화 방식
    }


}
