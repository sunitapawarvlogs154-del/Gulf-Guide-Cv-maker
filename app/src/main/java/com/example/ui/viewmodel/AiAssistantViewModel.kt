package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatTurn
import com.example.data.GulfAiRepository
import com.example.model.AiUiState
import com.example.model.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class VoiceReplyEvent(
    val text: String,
    val language: AppLanguage
)

class AiAssistantViewModel(
    private val aiRepository: GulfAiRepository = GulfAiRepository()
) : ViewModel() {

    private val _messages = MutableStateFlow<List<AiChatTurn>>(emptyList())
    val messages: StateFlow<List<AiChatTurn>> = _messages.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _autoSpeakEnabled = MutableStateFlow(true)
    val autoSpeakEnabled: StateFlow<Boolean> = _autoSpeakEnabled.asStateFlow()

    private val _voiceReplyEvents = MutableSharedFlow<VoiceReplyEvent>(extraBufferCapacity = 1)
    val voiceReplyEvents: SharedFlow<VoiceReplyEvent> = _voiceReplyEvents.asSharedFlow()

    fun setAutoSpeak(enabled: Boolean) {
        _autoSpeakEnabled.value = enabled
    }

    fun sendMessage(question: String, language: AppLanguage) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _aiState.value is AiUiState.Loading || _aiState.value is AiUiState.Streaming) {
            return
        }

        val previousHistory = _messages.value
        _messages.value = previousHistory + AiChatTurn(isUser = true, text = trimmed)
        _aiState.value = AiUiState.Loading

        viewModelScope.launch {
            try {
                val reply = aiRepository.sendChatStream(
                    historyTurns = previousHistory,
                    userQuestion = trimmed,
                    language = language,
                    onChunkText = { partialText ->
                        _aiState.value = AiUiState.Streaming(partialText)
                    }
                )
                val cleanReply = reply.trim()
                if (cleanReply.isNotBlank()) {
                    _messages.value = _messages.value + AiChatTurn(isUser = false, text = cleanReply)
                    _aiState.value = AiUiState.Success(cleanReply)
                    if (_autoSpeakEnabled.value) {
                        _voiceReplyEvents.tryEmit(VoiceReplyEvent(text = cleanReply, language = language))
                    }
                } else {
                    _aiState.value = AiUiState.Error("Assistant returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Assistant timed out", e)
                _aiState.value = AiUiState.Error("Request timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Assistant failed", e)
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "Failed to get AI response.")
            }
        }
    }

    fun clearChat() {
        _messages.value = emptyList()
        _aiState.value = AiUiState.Idle
    }

    private companion object {
        const val TAG = "AiAssistantVM"
    }
}
