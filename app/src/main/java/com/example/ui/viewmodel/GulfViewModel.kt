package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GulfAiRepository
import com.example.data.GulfRepository
import com.example.data.LanguagePreferences
import com.example.model.AppLanguage
import com.example.model.ChecklistProgress
import com.example.model.SavedBookmark
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WorkerCv
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GulfViewModel(
    private val repository: GulfRepository,
    private val languagePreferences: LanguagePreferences,
    private val aiRepository: GulfAiRepository,
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String?
) : ViewModel() {

    val language: StateFlow<AppLanguage> = languagePreferences.languageFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = AppLanguage.EN
        )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiState("Failed to load profile")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val cvsState: StateFlow<UiState<List<WorkerCv>>> =
        repository.observeCvs(currentUserId)
            .toUiState("Failed to load saved CVs")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val checklistState: StateFlow<UiState<Map<String, Boolean>>> =
        repository.observeChecklist(currentUserId)
            .map<List<ChecklistProgress>, Map<String, Boolean>> { list ->
                list.associate { it.itemKey to it.checked }
            }
            .toUiState("Failed to load checklist")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val bookmarksState: StateFlow<UiState<List<SavedBookmark>>> =
        repository.observeBookmarks(currentUserId)
            .toUiState("Failed to load saved items")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _isPolishingSummary = MutableStateFlow(false)
    val isPolishingSummary: StateFlow<Boolean> = _isPolishingSummary.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            val activeLang = languagePreferences.languageFlow.first()
            repository.syncUserProfile(
                userId = currentUserId,
                languageCode = activeLang.code,
                displayName = initialDisplayName.ifBlank { "Gulf Aspirant" },
                email = initialEmail
            )
        }
    }

    fun setLanguage(newLanguage: AppLanguage) {
        viewModelScope.launch {
            languagePreferences.setLanguage(newLanguage)
            repository.syncUserProfile(
                userId = currentUserId,
                languageCode = newLanguage.code,
                displayName = initialDisplayName.ifBlank { "Gulf Aspirant" },
                email = initialEmail
            )
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun saveCv(cv: WorkerCv, onSuccess: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveCv(currentUserId, cv)
            _isSaving.value = false
            result.fold(
                onSuccess = { savedId ->
                    onSuccess(savedId)
                },
                onFailure = { error ->
                    _statusMessage.value = error.localizedMessage ?: "Failed to save CV."
                }
            )
        }
    }

    fun deleteCv(cvId: String) {
        viewModelScope.launch {
            val result = repository.deleteCv(currentUserId, cvId)
            result.onFailure { error ->
                _statusMessage.value = error.localizedMessage ?: "Failed to delete CV."
            }
        }
    }

    fun polishCvSummary(
        jobRole: String,
        experienceYears: String,
        skills: String,
        preferredCountry: String,
        onGenerated: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isPolishingSummary.value = true
            try {
                val summary = aiRepository.generateCvSummary(
                    jobRole = jobRole.ifBlank { "Skilled Worker" },
                    experienceYears = experienceYears,
                    skills = skills,
                    preferredCountry = preferredCountry
                )
                if (summary.isNotBlank()) {
                    onGenerated(summary)
                } else {
                    _statusMessage.value = "Could not generate summary. Please try again."
                }
            } catch (e: TimeoutCancellationException) {
                _statusMessage.value = "AI summary timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI CV summary generation failed", e)
                _statusMessage.value = e.localizedMessage ?: "AI summary failed."
            } finally {
                _isPolishingSummary.value = false
            }
        }
    }

    fun setChecklistItem(itemKey: String, checked: Boolean) {
        viewModelScope.launch {
            val result = repository.setChecklistItem(currentUserId, itemKey, checked)
            result.onFailure { error ->
                _statusMessage.value = error.localizedMessage ?: "Failed to update checklist."
            }
        }
    }

    fun toggleBookmark(itemType: String, refId: String, title: String, subtitle: String) {
        viewModelScope.launch {
            val result = repository.toggleBookmark(currentUserId, itemType, refId, title, subtitle)
            result.onFailure { error ->
                _statusMessage.value = error.localizedMessage ?: "Failed to update saved bookmark."
            }
        }
    }

    private fun <T> Flow<T>.toUiState(fallbackMessage: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMessage, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
            }

    private companion object {
        const val TAG = "GulfViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
