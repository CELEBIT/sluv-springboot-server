package com.sluv.admin.common.image

import com.sluv.admin.common.response.SuccessDataResponse
import com.sluv.infra.s3.AWSS3Service
import com.sluv.infra.s3.ImgExtension
import com.sluv.infra.s3.PreSingedUrlResDto
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/admin/s3/pre-signed-url")
class AWSS3Controller(
    private val awss3Service: AWSS3Service
) {
    @PostMapping("/brand")
    fun getUserProfileUrl(@RequestParam("name") name: String, @RequestParam("imgExtension") imgExtension: ImgExtension):
        ResponseEntity<SuccessDataResponse<PreSingedUrlResDto>> {
        val response = awss3Service.forBrandImage(name, imgExtension)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }
}
