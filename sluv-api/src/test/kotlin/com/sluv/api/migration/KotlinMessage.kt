package com.sluv.api.migration

data class KotlinMessage(
    val name: String,
    val count: Int,
) {
    companion object {
        @JvmStatic
        fun of(name: String, count: Int): KotlinMessage {
            return KotlinMessage(name, count)
        }
    }
}
