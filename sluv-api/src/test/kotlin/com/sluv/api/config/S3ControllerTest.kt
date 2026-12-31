package com.sluv.api.config

import com.sluv.api.common.image.AWSS3Controller
import com.sluv.infra.s3.AWSS3Service
import com.sluv.infra.s3.ImgExtension
import com.sluv.infra.s3.PreSingedUrlResDto
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.Mockito.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@WebMvcTest(controllers = [AWSS3Controller::class])
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class S3ControllerTest {
    @Autowired
    private lateinit var mvc: MockMvc
    @MockitoBean
    private lateinit var s3: AWSS3Service

    @ParameterizedTest
    @ValueSource(strings = ["user", "item", "question", "comment", "closet"])
    fun forwardsUploadKind(kind: String) {
        // given
        stubUploads()
        // when
        mvc.perform(post("/app/s3/pre-signed-url/" + kind).param("imgExtension", "PNG"))
            // then
            .andExpect(status().isOk()).andExpect(jsonPath("$.isSuccess").value(true))
            .andExpect(jsonPath("$.result.key").value("key"))
    }

    @Test
    fun missingExtensionKeepsLegacyError() {
        // given
        val path = "/app/s3/pre-signed-url/user"
        // when
        mvc.perform(post(path))
            // then
            .andExpect(status().isInternalServerError()).andExpect(jsonPath("$.code").value(5000))
        verifyNoInteractions(s3)
    }

    @Test
    fun invalidExtensionKeepsLegacyError() {
        // given
        val path = "/app/s3/pre-signed-url/user"
        // when
        mvc.perform(post(path).param("imgExtension", "invalid"))
            // then
            .andExpect(status().isInternalServerError()).andExpect(jsonPath("$.code").value(5000))
        verifyNoInteractions(s3)
    }

    private fun stubUploads() {
        val response = PreSingedUrlResDto("https://example.test/upload", "key")
        `when`(s3.forUserProfile(ImgExtension.PNG)).thenReturn(response)
        `when`(s3.forItem(ImgExtension.PNG)).thenReturn(response)
        `when`(s3.forCommunityPost(ImgExtension.PNG)).thenReturn(response)
        `when`(s3.forCommunityComment(ImgExtension.PNG)).thenReturn(response)
        `when`(s3.forCloset(ImgExtension.PNG)).thenReturn(response)
    }
}
