package com.sluv.admin.catalog

import com.sluv.admin.brand.dto.response.BrandPageResponse
import com.sluv.admin.brand.dto.response.NewBrandResponse
import com.sluv.admin.brand.service.BrandService
import com.sluv.admin.brand.service.NewBrandService
import com.sluv.admin.celeb.dto.response.CelebCategoryResponse
import com.sluv.admin.celeb.dto.response.CelebPageResponse
import com.sluv.admin.celeb.dto.response.NewCelebPostDto
import com.sluv.admin.celeb.service.CelebCategoryService
import com.sluv.admin.celeb.service.CelebService
import com.sluv.admin.celeb.service.NewCelebService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/backoffice/catalog")
class CatalogQueryController(
    private val brands: BrandService,
    private val newBrands: NewBrandService,
    private val celebs: CelebService,
    private val newCelebs: NewCelebService,
    private val categories: CelebCategoryService
) {
    @GetMapping("/brand")
    fun brands(@RequestParam(required = false) keyword: String?, @RequestParam(defaultValue = "1") page: Int):
        BrandPageResponse {
        validate(page)
        return brands.findAllBrandResponsePage(normalize(keyword), page)
    }

    @GetMapping("/celeb")
    fun celebs(@RequestParam(required = false) keyword: String?, @RequestParam(defaultValue = "1") page: Int):
        CelebPageResponse {
        validate(page)
        return celebs.findAllCelebResponsePage(normalize(keyword), page)
    }

    @GetMapping("/new-brand")
    fun newBrands(): List<NewBrandResponse> = newBrands.findAllNewBrandRegisterDto()

    @GetMapping("/new-celeb")
    fun newCelebs(): List<NewCelebPostDto> = newCelebs.findAllNewCelebPostDto()

    @GetMapping("/celeb-categories")
    fun categories(): List<CelebCategoryResponse> {
        val result = ArrayList(categories.findAllAvailableCategory())
        result.add(0, CelebCategoryResponse.of(5L, "방송인"))
        result.add(1, CelebCategoryResponse.of(6L, "인플루언서"))
        return result
    }

    @ExceptionHandler(ResponseStatusException::class)
    fun invalidPage(exception: ResponseStatusException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(exception.statusCode).body(mapOf("message" to "페이지는 1 이상이어야 합니다."))

    private fun validate(page: Int) {
        if (page < 1) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be positive")
    }

    private fun normalize(keyword: String?): String? {
        if (keyword == null || keyword.all { Character.isWhitespace(it) }) return null
        return keyword.trim { it <= ' ' }
    }
}
