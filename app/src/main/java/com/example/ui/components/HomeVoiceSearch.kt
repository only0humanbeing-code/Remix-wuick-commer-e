package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

sealed interface VoiceSearchUiState {
    data object Idle : VoiceSearchUiState
    data class Listening(
        val partialText: String = "",
        val soundLevel: Float = 0f
    ) : VoiceSearchUiState

    data class Notice(
        val message: String,
        val canRetry: Boolean = true,
        val showSystemVoiceFallback: Boolean = false
    ) : VoiceSearchUiState
}

object GroceryVoiceCommandParser {
    private val commandPrefixes = listOf(
        "search for ",
        "look for ",
        "show me ",
        "get me ",
        "i want to buy ",
        "i want ",
        "search ",
        "find ",
        "order ",
        "buy "
    )

    fun extractQuery(rawTranscript: String): String {
        val cleaned = rawTranscript.trim().replace(Regex("\\s+"), " ")
        if (cleaned.isEmpty()) return ""
        val lowered = cleaned.lowercase(Locale.getDefault())
        val matchedPrefix = commandPrefixes.firstOrNull { lowered.startsWith(it) }
        val stripped = if (matchedPrefix != null) {
            cleaned.drop(matchedPrefix.length).trim()
        } else {
            cleaned
        }
        return stripped.ifBlank { cleaned }
    }
}

@Stable
class GroceryVoiceSearchController(
    val uiState: VoiceSearchUiState,
    val isListening: Boolean,
    val onToggleMic: () -> Unit,
    val onStopListening: () -> Unit,
    val onRetry: () -> Unit,
    val onLaunchSystemPrompt: () -> Unit,
    val onDismissNotice: () -> Unit
)

