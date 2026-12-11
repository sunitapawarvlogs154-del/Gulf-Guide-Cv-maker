package com.example.model

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val shortBadge: String,
    val speechLocaleTag: String
) {
    EN("en", "English", "EN", "en-IN"),
    HI("hi", "हिन्दी", "हिं", "hi-IN"),
    MR("mr", "मराठी", "म", "mr-IN");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}
