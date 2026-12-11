package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.AiUiState
import com.example.model.AppLanguage
import com.example.strings.AppStrings
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LanguagePillSelector
import com.example.ui.viewmodel.AiAssistantViewModel
import java.util.Locale

private val MarkdownNoiseRegex = Regex("[*#`_~]+")
private val MultiSpaceRegex = Regex("\\s+")

private fun cleanTextForSpeech(raw: String): String =
    raw.replace(MarkdownNoiseRegex, " ")
        .replace(MultiSpaceRegex, " ")
        .trim()

private fun localizedVoiceError(type: String, language: AppLanguage): String = when (type) {
    "permission" -> when (language) {
        AppLanguage.EN -> "Microphone permission is needed for voice questions. You can still type below."
        AppLanguage.HI -> "बोलकर पूछने के लिए माइक्रोफ़ोन की अनुमति आवश्यक है। आप नीचे लिख भी सकते हैं।"
        AppLanguage.MR -> "बोलून विचारण्यासाठी मायक्रोफोनची परवानगी आवश्यक आहे. तुम्ही खाली टाइप देखील करू शकता."
    }
    "unavailable" -> when (language) {
        AppLanguage.EN -> "Voice recognition is unavailable on this device. You can type your question below."
        AppLanguage.HI -> "इस फ़ोन पर वॉइस पहचान उपलब्ध नहीं है। आप नीचे लिखकर पूछ सकते हैं।"
        AppLanguage.MR -> "या डिव्हाइसवर व्हॉइस ओळख उपलब्ध नाही. तुम्ही खाली टाइप करून विचारू शकता."
    }
    else -> when (language) {
        AppLanguage.EN -> "Could not hear clearly. Tap Speak and try again."
        AppLanguage.HI -> "आवाज़ साफ सुनाई नहीं दी। कृपया फिर से बोलें या नीचे लिखें।"
        AppLanguage.MR -> "आवाज स्पष्ट ऐकू आला नाही. कृपया पुन्हा बोलून पहा किंवा खाली लिहा."
    }
}

