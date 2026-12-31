package com.sluv.api.domain.user.service

import com.sluv.api.fixture.UserFixture.구글_유저_생성
import com.sluv.api.fixture.UserFixture.카카오_유저_생성
import com.sluv.api.user.dto.request.UserReportReqDto
import com.sluv.api.user.service.UserReportService
import com.sluv.domain.user.enums.UserReportReason
import com.sluv.domain.user.service.UserDomainService
import com.sluv.domain.user.service.UserReportDomainService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class UserReportServiceTest {
    @InjectMocks lateinit var userReportService: UserReportService
    @Mock lateinit var userDomainService: UserDomainService
    @Mock lateinit var userReportDomainService: UserReportDomainService

    @Test fun postUserReportTest() {
        // given
        val user = 카카오_유저_생성().toBuilder().id(1L).build()
        val target = 구글_유저_생성().toBuilder().id(2L).build()
        whenever(userDomainService.findById(eq(user.id))).thenReturn(user)
        whenever(userDomainService.findById(eq(target.id))).thenReturn(target)
        whenever(userReportDomainService.findExistence(eq(user), eq(target))).thenReturn(false)
        val request = UserReportReqDto(UserReportReason.BAD_MANNER, "욕해요")
        // when
        userReportService.postUserReport(user.id, target.id, request)
        // then
        verify(userReportDomainService).saveUserReport(eq(user), eq(target), eq(request.reason), eq(request.content))
    }
}
