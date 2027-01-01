package com.sluv.admin.router.brand

import com.sluv.admin.brand.service.BrandService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
@RequestMapping("/admin")
class BrandRouter(
    private val brandService: BrandService
) {
    @GetMapping("/brands")
    fun getBrandListPage(model: Model, @RequestParam("keyword") keyword: String?, @RequestParam("page") page: Int?):
        String {
        val brandPage = brandService.findAllBrandResponsePage(keyword, page)
        model.addAttribute("brands", brandPage.content)
        model.addAttribute("pageNumber", brandPage.pageNumber)
        model.addAttribute("totalPageSize", brandPage.totalPageSize)
        model.addAttribute("keyword", keyword)
        return "brand/brands"
    }

    @GetMapping("/brand-register")
    fun getBrandRegisterPage(model: Model): String {
        return "brand/brandRegister"
    }
}
