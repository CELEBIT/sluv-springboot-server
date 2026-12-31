package com.sluv.api

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest(properties = [
    "spring.datasource.url=jdbc:h2:mem:api-context;MODE=MySQL;NON_KEYWORDS=USER;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
])
class ApiApplicationTests {
    @Test
    fun contextLoads() {
        // given: SpringBootTest의 테스트용 H2 설정
        // when: Spring 테스트 프레임워크가 애플리케이션 컨텍스트를 로딩함
        // then: 컨텍스트 생성에 실패하면 테스트가 실패함
    }
}
