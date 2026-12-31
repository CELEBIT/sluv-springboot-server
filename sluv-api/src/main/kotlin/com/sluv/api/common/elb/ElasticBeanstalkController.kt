package com.sluv.api.common.elb

import org.springframework.http.HttpStatusCode
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class ElasticBeanstalkController {

    @GetMapping("/")
    fun elasticBeanstalkOK(): HttpStatusCode {
        return HttpStatusCode.valueOf(200)
    }
}
