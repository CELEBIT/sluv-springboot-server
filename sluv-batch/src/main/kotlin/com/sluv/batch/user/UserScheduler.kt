package com.sluv.batch.user

import com.sluv.domain.user.entity.User
import com.sluv.domain.user.repository.UserRepository
import java.util.Calendar
import java.util.Collections
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class UserScheduler(
    private val userRepository: UserRepository
) {
    private val log = LoggerFactory.getLogger(UserScheduler::class.java)

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    fun replaceDeletedUserData() {
        log.info("Deleted User Data Replace Time: {}", Calendar.getInstance().time)
        val users = userRepository.getDeletedUsersAfter7Days()
        val deletedUsers = Collections.unmodifiableList(users.map { user -> User.toDeletedUser(user) })
        userRepository.saveAll(deletedUsers)
    }
}
