package com.sluv.admin.router.celeb

import com.sluv.admin.celeb.dto.response.CelebCategoryResponse
import com.sluv.admin.celeb.service.CelebCategoryService
import com.sluv.admin.celeb.service.CelebService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
@RequestMapping("/admin")
class CelebRouter(
    private val celebService: CelebService,
    private val celebCategoryService: CelebCategoryService
) {
    @GetMapping("/celebs")
    fun getCelebListPage(model: Model, @RequestParam("keyword") keyword: String?, @RequestParam("page") page: Int?):
        String {
        val celebPage = celebService.findAllCelebResponsePage(keyword, page)
        model.addAttribute("celebs", celebPage.content)
        model.addAttribute("pageNumber", celebPage.pageNumber)
        model.addAttribute("totalPageSize", celebPage.totalPageSize)
        model.addAttribute("keyword", keyword)
        return "celeb/celebs"
    }

    @GetMapping("/celeb-register")
    fun getCelebRegisterPage(model: Model): String {
        val celebCategories = celebCategoryService.findAllAvailableCategory()
        celebCategories.add(0, CelebCategoryResponse.of(5L, "방송인"))
        celebCategories.add(1, CelebCategoryResponse.of(6L, "인플루언서"))
        model.addAttribute("celebCategories", celebCategories)
        model.addAttribute("celebCategorySize", celebCategories.size)
        return "celeb/celebRegister"
    }
}
