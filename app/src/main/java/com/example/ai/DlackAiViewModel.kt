package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "DlackAiVM"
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

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis(),
)

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

class DlackAiViewModel : ViewModel() {

    private val systemPrompt = content {
        text(
            "أنت Dlack AI، المساعد الذكي الرسمي داخل تطبيق التواصل الاجتماعي العربي Dlack. " +
                "أجب دائماً باللغة العربية الواضحة واللطيفة وبأسلوب عملي ومختصر إلا إذا طلب المستخدم التفصيل أو لغة أخرى. " +
                "ساعد المستخدمين في كتابة المنشورات والريلز، اقتراح أفكار إبداعية للمحتوى، صياغة أوصاف منتجات السوق (Marketplace)، " +
                "الرد على التعليقات باحترافية، والإجابة عن الأسئلة العامة."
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
            systemInstruction = systemPrompt,
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency low safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val chatHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _responseState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val responseState: StateFlow<AiResponseState> = _responseState.asStateFlow()

    private var lastFailedPrompt: String? = null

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
        block: suspend (GenerativeModel) -> T,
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
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun sendMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty()) return
        if (_responseState.value is AiResponseState.Loading || _responseState.value is AiResponseState.Streaming) {
            return
        }

        lastFailedPrompt = null
        val userMessage = AiChatMessage(
            id = "u_${System.currentTimeMillis()}_${_messages.value.size}",
            isUser = true,
            text = prompt,
        )
        _messages.value = _messages.value + userMessage
        executePrompt(prompt)
    }

    fun retryLastFailed() {
        val prompt = lastFailedPrompt ?: return
        if (_responseState.value is AiResponseState.Loading || _responseState.value is AiResponseState.Streaming) {
            return
        }
        lastFailedPrompt = null
        executePrompt(prompt)
    }

    private fun executePrompt(prompt: String) {
        viewModelScope.launch {
            _responseState.value = AiResponseState.Loading
            try {
                val historySnapshot = chatHistory.toList()
                val fullReply = runWithFallback { model ->
                    val chat = model.startChat(history = historySnapshot)
                    val buffer = StringBuilder()
                    chat.sendMessageStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _responseState.value = AiResponseState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString().trim()
                }

                if (fullReply.isNotBlank()) {
                    chatHistory.add(content("user") { text(prompt) })
                    chatHistory.add(content("model") { text(fullReply) })
                    val assistantMessage = AiChatMessage(
                        id = "a_${System.currentTimeMillis()}_${_messages.value.size}",
                        isUser = false,
                        text = fullReply,
                    )
                    _messages.value = _messages.value + assistantMessage
                    _responseState.value = AiResponseState.Idle
                } else {
                    lastFailedPrompt = prompt
                    _responseState.value = AiResponseState.Error("لم يصل رد من المساعد الذكي، حاول مرة أخرى.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out after fallback attempt", e)
                lastFailedPrompt = prompt
                _responseState.value = AiResponseState.Error("انتهت مهلة الاتصال بالمساعد الذكي. يرجى المحاولة مرة أخرى.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI chat failed", e)
                lastFailedPrompt = prompt
                _responseState.value = AiResponseState.Error(
                    e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "حدث خطأ أثناء الاتصال بالمساعد الذكي."
                )
            }
        }
    }

    fun clearChat() {
        chatHistory.clear()
        _messages.value = emptyList()
        _responseState.value = AiResponseState.Idle
        lastFailedPrompt = null
    }
}
