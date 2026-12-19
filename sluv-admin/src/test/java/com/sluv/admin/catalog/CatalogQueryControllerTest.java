package com.sluv.admin.catalog;

import com.sluv.admin.brand.dto.BrandPageResponse;
import com.sluv.admin.brand.service.BrandService;
import com.sluv.admin.brand.service.NewBrandService;
import com.sluv.admin.celeb.dto.CelebPageResponse;
import com.sluv.admin.celeb.service.CelebService;
import com.sluv.admin.celeb.service.CelebCategoryService;
import com.sluv.admin.celeb.service.NewCelebService;
import com.sluv.admin.config.security.SpringSecurityConfig;
import java.util.ArrayList;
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
@ContextConfiguration(classes={CatalogQueryController.class, SpringSecurityConfig.class})
class CatalogQueryControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean BrandService brands;
    @MockitoBean NewBrandService newBrands;
    @MockitoBean CelebService celebs;
    @MockitoBean NewCelebService newCelebs;
    @MockitoBean CelebCategoryService categories;
    @MockitoBean UserDetailsService users;

    @Test void anonymousCannotQueryCatalog() throws Exception {
        mvc.perform(get("/backoffice/catalog/brand")).andExpect(status().isUnauthorized());
        verifyNoInteractions(brands);
    }
    @Test @WithMockUser void blankKeywordBecomesUnfilteredAndPageIsOneBased() throws Exception {
        when(brands.findAllBrandResponsePage(null,1)).thenReturn(BrandPageResponse.of(0,0,List.of()));
        mvc.perform(get("/backoffice/catalog/brand").param("keyword","  "))
                .andExpect(status().isOk()).andExpect(jsonPath("$.pageNumber").value(1))
                .andExpect(jsonPath("$.content").isEmpty());
        verify(brands).findAllBrandResponsePage(null,1);
    }
    @Test @WithMockUser void trimmedKeywordAndPageReachExistingService() throws Exception {
        when(celebs.findAllCelebResponsePage("test",2)).thenReturn(CelebPageResponse.of(1,3,List.of()));
        mvc.perform(get("/backoffice/catalog/celeb").param("keyword"," test ").param("page","2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.pageNumber").value(2));
        verify(celebs).findAllCelebResponsePage("test",2);
    }
    @Test @WithMockUser void invalidPagesFailBeforeQuerying() throws Exception {
        mvc.perform(get("/backoffice/catalog/brand").param("page","0")).andExpect(status().isBadRequest());
        verifyNoInteractions(brands);
    }
    @Test @WithMockUser void categoriesKeepExistingSpecialOptionsWithoutMutatingServiceList() throws Exception {
        var source = new ArrayList<com.sluv.admin.celeb.dto.CelebCategoryResponse>();
        when(categories.findAllAvailableCategory()).thenReturn(source);
        mvc.perform(get("/backoffice/catalog/celeb-categories"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].celebCategoryId").value(5))
                .andExpect(jsonPath("$[1].celebCategoryId").value(6));
        org.junit.jupiter.api.Assertions.assertTrue(source.isEmpty());
    }
}
