package com.sluv.api.migration.spring

import org.springframework.boot.test.context.TestComponent
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronizationManager

@TestComponent
@Service
@Transactional
class KotlinTransactionalProbe(
    private val jdbcTemplate: JdbcTemplate,
) {
    fun isDatabaseAvailable(): Boolean {
        val result = jdbcTemplate.queryForObject("select 1", Int::class.javaObjectType)

        return result == 1
    }

    fun record(label: String): Boolean {
        val isTransactionActive = TransactionSynchronizationManager.isActualTransactionActive()

        jdbcTemplate.update("insert into migration_probe (label) values (?)", label)

        return isTransactionActive
    }

    fun recordThenFail(label: String) {
        jdbcTemplate.update("insert into migration_probe (label) values (?)", label)

        throw IllegalStateException("rollback requested")
    }
}
