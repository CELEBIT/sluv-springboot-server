package com.sluv.admin.router.celeb

import com.sluv.admin.celeb.dto.response.CelebCategoryResponse
import com.sluv.admin.celeb.service.CelebCategoryService
import com.sluv.admin.celeb.service.NewCelebService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
@RequestMapping("/admin")
class NewCelebRoute(
    private val newCelebService: NewCelebService,
    private val celebCategoryService: CelebCategoryService
) {
    @GetMapping("/new-celebs")
    fun testMap(model: Model): String {
        val newCelebs = newCelebService.findAllNewCelebPostDto()
        model.addAttribute("newCelebs", newCelebs)
        return "celeb/newCelebs"
    }

    @GetMapping("/new-celeb-register")
    fun celebPostPage(model: Model, @RequestParam("newCelebId") newCelebId: Long): String {
        val newCeleb = newCelebService.findByNewCelebId(newCelebId)
        val celebCategories = celebCategoryService.findAllAvailableCategory()
        celebCategories.add(0, CelebCategoryResponse.of(5L, "방송인"))
        celebCategories.add(1, CelebCategoryResponse.of(6L, "인플루언서"))
        model.addAttribute("celebCategories", celebCategories)
        model.addAttribute("newCelebId", newCeleb.newCelebId)
        model.addAttribute("name", newCeleb.name)
        model.addAttribute("createdAt", newCeleb.createdAt)
        return "celeb/newCelebRegister"
    }
}