@Composable
fun rememberGroceryVoiceSearchController(
    onPartialQuery: (String) -> Unit,
    onFinalQuery: (String) -> Unit
): GroceryVoiceSearchController {
    val context = LocalContext.current
    val currentOnPartial by rememberUpdatedState(onPartialQuery)
    val currentOnFinal by rememberUpdatedState(onFinalQuery)

    val voicePromptText = stringResource(R.string.voice_search_prompt)
    val permissionDeniedText = stringResource(R.string.voice_search_permission_denied)
    val noMatchText = stringResource(R.string.voice_search_no_match)
    val unavailableText = stringResource(R.string.voice_search_unavailable)

    var voiceState by remember { mutableStateOf<VoiceSearchUiState>(VoiceSearchUiState.Idle) }
    var recognizerInstance by remember { mutableStateOf<SpeechRecognizer?>(null) }
    val isDisposed = remember { AtomicBoolean(false) }

    val buildSpeechIntent: () -> Intent = remember(voicePromptText) {
        {
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_PROMPT, voicePromptText)
            }
        }
    }

    val hasSystemSpeechActivity = remember(context) {
        val probe = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        probe.resolveActivity(context.packageManager) != null
    }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenList = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val best = spokenList?.firstOrNull().orEmpty()
            val parsed = GroceryVoiceCommandParser.extractQuery(best)
            if (parsed.isNotBlank()) {
                voiceState = VoiceSearchUiState.Idle
                currentOnFinal(parsed)
            } else {
                voiceState = VoiceSearchUiState.Notice(
                    message = noMatchText,
                    canRetry = true,
                    showSystemVoiceFallback = hasSystemSpeechActivity
                )
            }
        } else {
            voiceState = VoiceSearchUiState.Idle
        }
    }

    val launchSystemVoice: () -> Unit = {
        if (hasSystemSpeechActivity) {
            runCatching {
                voiceState = VoiceSearchUiState.Idle
                systemVoiceLauncher.launch(buildSpeechIntent())
            }.onFailure {
                voiceState = VoiceSearchUiState.Notice(
                    message = unavailableText,
                    canRetry = false,
                    showSystemVoiceFallback = false
                )
            }
        } else {
            voiceState = VoiceSearchUiState.Notice(
                message = unavailableText,
                canRetry = false,
                showSystemVoiceFallback = false
            )
        }
    }

    val stopLiveRecognizer: () -> Unit = {
        runCatching { recognizerInstance?.stopListening() }
        runCatching { recognizerInstance?.cancel() }
        voiceState = VoiceSearchUiState.Idle
    }

    val startLiveRecognizer: () -> Unit = {
        if (!isDisposed.get() && SpeechRecognizer.isRecognitionAvailable(context)) {
            val sr = recognizerInstance ?: runCatching {
                SpeechRecognizer.createSpeechRecognizer(context).also { created ->
                    created.setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            if (isDisposed.get()) return
                            voiceState = VoiceSearchUiState.Listening()
                        }

                        override fun onBeginningOfSpeech() {
                            if (isDisposed.get()) return
                            val current = voiceState as? VoiceSearchUiState.Listening
                            voiceState = current ?: VoiceSearchUiState.Listening()
                        }

                        override fun onRmsChanged(rmsdB: Float) {
                            if (isDisposed.get()) return
                            val active = voiceState as? VoiceSearchUiState.Listening ?: return
                            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                            voiceState = active.copy(soundLevel = normalized)
                        }

                        override fun onBufferReceived(buffer: ByteArray?) = Unit

                        override fun onEndOfSpeech() = Unit

                        override fun onError(error: Int) {
                            if (isDisposed.get()) return
                            val retryable = error != SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS
                            val msg = if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                                permissionDeniedText
                            } else {
                                noMatchText
                            }
                            voiceState = VoiceSearchUiState.Notice(
                                message = msg,
                                canRetry = retryable,
                                showSystemVoiceFallback = hasSystemSpeechActivity
                            )
                        }

                        override fun onResults(results: Bundle?) {
                            if (isDisposed.get()) return
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val parsed = GroceryVoiceCommandParser.extractQuery(matches?.firstOrNull().orEmpty())
                            if (parsed.isNotBlank()) {
                                voiceState = VoiceSearchUiState.Idle
                                currentOnFinal(parsed)
                            } else {
                                voiceState = VoiceSearchUiState.Notice(
                                    message = noMatchText,
                                    canRetry = true,
                                    showSystemVoiceFallback = hasSystemSpeechActivity
                                )
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            if (isDisposed.get()) return
                            val partialList = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val rawPartial = partialList?.firstOrNull().orEmpty()
                            if (rawPartial.isNotBlank()) {
                                val parsed = GroceryVoiceCommandParser.extractQuery(rawPartial)
                                val active = voiceState as? VoiceSearchUiState.Listening
                                voiceState = (active ?: VoiceSearchUiState.Listening()).copy(partialText = rawPartial)
                                if (parsed.isNotBlank()) {
                                    currentOnPartial(parsed)
                                }
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) = Unit
                    })
                    recognizerInstance = created
                }
            }.getOrNull()

            if (sr != null) {
                voiceState = VoiceSearchUiState.Listening()
                runCatching {
                    sr.startListening(buildSpeechIntent())
                }.onFailure {
                    launchSystemVoice()
                }
            } else {
                launchSystemVoice()
            }
        } else {
            launchSystemVoice()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startLiveRecognizer()
        } else if (hasSystemSpeechActivity) {
            voiceState = VoiceSearchUiState.Notice(
                message = permissionDeniedText,
                canRetry = true,
                showSystemVoiceFallback = true
            )
        } else {
            voiceState = VoiceSearchUiState.Notice(
                message = permissionDeniedText,
                canRetry = true,
                showSystemVoiceFallback = false
            )
        }
    }

    val beginVoiceCapture: () -> Unit = {
        val hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            if (hasAudioPermission) {
                startLiveRecognizer()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        } else {
            launchSystemVoice()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isDisposed.set(true)
            runCatching { recognizerInstance?.cancel() }
            runCatching { recognizerInstance?.destroy() }
            recognizerInstance = null
        }
    }

    val isCurrentlyListening = voiceState is VoiceSearchUiState.Listening

    return remember(voiceState, isCurrentlyListening) {
        GroceryVoiceSearchController(
            uiState = voiceState,
            isListening = isCurrentlyListening,
            onToggleMic = {
                if (isCurrentlyListening) {
                    stopLiveRecognizer()
                } else {
                    beginVoiceCapture()
                }
            },
            onStopListening = stopLiveRecognizer,
            onRetry = beginVoiceCapture,
            onLaunchSystemPrompt = launchSystemVoice,
            onDismissNotice = { voiceState = VoiceSearchUiState.Idle }
        )
    }
}

