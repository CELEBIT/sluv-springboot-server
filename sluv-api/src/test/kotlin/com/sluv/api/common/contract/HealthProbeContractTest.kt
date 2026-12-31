package com.sluv.api.common.contract

import com.sluv.api.common.elb.ElasticBeanstalkController
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class HealthProbeContractTest {
    @Test
    fun healthProbeReturnsExistingStatusObject() {
        // given
        val controller = ElasticBeanstalkController()
        // when
        val response = controller.elasticBeanstalkOK()
        // then
        assertEquals(200, response.value())
    }
}
