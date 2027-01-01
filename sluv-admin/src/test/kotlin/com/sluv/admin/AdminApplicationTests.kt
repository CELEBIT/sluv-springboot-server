package com.sluv.admin

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest(properties = [
    "spring.datasource.url=jdbc:h2:mem:admin-context;MODE=MySQL;NON_KEYWORDS=USER;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
])
class AdminApplicationTests {
    @Test
    fun contextLoads() {
        // given: 기존 H2 관리자 애플리케이션 설정
        // when: SpringBootTest가 컨텍스트를 초기화함
        // then: 예외 없이 테스트에 진입함
    }
}
