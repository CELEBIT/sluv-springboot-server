package com.sluv.admin.celeb.controller

import com.sluv.admin.celeb.dto.request.CelebSelfPostRequest
import com.sluv.admin.celeb.service.CelebService
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping

@Controller
@RequestMapping("/admin/celeb")
class CelebController(
    private val celebService: CelebService
) {
    @PostMapping("/self")
    fun saveCeleb(@RequestBody request: CelebSelfPostRequest): ResponseEntity<Void> {
        System.out.println(request.toString())
        celebService.saveCeleb(request)
        return ResponseEntity.ok().build()
    }
}
