package com.sluv.api.migration.json;

import com.sluv.api.common.response.SuccessDataResponse;
import jakarta.validation.Valid;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@TestComponent
@RestController
class JsonCompatibilityController {

    @PostMapping("/_migration/json/java")
    SuccessDataResponse<JavaJsonRequest> echoJava(@Valid @RequestBody JavaJsonRequest request) {
        return SuccessDataResponse.from(request);
    }

    @PostMapping("/_migration/json/kotlin")
    SuccessDataResponse<KotlinJsonRequest> echoKotlin(@Valid @RequestBody KotlinJsonRequest request) {
        return SuccessDataResponse.from(request);
    }
}
