package com.sluv.api.migration

class KotlinLombokAdapter {
    fun from(message: JavaLombokMessage): KotlinMessage {
        val name = message.name
        val count = message.count

        return KotlinMessage.of(name, count)
    }

    fun createWithConstructor(name: String, count: Int): JavaLombokMessage {
        return JavaLombokMessage(name, count)
    }

    fun createWithBuilder(name: String, count: Int): JavaLombokMessage {
        return JavaLombokMessage.builder()
            .name(name)
            .count(count)
            .build()
    }
}