@Composable
fun HomeVoiceSearchPanel(
    controller: GroceryVoiceSearchController,
    modifier: Modifier = Modifier
) {
    val state = controller.uiState
    AnimatedVisibility(
        visible = state !is VoiceSearchUiState.Idle,
        enter = expandVertically(tween(200)) + fadeIn(tween(180)),
        exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
        modifier = modifier
    ) {
        when (state) {
            VoiceSearchUiState.Idle -> Unit
            is VoiceSearchUiState.Listening -> {
                VoiceListeningCard(
                    partialText = state.partialText,
                    soundLevel = state.soundLevel,
                    onStopClick = controller.onStopListening
                )
            }

            is VoiceSearchUiState.Notice -> {
                VoiceNoticeBanner(
                    notice = state,
                    onRetryClick = controller.onRetry,
                    onSystemVoiceClick = controller.onLaunchSystemPrompt,
                    onDismissClick = controller.onDismissNotice
                )
            }
        }
    }
}

@Composable
private fun VoiceListeningCard(
    partialText: String,
    soundLevel: Float,
    onStopClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_pulse_loop")
    val ambientPulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voice_ambient_pulse"
    )
    val animatedLevel by animateFloatAsState(
        targetValue = soundLevel,
        animationSpec = tween(110),
        label = "voice_rms_level"
    )

    val colorScheme = MaterialTheme.colorScheme
    Surface(
        color = colorScheme.primaryContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_voice_listening_panel")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (size.width <= 0f || size.height <= 0f) return@Canvas
                    val baseRadius = size.minDimension * 0.34f
                    val outerRadius = baseRadius + (size.minDimension * 0.16f * (ambientPulse * 0.6f + animatedLevel * 0.4f))
                    drawCircle(
                        color = QuickGreen.copy(alpha = 0.16f),
                        radius = outerRadius
                    )
                    drawCircle(
                        color = QuickGreen.copy(alpha = 0.28f),
                        radius = baseRadius + (size.minDimension * 0.08f * animatedLevel)
                    )
                }
                Surface(
                    color = QuickGreen,
                    shape = CircleShape,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (partialText.isBlank()) {
                        stringResource(R.string.voice_search_listening_title)
                    } else {
                        "“$partialText”"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.voice_search_listening_hint),
                    fontSize = 11.5.sp,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            FilledTonalButton(
                onClick = onStopClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colorScheme.surface,
                    contentColor = colorScheme.primary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.testTag("home_voice_stop_button")
            ) {
                Text(
                    text = "Stop",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun VoiceNoticeBanner(
    notice: VoiceSearchUiState.Notice,
    onRetryClick: () -> Unit,
    onSystemVoiceClick: () -> Unit,
    onDismissClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    Surface(
        color = if (isDark) Color(0xFF422006).copy(alpha = 0.65f) else Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, if (isDark) Color(0xFFB45309).copy(alpha = 0.7f) else Color(0xFFFDE68A)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_voice_notice_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.MicOff,
                contentDescription = null,
                tint = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notice.message,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface
                )
                if (notice.canRetry || notice.showSystemVoiceFallback) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (notice.canRetry) {
                            TextButton(
                                onClick = onRetryClick,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("home_voice_retry_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Try Again",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary
                                )
                            }
                        }
                        if (notice.showSystemVoiceFallback) {
                            TextButton(
                                onClick = onSystemVoiceClick,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("home_voice_system_fallback_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = colorScheme.onSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Voice Prompt",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
            IconButton(
                onClick = onDismissClick,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("home_voice_dismiss_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss voice notice",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
