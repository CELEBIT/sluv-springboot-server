package com.sluv.api.migration.spring;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KotlinSpringTransactionCompatibilityTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(KotlinSpringTestConfiguration.class);

    @Test
    @DisplayName("Kotlin 빈에 생성자로 의존성을 주입하고 클래스 프록시를 적용한다")
    void injectsDependencyAndCreatesClassProxy() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            KotlinTransactionalProbe probe = context.getBean(KotlinTransactionalProbe.class);

            assertThat(AopUtils.isCglibProxy(probe)).isTrue();
            assertThat(probe.isDatabaseAvailable()).isTrue();
        });
    }

    @Test
    @DisplayName("Kotlin 빈 호출 시 트랜잭션을 활성화하고 정상 저장을 커밋한다")
    void activatesTransactionAndCommits() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            KotlinTransactionalProbe probe = context.getBean(KotlinTransactionalProbe.class);
            JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);

            boolean isTransactionActive = probe.record("committed");
            Long count = jdbcTemplate.queryForObject("select count(*) from migration_probe", Long.class);

            assertThat(isTransactionActive).isTrue();
            assertThat(count).isEqualTo(1L);
        });
    }

    @Test
    @DisplayName("Kotlin 빈이 저장 후 예외를 던지면 실제 데이터를 롤백한다")
    void rollsBackInsertOnRuntimeException() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            KotlinTransactionalProbe probe = context.getBean(KotlinTransactionalProbe.class);
            JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);

            assertThatThrownBy(() -> probe.recordThenFail("rolled-back"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("rollback requested");
            Long count = jdbcTemplate.queryForObject("select count(*) from migration_probe", Long.class);

            assertThat(count).isZero();
        });
    }
}
