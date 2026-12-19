package com.sluv.admin.session;

import com.sluv.admin.config.security.SpringSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
@ContextConfiguration(classes = {SessionController.class, SpringSecurityConfig.class})
class SessionControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean UserDetailsService users;

    @Test void anonymousApiReceivesJsonInsteadOfLoginHtml() throws Exception {
        mvc.perform(get("/backoffice/session").accept("application/json"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.isSuccess").value(false));
    }
    @Test void legacyPageStillRedirectsToLogin() throws Exception {
        mvc.perform(get("/admin/home")).andExpect(status().is3xxRedirection());
    }
    @Test @WithMockUser(username="operator@sluv.co.kr")
    void authenticatedSessionReturnsIdentity() throws Exception {
        mvc.perform(get("/backoffice/session").accept("application/json"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("operator@sluv.co.kr"))
                .andExpect(jsonPath("$.searchEnabled").doesNotExist());
    }
    @Test void jsonLoginSucceedsWithoutRedirectAndCreatesUsableSession() throws Exception {
        when(users.loadUserByUsername("admin@sluv.co.kr")).thenReturn(User.withUsername("admin@sluv.co.kr")
                .password(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("secret")).authorities("USER").build());
        var result = mvc.perform(post("/admin/login-process").accept("application/json")
                        .param("email","admin@sluv.co.kr").param("password","secret"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.isSuccess").value(true)).andReturn();
        mvc.perform(get("/backoffice/session").session((org.springframework.mock.web.MockHttpSession)result.getRequest().getSession()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("admin@sluv.co.kr"));
    }
    @Test void jsonBadCredentialsReturnsUnauthorized() throws Exception {
        when(users.loadUserByUsername("admin@sluv.co.kr")).thenReturn(User.withUsername("admin@sluv.co.kr")
                .password(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("secret")).authorities("USER").build());
        mvc.perform(post("/admin/login-process").accept("application/json")
                        .param("email","admin@sluv.co.kr").param("password","wrong"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.isSuccess").value(false));
    }
    @Test @WithMockUser void jsonLogoutDoesNotRedirect() throws Exception {
        mvc.perform(post("/admin/logout-process").accept("application/json"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.isSuccess").value(true));
    }
}
