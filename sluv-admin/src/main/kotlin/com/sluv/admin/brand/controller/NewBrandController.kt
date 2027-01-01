package com.sluv.admin.brand.controller

import com.sluv.admin.brand.dto.request.NewBrandChangeRequest
import com.sluv.admin.brand.dto.request.NewBrandRegisterRequest
import com.sluv.admin.brand.service.NewBrandService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/admin/new-brand")
class NewBrandController(
    private val newBrandService: NewBrandService
) {
    @PostMapping("/change")
    fun changeNewBrand(@RequestBody request: NewBrandChangeRequest): ResponseEntity<Void> {
        newBrandService.changeNewBrandToBrand(request)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/self")
    fun registerNewBrand(@RequestBody request: NewBrandRegisterRequest): ResponseEntity<Void> {
        newBrandService.registerNewBrandToBrand(request)
        return ResponseEntity.ok().build()
    }
}
