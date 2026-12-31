package com.sluv.api.domain.item.controller

import com.sluv.api.item.controller.ItemController
import com.sluv.api.item.dto.response.ItemDetailResDto
import com.sluv.api.item.service.ItemService
import com.sluv.domain.item.exception.ItemNotFoundException
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultHandlers.print
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(controllers = [ItemController::class])
@ActiveProfiles("test")
class ItemControllerTest {
    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var itemService: ItemService

    @Test
    @DisplayName("아이템 상세조회")
    @WithMockUser("1")
    fun getItemDetail() {
        // given
        val userId = 1L
        val itemId = 100L
        val response = sampleDetailResponse()
        whenever(itemService.getItemDetail(userId, itemId)).thenReturn(response)

        // when
        val result = requestItemDetail(itemId)

        // then
        assertItemDetail(result)
    }

    @Test
    @DisplayName("비회원 아이템 상세조회")
    @WithMockUser(username = "anonymousUser")
    fun getItemDetail_NonLogin() {
        // given
        val itemId = 100L
        val response = sampleDetailResponse()
        whenever(itemService.getItemDetail(null, itemId)).thenReturn(response)

        // when
        val result = requestItemDetail(itemId)

        // then
        assertItemDetail(result)
    }

    @Test
    @DisplayName("존재하지 않는 아이템 조회 시 예외 발생")
    @WithMockUser(username = "anonymousUser")
    fun getItemDetail_ItemNotFound() {
        // given
        val itemId = 999L
        whenever(itemService.getItemDetail(null, itemId)).thenThrow(ItemNotFoundException())

        // when
        val result = requestItemDetail(itemId)

        // then
        result.andExpect(status().isBadRequest)
    }

    private fun sampleDetailResponse(): ItemDetailResDto {
        val response = ItemDetailResDto()
        response.itemName = "test item"
        response.viewNum = 100L
        response.likeNum = 50

        return response
    }

    private fun requestItemDetail(itemId: Long): ResultActions {
        val request = get("/app/item/{itemId}", itemId).contentType(MediaType.APPLICATION_JSON)

        return mockMvc.perform(request).andDo(print())
    }

    private fun assertItemDetail(result: ResultActions) {
        result.andExpect(status().isOk)
            .andExpect(jsonPath("$.isSuccess").value(true))
            .andExpect(jsonPath("$.result.itemName").value("test item"))
            .andExpect(jsonPath("$.result.viewNum").value(100L))
            .andExpect(jsonPath("$.result.likeNum").value(50))
    }
}
