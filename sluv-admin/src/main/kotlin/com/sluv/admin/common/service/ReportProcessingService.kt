package com.sluv.admin.common.service

import com.sluv.domain.alarm.enums.AlarmType
import com.sluv.domain.common.enums.ReportStatus
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserStatus
import com.sluv.domain.user.service.UserReportStackDomainService
import com.sluv.infra.alarm.firebase.FcmNotificationService
import java.time.LocalDateTime
import org.springframework.stereotype.Service

@Service
class ReportProcessingService(
    private val userReportStackDomainService: UserReportStackDomainService,
    private val fcmNotificationService: FcmNotificationService
) {
    fun processReport(reportedUser: User?, reporterUser: User?, content: String?, status: ReportStatus?) {
        if (status != ReportStatus.COMPLETE) {
            sendReportNotification(reporterUser, "신고가 기각되었습니다.", content)
            return
        }
        userReportStackDomainService.saveReportStack(reportedUser)
        sendReportNotification(reportedUser, "당신은 신고 당했습니다.", content)
        sendReportNotification(reporterUser, "신고가 접수 되었습니다.", content)
        blockReportedUser(reportedUser ?: throw NullPointerException())
    }

    private fun sendReportNotification(user: User?, title: String, content: String?) {
        val userId = user?.id ?: throw NullPointerException()
        fcmNotificationService.sendFCMNotification(userId, title, content, AlarmType.REPORT, null)
    }

    private fun blockReportedUser(reportedUser: User) {
        val oneMonthAgo = LocalDateTime.now().minusMonths(1)
        val reportCount = userReportStackDomainService.countByReportedAndCreatedAtAfter(reportedUser, oneMonthAgo)
        if (reportCount >= 3) {
            reportedUser.changeUserStatus(UserStatus.BLOCKED)
            fcmNotificationService.sendFCMNotification(
                reportedUser.id, "신고 누적으로 인한 계정정지 안내", "3회 이상 신고 누적으로 계정이 일시정지 됩니다.", AlarmType.REPORT, null,
            )
        }
    }
}
