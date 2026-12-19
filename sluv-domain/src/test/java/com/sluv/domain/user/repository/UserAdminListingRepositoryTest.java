package com.sluv.domain.user.repository;

import com.sluv.domain.config.TestConfig;
import com.sluv.domain.user.entity.*;
import com.sluv.domain.user.enums.*;
import com.sluv.domain.common.enums.ReportStatus;
import com.sluv.domain.auth.enums.SnsType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.data.domain.PageRequest;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ContextConfiguration(classes=TestConfig.class)
@ActiveProfiles("test")
class UserAdminListingRepositoryTest {
    @Autowired TestEntityManager em;
    @Autowired UserRepository repository;
    User user(String name, UserStatus status, int stacks) {
        User user=em.persist(User.builder().email(name+"@test.example").nickname(name).snsType(SnsType.ETC).userStatus(status).build());
        for(int i=0;i<stacks;i++)em.persist(UserReportStack.toEntity(user));
        return user;
    }
    @Test void stacksSortGloballyBeforePaginationAndZeroStackUsersRemainVisible() {
        user("zero",UserStatus.ACTIVE,0);user("three",UserStatus.ACTIVE,3);user("five",UserStatus.BLOCKED,5);
        em.flush();em.clear();
        var first=repository.getAllUserInfo(PageRequest.of(0,2),null);
        assertThat(first.getContent()).extracting("reportStackCount").containsExactly(5L,3L);
        assertThat(first.getTotalElements()).isEqualTo(3);assertThat(first.hasNext()).isTrue();
        var second=repository.getAllUserInfo(PageRequest.of(1,2),null);
        assertThat(second.getContent()).extracting("reportStackCount").containsExactly(0L);
    }
    @Test void statusFilterUsesMatchingTotalAndWaitingReportsDoNotMultiplyStacks() {
        User target=user("active",UserStatus.ACTIVE,2);User reporter=user("blocked",UserStatus.BLOCKED,5);
        em.persist(UserReport.toEntity(reporter,target,UserReportReason.ETC,"one"));
        em.persist(UserReport.toEntity(reporter,target,UserReportReason.BAD_MANNER,"two"));
        em.flush();em.clear();
        var result=repository.getAllUserInfo(PageRequest.of(0,1),UserStatus.ACTIVE);
        assertThat(result.getTotalElements()).isEqualTo(1);assertThat(result.hasNext()).isFalse();
        assertThat(result.getContent().get(0).getReportStackCount()).isEqualTo(2);
        assertThat(result.getContent().get(0).getWaitingReportCount()).isEqualTo(2);
        assertThat(repository.getAllUserInfo(PageRequest.of(0,20),UserStatus.DELETED).getContent()).isEmpty();
    }
}
