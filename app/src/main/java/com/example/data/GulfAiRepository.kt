package com.example.data

import android.util.Log
import com.example.model.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GulfAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiChatTurn(
    val isUser: Boolean,
    val text: String
)

class GulfAiRepository {

    private fun buildSystemInstruction(): Content = content {
        text(
            """
            You are the AI Gulf Career Mentor for "ZERO TO GULF – JOB SUCCESS".
            You help first-time Indian and South Asian job seekers prepare safely for careers in the 6 Gulf countries (Saudi Arabia, UAE, Qatar, Oman, Kuwait, Bahrain).
            Guidelines:
            - Respond clearly in simple, friendly, encouraging language matching the user's requested or active language (English, Hindi in Devanagari, or Marathi in Devanagari).
            - Use short bullet points and practical steps easy to read on small mobile screens.
            - NEVER invent fake job openings, fake recruiter phone numbers, or fake visa numbers.
            - Always remind users to verify recruiting agents on India's official eMigrate portal (emigrate.gov.in) and verify visas only on official government websites (MOHRE/ICP, Qiwa/Enjaz, MOI Qatar, LMRA Bahrain, ROP Oman, PAM Kuwait).
            - Warn strongly against working on a Visit/Tourist visa or paying cash without an official receipt.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = buildSystemInstruction()
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun sendChatStream(
        historyTurns: List<AiChatTurn>,
        userQuestion: String,
        language: AppLanguage,
        onChunkText: (String) -> Unit
    ): String {
        val sdkHistory = historyTurns.takeLast(12).map { turn ->
            content(if (turn.isUser) "user" else "model") {
                text(turn.text)
            }
        }
        val langDirective = when (language) {
            AppLanguage.EN -> "Please answer in simple English."
            AppLanguage.HI -> "कृपया सरल और स्पष्ट हिंदी (देवनागरी) में उत्तर दें।"
            AppLanguage.MR -> "कृपया सोप्या आणि स्पष्ट मराठीत (देवनागरी) उत्तर द्या."
        }
        val augmentedPrompt = "$langDirective\n\nQuestion: $userQuestion"

        return runWithFallback { model ->
            val chat = model.startChat(history = sdkHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(augmentedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunkText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateCvSummary(
        jobRole: String,
        experienceYears: String,
        skills: String,
        preferredCountry: String
    ): String {
        val prompt = """
            Write a crisp, professional 2-3 sentence English CV career summary for a Gulf job applicant.
            Role: $jobRole
            Experience: ${experienceYears.ifBlank { "Entry level / Skilled worker" }}
            Key Skills: ${skills.ifBlank { "Safety compliance, teamwork, trade skills" }}
            Preferred Country: ${preferredCountry.ifBlank { "GCC / Gulf countries" }}
            Keep it direct, honest, and easy to read for Gulf HR recruiters. Return plain text only.
        """.trimIndent()

        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }
    }
}
