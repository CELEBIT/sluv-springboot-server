package com.sluv.admin.router.brand

import com.sluv.admin.brand.service.NewBrandService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
@RequestMapping("/admin")
class NewBrandRouter(
    private val newBrandService: NewBrandService
) {
    @GetMapping("/new-brands")
    fun getNewBrandListPage(model: Model): String {
        val newBrands = newBrandService.findAllNewBrandRegisterDto()
        model.addAttribute("newBrands", newBrands)
        return "brand/newBrands"
    }

    @GetMapping("/new-brand-register")
    fun getNewBrandRegisterPage(model: Model, @RequestParam("newBrandId") newBrandId: Long): String {
        val newBrand = newBrandService.findByNewBrandId(newBrandId)
        model.addAttribute("newBrandId", newBrand.newBrandId)
        model.addAttribute("name", newBrand.name)
        model.addAttribute("createdAt", newBrand.createdAt)
        return "brand/newBrandRegister"
    }
}
