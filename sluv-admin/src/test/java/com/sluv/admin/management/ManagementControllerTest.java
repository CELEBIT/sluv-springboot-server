package com.sluv.admin.management;

import com.sluv.admin.config.security.SpringSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;

@WebMvcTest
@ContextConfiguration(classes={ManagementController.class,SpringSecurityConfig.class})
class ManagementControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean ManagementService service;
    @MockitoBean UserDetailsService users;
    @Test void anonymousCannotReadOrEditRecords() throws Exception {
        mvc.perform(get("/backoffice/manage/item/1")).andExpect(status().isUnauthorized());
        mvc.perform(patch("/backoffice/manage/member/1").contentType("application/json").content("{\"version\":\"v1\",\"fields\":{\"nickname\":\"test\"}}" )).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }
    @Test @WithMockUser void staleRecordReturns409() throws Exception {
        when(service.edit(eq("brand"),eq(1L),any())).thenThrow(new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,"최신 정보를 다시 불러와주세요."));
        mvc.perform(patch("/backoffice/manage/brand/1").contentType("application/json").content("{\"version\":\"old\",\"fields\":{\"krName\":\"test\"}}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("최신 정보를 다시 불러와주세요."));
    }
}
