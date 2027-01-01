package com.sluv.admin.review

import com.sluv.admin.review.dto.response.ReviewContextPage
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/backoffice/review-context")
class ReviewContextController(
    private val service: ReviewContextService
) {
    @GetMapping("/catalog/{kind}/{id}")
    fun catalog(
        @PathVariable kind: String,
        @PathVariable id: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
    ):
        ReviewContextPage {
        if (id < 1) throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        return service.catalog(kind, id, page, size)
    }

    @GetMapping("/report/{kind}/{id}")
    fun report(@PathVariable kind: String, @PathVariable id: Long): ReviewContextPage = service.report(kind, id)

    @ExceptionHandler(ResponseStatusException::class)
    fun invalid(error: ResponseStatusException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(error.statusCode).body(mapOf("message" to (error.reason ?: "조회 조건이 올바르지 않습니다.")))
}
