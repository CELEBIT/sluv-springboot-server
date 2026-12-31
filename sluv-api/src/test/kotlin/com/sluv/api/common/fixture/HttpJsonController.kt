package com.sluv.api.common.fixture

import com.sluv.api.common.response.SuccessDataResponse
import jakarta.validation.Valid
import org.springframework.boot.test.context.TestComponent
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@TestComponent
@RestController
class HttpJsonController {
    @PostMapping("/_test/contracts/json")
    fun echo(@Valid @RequestBody request: HttpJsonRequest): SuccessDataResponse<HttpJsonRequest> {
        return SuccessDataResponse.from(request)
    }
}
