package com.sluv.api.migration.json;

import com.sluv.api.common.exception.GlobalExceptionHandler;
import com.sluv.api.common.response.SuccessDataResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest(controllers = JsonCompatibilityController.class,
        properties = "spring.jackson.use-jackson2-defaults=true")
@AutoConfigureMockMvc(addFilters = false)
@Import({JsonCompatibilityController.class, GlobalExceptionHandler.class})
@ActiveProfiles("test")
class KotlinJsonCompatibilityTest {
    private static final String VALID_JSON = """
            {"name":"공지", "quantity":2, "isVisible":true,
             "scheduledAt":"2026-12-19T10:30:00", "note":null, "type":"ETC"}
            """;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private Validator validator;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Kotlin 응답의 필드·Boolean·날짜·null·래핑이 Java와 같다")
    void serializesWrappedResponseLikeJava() {
        JavaJsonRequest javaRequest = objectMapper.readValue(VALID_JSON, JavaJsonRequest.class);
        KotlinJsonRequest kotlinRequest = new KotlinJsonRequest(javaRequest.getName(), javaRequest.getQuantity(),
                javaRequest.getIsVisible(), javaRequest.getScheduledAt(), javaRequest.getNote(), javaRequest.getType());

        JsonNode javaJson = wrappedJson(javaRequest);
        JsonNode kotlinJson = wrappedJson(kotlinRequest);

        assertThat(kotlinJson).isEqualTo(javaJson);
        assertThat(kotlinJson.path("isSuccess").asBoolean()).isTrue();
        assertThat(kotlinJson.path("result").path("isVisible").asBoolean()).isTrue();
        assertThat(kotlinJson.path("result").path("scheduledAt").asText()).isEqualTo("2026-12-19T10:30:00");
        assertThat(kotlinJson.path("result").path("note").isNull()).isTrue();
    }

    @Test
    @DisplayName("누락된 선택 필드는 Java와 같은 기본값을 사용한다")
    void appliesDefaultsForMissingProperties() {
        String json = """
                {"name":"공지"}
                """;
        JavaJsonRequest javaRequest = objectMapper.readValue(json, JavaJsonRequest.class);
        KotlinJsonRequest kotlinRequest = objectMapper.readValue(json, KotlinJsonRequest.class);

        assertThat(wrappedJson(kotlinRequest)).isEqualTo(wrappedJson(javaRequest));
        assertThat(kotlinRequest.getQuantity()).isEqualTo(1);
        assertThat(kotlinRequest.isVisible()).isTrue();
        assertThat(kotlinRequest.getNote()).isNull();
    }

    @Test
    @DisplayName("명시적 null은 기본값이나 빈 값으로 치환하지 않는다")
    void preservesExplicitNulls() {
        String json = """
                {"name":null,"quantity":null,"isVisible":null}
                """;
        JavaJsonRequest javaRequest = objectMapper.readValue(json, JavaJsonRequest.class);
        KotlinJsonRequest kotlinRequest = objectMapper.readValue(json, KotlinJsonRequest.class);

        assertThat(wrappedJson(kotlinRequest)).isEqualTo(wrappedJson(javaRequest));
        assertThat(kotlinRequest.getName()).isNull();
        assertThat(kotlinRequest.getQuantity()).isNull();
        assertThat(kotlinRequest.isVisible()).isNull();
    }

    @Test
    @DisplayName("Kotlin field 검증 애너테이션이 Java와 같은 위반을 감지한다")
    void validatesFieldsLikeJava() {
        String json = """
                {"name":"","quantity":0}
                """;
        JavaJsonRequest javaRequest = objectMapper.readValue(json, JavaJsonRequest.class);
        KotlinJsonRequest kotlinRequest = objectMapper.readValue(json, KotlinJsonRequest.class);

        Set<ConstraintViolation<JavaJsonRequest>> javaViolations = validator.validate(javaRequest);
        Set<ConstraintViolation<KotlinJsonRequest>> kotlinViolations = validator.validate(kotlinRequest);

        assertThat(kotlinViolations).extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("name", "quantity");
        assertThat(javaViolations).extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("name", "quantity");
    }

    @Test
    @DisplayName("정상 Kotlin HTTP 요청이 Java와 같은 성공 응답을 반환한다")
    void acceptsValidHttpRequest() throws Exception {
        assertHttpContract(VALID_JSON, 200, 1000);
    }

    @Test
    @DisplayName("잘못된 JSON은 기존 400·3001 오류 계약을 유지한다")
    void preservesMalformedJsonError() throws Exception {
        assertHttpContract("{", 400, 3001);
    }

    @Test
    @DisplayName("잘못된 enum은 기존 400·3001 오류 계약을 유지한다")
    void preservesUnknownEnumError() throws Exception {
        String json = """
                {"name":"공지","type":"UNKNOWN"}
                """;

        assertHttpContract(json, 400, 3001);
    }

    @Test
    @DisplayName("입력 검증 실패는 현재 Java 오류 응답과 동일하게 유지한다")
    void preservesCurrentValidationError() throws Exception {
        String json = """
                {"name":"","quantity":0}
                """;

        assertHttpContract(json, 500, 5000);
    }

    private JsonNode wrappedJson(Object request) {
        SuccessDataResponse<Object> response = SuccessDataResponse.from(request);

        return objectMapper.valueToTree(response);
    }

    private void assertHttpContract(String json, int status, int code) throws Exception {
        MvcResult javaResult = submit("java", json);
        MvcResult kotlinResult = submit("kotlin", json);
        JsonNode javaBody = objectMapper.readTree(javaResult.getResponse().getContentAsString());
        JsonNode kotlinBody = objectMapper.readTree(kotlinResult.getResponse().getContentAsString());

        assertThat(javaResult.getResponse().getStatus()).isEqualTo(status);
        assertThat(kotlinResult.getResponse().getStatus()).isEqualTo(status);
        assertThat(javaBody.path("code").asInt()).isEqualTo(code);
        assertThat(kotlinBody).isEqualTo(javaBody);
        assertThat(exceptionType(kotlinResult)).isEqualTo(exceptionType(javaResult));
    }

    private Class<?> exceptionType(MvcResult result) {
        Exception exception = result.getResolvedException();
        if (exception == null) {
            return null;
        }

        return exception.getClass();
    }

    private MvcResult submit(String language, String json) throws Exception {
        return mockMvc.perform(post("/_migration/json/" + language)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andReturn();
    }
}