@Composable
fun AiAssistantScreen(
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    viewModel: AiAssistantViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val autoSpeakEnabled by viewModel.autoSpeakEnabled.collectAsStateWithLifecycle()

    var inputText by rememberSaveable { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var liveTranscript by remember { mutableStateOf("") }
    var voiceError by remember { mutableStateOf<String?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var speakingTurnIndex by remember { mutableStateOf<Int?>(null) }
    var userCancelledListening by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val listState = rememberLazyListState()
    val isBusy = aiState is AiUiState.Loading || aiState is AiUiState.Streaming
    val currentLanguage by rememberUpdatedState(language)

    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    engine?.let { readyTts ->
                        val res = readyTts.setLanguage(Locale.forLanguageTag(currentLanguage.speechLocaleTag))
                        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                            readyTts.setLanguage(Locale.ENGLISH)
                        }
                    }
                } else {
                    ttsReady = false
                }
            }
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post { isSpeaking = true }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    isSpeaking = false
                    speakingTurnIndex = null
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    isSpeaking = false
                    speakingTurnIndex = null
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                mainHandler.post {
                    isSpeaking = false
                    speakingTurnIndex = null
                }
            }
        })
        ttsInstance = engine

        onDispose {
            engine.stop()
            engine.shutdown()
            ttsInstance = null
            ttsReady = false
            isSpeaking = false
            speakingTurnIndex = null
        }
    }

    LaunchedEffect(language, ttsReady) {
        if (ttsReady) {
            ttsInstance?.let { engine ->
                val res = engine.setLanguage(Locale.forLanguageTag(language.speechLocaleTag))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.ENGLISH)
                }
            }
        }
    }

    fun stopSpeaking() {
        ttsInstance?.stop()
        isSpeaking = false
        speakingTurnIndex = null
    }

    fun speakText(rawText: String, targetLang: AppLanguage, turnIndex: Int? = null) {
        val engine = ttsInstance ?: return
        if (!ttsReady) return
        val cleaned = cleanTextForSpeech(rawText)
        if (cleaned.isEmpty()) return

        val langRes = engine.setLanguage(Locale.forLanguageTag(targetLang.speechLocaleTag))
        if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.ENGLISH)
        }
        speakingTurnIndex = turnIndex
        isSpeaking = true
        engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, "gulf_ai_${System.currentTimeMillis()}")
    }

    LaunchedEffect(viewModel, ttsReady) {
        viewModel.voiceReplyEvents.collect { event ->
            if (ttsReady) {
                val latestIndex = viewModel.messages.value.lastIndex.takeIf { it >= 0 }
                speakText(event.text, event.language, turnIndex = latestIndex)
            }
        }
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    val fallbackSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        liveTranscript = ""
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                voiceError = null
                viewModel.sendMessage(spoken, currentLanguage)
            } else {
                voiceError = localizedVoiceError("recognition", currentLanguage)
            }
        }
    }

    fun launchFallbackSpeechIntent() {
        val lang = currentLanguage
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang.speechLocaleTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, AppStrings.aiVoiceListening.get(lang))
        }
        if (intent.resolveActivity(context.packageManager) != null) {
            isListening = true
            fallbackSpeechLauncher.launch(intent)
        } else {
            isListening = false
            voiceError = localizedVoiceError("unavailable", lang)
        }
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                userCancelledListening = false
                isListening = true
                voiceError = null
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
                liveTranscript = ""
                if (userCancelledListening || error == SpeechRecognizer.ERROR_CLIENT) {
                    userCancelledListening = false
                    return
                }
                voiceError = when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> localizedVoiceError("permission", currentLanguage)
                    else -> localizedVoiceError("recognition", currentLanguage)
                }
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                liveTranscript = ""
                userCancelledListening = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    voiceError = null
                    viewModel.sendMessage(spoken, currentLanguage)
                } else {
                    voiceError = localizedVoiceError("recognition", currentLanguage)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (!partial.isNullOrBlank()) {
                    liveTranscript = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    fun startVoiceRecognition() {
        stopSpeaking()
        voiceError = null
        liveTranscript = ""
        if (speechRecognizer == null) {
            launchFallbackSpeechIntent()
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.speechLocaleTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            speechRecognizer.startListening(intent)
        } catch (_: Exception) {
            launchFallbackSpeechIntent()
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecognition()
        } else {
            voiceError = localizedVoiceError("permission", language)
        }
    }

    fun toggleListening() {
        if (isListening) {
            userCancelledListening = true
            speechRecognizer?.stopListening()
            isListening = false
            liveTranscript = ""
        } else {
            userCancelledListening = false
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                startVoiceRecognition()
            } else {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val quickPrompts = remember(language) {
        when (language) {
            AppLanguage.EN -> listOf(
                "How do I verify a Dubai work visa?",
                "What documents are needed for Saudi?",
                "How to spot a fake Gulf job agent?"
            )
            AppLanguage.HI -> listOf(
                "दुबई का वर्क वीज़ा कैसे जांचें?",
                "सऊदी अरब जाने के लिए कौन से दस्तावेज़ चाहिए?",
                "फर्जी एजेंट की पहचान कैसे करें?"
            )
            AppLanguage.MR -> listOf(
                "दुबईचा वर्क व्हिसा कसा तपासावा?",
                "सौदी अरेबियासाठी कोणती कागदपत्रे लागतात?",
                "बनावट एजंट कसा ओळखावा?"
            )
        }
    }

    LaunchedEffect(messages.size, aiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            // Header with Avatar, Auto-Voice Toggle & Language Switcher
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ai_assistant_avatar),
                            contentDescription = AppStrings.featAiTitle.get(language),
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.featAiTitle.get(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = language.nativeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        LanguagePillSelector(
                            selectedLanguage = language,
                            onSelectLanguage = onSelectLanguage
                        )
                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    if (isListening) {
                                        userCancelledListening = true
                                        speechRecognizer?.stopListening()
                                        isListening = false
                                        liveTranscript = ""
                                    }
                                    stopSpeaking()
                                    viewModel.clearChat()
                                },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("ai_clear_chat_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = AppStrings.delete.get(language)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = autoSpeakEnabled,
                            onClick = {
                                val next = !autoSpeakEnabled
                                viewModel.setAutoSpeak(next)
                                if (!next) stopSpeaking()
                            },
                            label = {
                                Text(
                                    text = if (autoSpeakEnabled) {
                                        AppStrings.aiAutoVoiceOn.get(language)
                                    } else {
                                        AppStrings.aiAutoVoiceOff.get(language)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (autoSpeakEnabled) {
                                        Icons.Rounded.VolumeUp
                                    } else {
                                        Icons.Rounded.VolumeOff
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("ai_auto_voice_toggle")
                        )

                        AnimatedVisibility(visible = isSpeaking) {
                            OutlinedButton(
                                onClick = { stopSpeaking() },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 36.dp)
                                    .testTag("ai_stop_speaking_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = AppStrings.aiTapToStop.get(language),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = AppStrings.aiTapToStop.get(language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Active Speaking Indicator Strip
            AnimatedVisibility(visible = isSpeaking) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = AppStrings.aiSpeakingNow.get(language),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Messages area
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_ai_assistant_avatar),
                                    contentDescription = AppStrings.featAiTitle.get(language),
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = AppStrings.aiGreeting.get(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = AppStrings.featAiSub.get(language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                itemsIndexed(messages) { index, turn ->
                    val isThisTurnSpeaking = isSpeaking && speakingTurnIndex == index
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (turn.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (turn.isUser) 18.dp else 4.dp,
                                bottomEnd = if (turn.isUser) 4.dp else 18.dp
                            ),
                            color = if (turn.isUser) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = if (turn.isUser) null else BorderStroke(
                                1.dp,
                                if (isThisTurnSpeaking) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier.widthIn(max = 520.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = turn.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (turn.isUser) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (!turn.isUser) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = {
                                                if (isThisTurnSpeaking) {
                                                    stopSpeaking()
                                                } else {
                                                    speakText(turn.text, language, turnIndex = index)
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 40.dp)
                                                .testTag("ai_listen_button_$index")
                                        ) {
                                            Icon(
                                                imageVector = if (isThisTurnSpeaking) {
                                                    Icons.Rounded.Stop
                                                } else {
                                                    Icons.Rounded.VolumeUp
                                                },
                                                contentDescription = if (isThisTurnSpeaking) {
                                                    AppStrings.aiTapToStop.get(language)
                                                } else {
                                                    AppStrings.aiListenAnswer.get(language)
                                                },
                                                tint = if (isThisTurnSpeaking) {
                                                    MaterialTheme.colorScheme.error
                                                } else {
                                                    MaterialTheme.colorScheme.secondary
                                                },
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isThisTurnSpeaking) {
                                                    AppStrings.aiTapToStop.get(language)
                                                } else {
                                                    AppStrings.aiListenAnswer.get(language)
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isThisTurnSpeaking) {
                                                    MaterialTheme.colorScheme.error
                                                } else {
                                                    MaterialTheme.colorScheme.secondary
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                when (val state = aiState) {
                    is AiUiState.Loading -> {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text(
                                    text = AppStrings.loading.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    is AiUiState.Streaming -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                                modifier = Modifier.widthIn(max = 520.dp)
                            ) {
                                Text(
                                    text = state.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                    is AiUiState.Error -> {
                        item {
                            ErrorStateCard(message = state.message)
                        }
                    }
                    else -> Unit
                }
            }

            if (voiceError != null) {
                ErrorStateCard(
                    message = voiceError!!,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // Quick Prompt Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickPrompts) { prompt ->
                    AssistChip(
                        onClick = {
                            if (!isBusy) {
                                stopSpeaking()
                                viewModel.sendMessage(prompt, language)
                            }
                        },
                        label = { Text(prompt, maxLines = 1) }
                    )
                }
            }

            // Voice Assistant Control Strip + Text Composer
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VoiceHeroControlBar(
                        language = language,
                        isListening = isListening,
                        isBusy = isBusy,
                        liveTranscript = liveTranscript,
                        onToggleVoice = { toggleListening() }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_chat_input"),
                            placeholder = {
                                Text(
                                    text = AppStrings.aiInputHint.get(language),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            maxLines = 3,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )

                        IconButton(
                            onClick = {
                                val toSend = inputText
                                inputText = ""
                                stopSpeaking()
                                viewModel.sendMessage(toSend, language)
                            },
                            enabled = inputText.isNotBlank() && !isBusy,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("ai_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = AppStrings.aiInputHint.get(language)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceHeroControlBar(
    language: AppLanguage,
    isListening: Boolean,
    isBusy: Boolean,
    liveTranscript: String,
    onToggleVoice: () -> Unit
) {
    if (isListening) {
        val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
        val pulseScale by pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.16f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mic_pulse_scale"
        )

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
                    )
                    IconButton(
                        onClick = onToggleVoice,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_hero_voice_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = AppStrings.aiTapToStop.get(language)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppStrings.aiVoiceListening.get(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    if (liveTranscript.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = liveTranscript,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    } else {
        val gradientBrush = Brush.horizontalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.secondary
            )
        )
        Button(
            onClick = onToggleVoice,
            enabled = !isBusy,
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("ai_hero_voice_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(gradientBrush, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = AppStrings.aiVoiceTooltip.get(language),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${AppStrings.aiVoiceTooltip.get(language)} (${language.nativeLabel})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
