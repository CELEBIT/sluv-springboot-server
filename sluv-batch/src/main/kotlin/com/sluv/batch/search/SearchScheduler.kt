package com.sluv.batch.search

import com.sluv.domain.search.service.SearchDataDomainService
import com.sluv.domain.search.service.SearchRankDomainService
import java.util.Calendar
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class SearchScheduler(
    private val searchDataDomainService: SearchDataDomainService,
    private val searchRankDomainService: SearchRankDomainService
) {
    private val log = LoggerFactory.getLogger(SearchScheduler::class.java)

    @Transactional
    @Scheduled(cron = "0 0 17 * * *")
    fun updateSearchRank() {
        log.info("SearchRank Update Time: {}", Calendar.getInstance().time)
        log.info("Delete Old SearchRank Data")
        searchRankDomainService.deleteAllSearchRank()

        log.info("Get SearchData. Time: {}", Calendar.getInstance().time)
        val rankings = searchDataDomainService.getTopData()

        log.info("Save SearchRank. Time: {}", Calendar.getInstance().time)
        searchRankDomainService.saveAllSearchRank(rankings)
    }
}
