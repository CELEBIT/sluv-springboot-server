package com.sluv.admin.management

import com.sluv.admin.review.ReviewContextService
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.persistence.autoconfigure.EntityScan
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Profile

@Configuration(proxyBeanMethods = false)
@Profile("management-persistence-test")
@EnableAutoConfiguration
@EntityScan("com.sluv.domain")
@Import(ManagementService::class, ReviewContextService::class)
class ManagementPersistenceConfig
