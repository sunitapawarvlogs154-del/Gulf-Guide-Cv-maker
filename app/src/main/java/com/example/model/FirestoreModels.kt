package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

data class LocalizedText(
    val en: String,
    val hi: String,
    val mr: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> en
        AppLanguage.HI -> hi
        AppLanguage.MR -> mr
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val languageCode: String = "en",
    val displayName: String = "",
    val email: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkerCv(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val jobRole: String = "",
    val experienceYears: String = "",
    val education: String = "",
    val passportReady: Boolean = true,
    val languagesSpoken: String = "",
    val skills: String = "",
    val preferredCountry: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChecklistProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemKey: String = "",
    val checked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "guide",
    val refId: String = "",
    val title: String = "",
    val subtitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class BookmarkType(val key: String) {
    GUIDE("guide"),
    COUNTRY("country"),
    TRADE("trade"),
    SCAM_TIP("scam_tip");

    companion object {
        fun fromKey(raw: String?): BookmarkType =
            entries.firstOrNull { it.key == raw } ?: GUIDE
    }
}
