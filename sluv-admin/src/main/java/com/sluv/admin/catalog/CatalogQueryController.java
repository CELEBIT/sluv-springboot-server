package com.sluv.admin.catalog;

import com.sluv.admin.brand.dto.*;
import com.sluv.admin.brand.service.*;
import com.sluv.admin.celeb.dto.*;
import com.sluv.admin.celeb.service.*;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/backoffice/catalog")
@RequiredArgsConstructor
public class CatalogQueryController {
    private final BrandService brands;
    private final NewBrandService newBrands;
    private final CelebService celebs;
    private final NewCelebService newCelebs;
    private final CelebCategoryService categories;

    @GetMapping("/brand")
    public BrandPageResponse brands(@RequestParam(required = false) String keyword,
                                   @RequestParam(defaultValue = "1") int page) {
        validate(page);
        return brands.findAllBrandResponsePage(normalize(keyword), page);
    }
    @GetMapping("/celeb")
    public CelebPageResponse celebs(@RequestParam(required = false) String keyword,
                                   @RequestParam(defaultValue = "1") int page) {
        validate(page);
        return celebs.findAllCelebResponsePage(normalize(keyword), page);
    }
    @GetMapping("/new-brand")
    public List<NewBrandResponse> newBrands() { return newBrands.findAllNewBrandRegisterDto(); }
    @GetMapping("/new-celeb")
    public List<NewCelebPostDto> newCelebs() { return newCelebs.findAllNewCelebPostDto(); }
    @GetMapping("/celeb-categories")
    public List<CelebCategoryResponse> categories() {
        var result = new ArrayList<>(categories.findAllAvailableCategory());
        result.add(0, CelebCategoryResponse.of(5L, "방송인"));
        result.add(1, CelebCategoryResponse.of(6L, "인플루언서"));
        return result;
    }
    @ExceptionHandler(ResponseStatusException.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, String>> invalidPage(ResponseStatusException exception) {
        return org.springframework.http.ResponseEntity.status(exception.getStatusCode())
                .body(java.util.Map.of("message", "페이지는 1 이상이어야 합니다."));
    }
    private void validate(int page) {
        if (page < 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be positive");
    }
    private String normalize(String keyword) { return keyword == null || keyword.isBlank() ? null : keyword.trim(); }
}
