package com.sluv.admin.celeb.controller

import com.sluv.admin.celeb.dto.request.NewCelebChangeRequest
import com.sluv.admin.celeb.dto.request.NewCelebSelfPostRequest
import com.sluv.admin.celeb.service.NewCelebService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/admin/new-celeb")
class NewCelebController(
    private val newCelebService: NewCelebService
) {
    @PostMapping("/change")
    fun changeNewCeleb(@RequestBody request: NewCelebChangeRequest): ResponseEntity<Void> {
        newCelebService.changeNewCelebToCeleb(request)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/self")
    fun selfPostNewCeleb(@RequestBody request: NewCelebSelfPostRequest): ResponseEntity<String> {
        newCelebService.registerNewCelebToCeleb(request)
        return ResponseEntity.ok().body("hi")
    }
}
