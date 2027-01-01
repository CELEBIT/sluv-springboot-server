package com.sluv.admin.management

import com.sluv.admin.management.dto.request.ManagementEditRequest
import com.sluv.admin.management.dto.response.ManagementDetail
import com.sluv.admin.management.dto.response.ManagementListing
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/backoffice/manage")
class ManagementController(
    private val service: ManagementService
) {
    @GetMapping("/{kind}")
    fun list(
        @PathVariable kind: String,
        @RequestParam(required = false) keyword: String?,
        @RequestParam(required = false) status: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ManagementListing = service.list(kind, keyword, status, page, size)

    @GetMapping("/{kind}/{id}")
    fun detail(@PathVariable kind: String, @PathVariable id: Long): ManagementDetail = service.detail(kind, id)

    @PatchMapping("/{kind}/{id}")
    fun edit(@PathVariable kind: String, @PathVariable id: Long, @RequestBody request: ManagementEditRequest):
        ManagementDetail = service.edit(kind, id, request)

    @ExceptionHandler(ResponseStatusException::class)
    fun invalid(error: ResponseStatusException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(error.statusCode).body(mapOf("message" to (error.reason ?: "요청을 확인해주세요.")))
}
