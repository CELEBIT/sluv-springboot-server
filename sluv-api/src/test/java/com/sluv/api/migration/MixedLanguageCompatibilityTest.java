package com.sluv.api.migration;

import java.io.DataInputStream;
import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MixedLanguageCompatibilityTest {

    @Test
    @DisplayName("Java에서 Kotlin 생성자와 getter를 호출한다")
    void javaCallsKotlinConstructorAndGetters() {
        KotlinMessage message = new KotlinMessage("constructor", 2);

        assertThat(message.getName()).isEqualTo("constructor");
        assertThat(message.getCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("Java에서 Kotlin 정적 팩토리를 호출한다")
    void javaCallsKotlinStaticFactory() {
        KotlinMessage message = KotlinMessage.of("factory", 3);

        assertThat(message.getName()).isEqualTo("factory");
        assertThat(message.getCount()).isEqualTo(3);
    }

    @Test
    @DisplayName("Kotlin에서 같은 소스셋의 Java Lombok getter를 읽는다")
    void kotlinReadsJavaLombokGetters() {
        JavaLombokMessage source = new JavaLombokMessage("getter", 4);
        KotlinLombokAdapter adapter = new KotlinLombokAdapter();

        KotlinMessage message = adapter.from(source);

        assertThat(message.getName()).isEqualTo("getter");
        assertThat(message.getCount()).isEqualTo(4);
    }

    @Test
    @DisplayName("Kotlin에서 Java Lombok 생성자를 호출한다")
    void kotlinCallsJavaLombokConstructor() {
        KotlinLombokAdapter adapter = new KotlinLombokAdapter();

        JavaLombokMessage message = adapter.createWithConstructor("lombok-constructor", 5);

        assertThat(message.getName()).isEqualTo("lombok-constructor");
        assertThat(message.getCount()).isEqualTo(5);
    }

    @Test
    @DisplayName("Kotlin에서 Java Lombok builder를 호출한다")
    void kotlinCallsJavaLombokBuilder() {
        KotlinLombokAdapter adapter = new KotlinLombokAdapter();

        JavaLombokMessage message = adapter.createWithBuilder("builder", 6);

        assertThat(message.getName()).isEqualTo("builder");
        assertThat(message.getCount()).isEqualTo(6);
    }

    @Test
    @DisplayName("Kotlin 클래스는 JVM 17 바이트코드로 생성된다")
    void kotlinBytecodeTargetsJava17() throws IOException {
        try (var input = KotlinMessage.class.getResourceAsStream("KotlinMessage.class")) {
            assertThat(input).isNotNull();
            DataInputStream header = new DataInputStream(input);

            assertThat(header.readInt()).isEqualTo(0xCAFEBABE);
            header.readUnsignedShort();
            assertThat(header.readUnsignedShort()).isEqualTo(61);
        }
    }
}
