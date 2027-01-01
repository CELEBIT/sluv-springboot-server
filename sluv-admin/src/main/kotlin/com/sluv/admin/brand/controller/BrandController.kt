package com.sluv.admin.brand.controller

import com.sluv.admin.brand.dto.request.BrandRegisterRequest
import com.sluv.admin.brand.service.BrandService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/admin/brand")
class BrandController(
    private val brandService: BrandService
) {
    @PostMapping("/self")
    fun saveBrand(@RequestBody request: BrandRegisterRequest): ResponseEntity<Void> {
        brandService.saveBrand(request)
        return ResponseEntity.ok().build()
    }
}
