package com.sluv.batch

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.scheduling.TaskScheduler
import org.springframework.test.context.bean.override.mockito.MockitoBean

@SpringBootTest(
    properties = [
        "spring.datasource.url=jdbc:h2:mem:batch-context;MODE=MySQL;NON_KEYWORDS=USER;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    ],
)
class BatchApplicationTests {
    @field:MockitoBean
    private lateinit var taskScheduler: TaskScheduler

    @Test
    fun contextLoads() {
        // given: H2와 실제 작업 실행을 막는 TaskScheduler mock
        // when: SpringBootTest가 배치 애플리케이션 컨텍스트를 구성함
        // then: 컨텍스트 초기화 예외 없이 테스트에 진입함
    }
}
