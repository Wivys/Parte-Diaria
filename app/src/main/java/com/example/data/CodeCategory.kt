package com.example.data

enum class CodeCategory(val key: String) {
    PRODUCAO("PRODUCAO"),
    PARADA("PARADA"),
    APOIO("APOIO");

    companion object {
        fun fromKey(key: String?): CodeCategory =
            entries.firstOrNull { it.key == key } ?: APOIO
    }
}
