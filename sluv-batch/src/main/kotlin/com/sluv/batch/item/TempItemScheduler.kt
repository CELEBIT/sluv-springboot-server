package com.sluv.batch.item

import com.sluv.domain.item.service.TempItemDomainService
import java.util.Calendar
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class TempItemScheduler(
    private val tempItemDomainService: TempItemDomainService
) {
    private val log = LoggerFactory.getLogger(TempItemScheduler::class.java)

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    fun deleteExpiredTempItem() {
        log.info("Expired Temp Delete Item Time: {}", Calendar.getInstance().time)
        log.info("Expired Temp Delete Item")
        tempItemDomainService.deleteAllByExpiredDate(90)
    }
}
