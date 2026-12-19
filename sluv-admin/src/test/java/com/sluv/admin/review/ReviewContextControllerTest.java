package com.sluv.admin.review;

import com.sluv.admin.config.security.SpringSecurityConfig;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
@ContextConfiguration(classes={ReviewContextController.class,SpringSecurityConfig.class})
class ReviewContextControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean ReviewContextService service;
    @MockitoBean UserDetailsService users;
    @Test void anonymousCannotReadDraftsOrReports() throws Exception {
        mvc.perform(get("/backoffice/review-context/catalog/celeb/21")).andExpect(status().isUnauthorized());
        mvc.perform(get("/backoffice/review-context/report/comment/23")).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }
    @Test @WithMockUser void catalogPassesPaginationAndReturnsNotice() throws Exception {
        when(service.catalog("brand",31,2,10)).thenReturn(new ReviewContextService.ContextPage(List.of(),2,false,20,"현재 연결된 글"));
        mvc.perform(get("/backoffice/review-context/catalog/brand/31").param("page","2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.totalElements").value(20)).andExpect(jsonPath("$.notice").value("현재 연결된 글"));
    }
    @Test @WithMockUser void missingReportReturnsReadableNotFound() throws Exception {
        when(service.report("item",99)).thenThrow(new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"대상을 찾을 수 없습니다."));
        mvc.perform(get("/backoffice/review-context/report/item/99"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.message").value("대상을 찾을 수 없습니다."));
    }
}
