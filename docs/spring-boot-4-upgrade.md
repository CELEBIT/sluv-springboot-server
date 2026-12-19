# Spring Boot 4 업그레이드

## 적용 버전

| 구성 | 이전 | 변경 |
| --- | --- | --- |
| Spring Boot | 3.0.2 | 4.2.1 |
| Gradle | 8.0 | 8.14.4 |
| Java | 17 | 17 유지 |
| Spring dependency management plugin | 1.1.0 | 1.1.7 |
| springdoc | 2.0.3 | 3.3.0 |
| Jasypt Spring Boot | 3.0.5 | 6.0.0 |
| Querydsl | com.querydsl 5.0.0 | OpenFeign JPA 7.8.2 / APT 7.8 |

Spring Boot의 최신 안정 배포 버전 4.2.1을 사용한다. 이 버전을 별도의 무료 LTS 버전으로 지칭하지 않는다. 장기 지원은 별도 상용 지원 정책이며 Java의 LTS 분류와 구분한다.

공식 확인 자료:

- [Spring Boot](https://spring.io/projects/spring-boot/)
- [Spring 지원 정책](https://spring.io/blog/2025/02/13/support-policy-updates/)
- [Boot 4 마이그레이션](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)
- [시스템 요구사항](https://docs.spring.io/spring-boot/4.2/system-requirements.html)

## 호환성 변경

- 보안 설정을 Spring Security 7의 람다 DSL로 변경했다. 기존 인증·세션 정책은 유지하며, OPTIONS 경로는 새 경로 파서가 지원하는 `/**`를 사용한다.
- Boot 4 모듈화에 맞게 Web MVC, OAuth2, Jackson, REST client, 캐시 및 테스트 starter를 선언했다.
- JSON 코드를 Jackson 3 패키지로 이동하고 공통 설정에 `spring.jackson.use-jackson2-defaults=true`를 적용했다. Jackson annotation 패키지는 기존 `com.fasterxml.jackson.annotation`을 유지한다.
- Hibernate 7 호환 Querydsl 구현으로 변경했다. Java import 경로는 `com.querydsl`을 유지한다.
- 테스트 패키지 이동을 반영하고 Spring 테스트의 `@MockBean`을 `@MockitoBean`으로 변경했다. 순수 Mockito 서비스 테스트 3개는 `MockitoExtension`으로 명시적으로 초기화한다.
- 기동 테스트의 DB를 각 모듈의 로컬 H2로 고정했다. 배치 기동 테스트의 TaskScheduler는 mock으로 대체해 예약 작업이 실행되지 않도록 했다.
- 아이템 저장소 테스트의 잘못된 부모 우선 삭제 정리를 제거했다. 테스트 데이터는 `@DataJpaTest`의 기본 트랜잭션 롤백으로 정리하며 기존 검증을 유지한다.
- Gradle 배포 ZIP의 SHA-256을 고정하고 wrapper를 갱신했다. 빌드·wrapper 변경도 각 모듈 CI의 실행 조건에 포함했다.

## 로컬 확인

업그레이드 전 `clean test`: 133개 통과.

업그레이드 후: 도메인 28개, API 78개, 관리자 26개, 배치 1개로 총 133개 통과(실패·스킵 없음). API·관리자·배치 실행 JAR 3개 빌드 및 JAR 내 Boot 4.2.1 포함을 확인했다.

업그레이드 후 실행 명령:

```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home \
  ./gradlew test :sluv-api:bootJar :sluv-admin:bootJar :sluv-batch:bootJar
```

기존 환경 파일은 저장소의 기존 방식대로 제공해야 한다. 기동 테스트의 DB는 H2를 사용하지만 인증·외부 연동 설정 자체를 모두 제거한 테스트는 아니다.

로컬 H2 테스트는 운영 MySQL의 SQL·데이터·성능 검증을 대체하지 않는다. 배포 전 별도 검증 DB에서 주요 검색·집계·페이징을 확인해야 한다. 서버 배포, 운영 DB 변경, ES·Logstash 구성 변경은 이 작업에 포함하지 않는다.

RestTemplate 등의 기존 deprecated API 경고는 남아 있다. 해당 호출의 교체와 외부 서비스의 실제 통신 검증은 별도 작업이다.
