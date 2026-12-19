package com.example.ui.assistant

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiReplyLanguage
import com.example.data.repository.ClinicalAiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "AssistantViewModel"

sealed interface AssistantStatus {
    data object Idle : AssistantStatus
    data object Loading : AssistantStatus
    data object Streaming : AssistantStatus
    data class Error(val message: String) : AssistantStatus
}

data class AssistantUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val inputText: String = "",
    val pendingImage: Bitmap? = null,
    val selectedLanguage: AiReplyLanguage = AiReplyLanguage.AUTO,
    val isListening: Boolean = false,
    val statusNotice: String? = null,
    val status: AssistantStatus = AssistantStatus.Idle,
    val lastFailedPrompt: String? = null,
    val lastFailedImage: Bitmap? = null
)

class AssistantViewModel(
    private val aiRepository: ClinicalAiRepository = ClinicalAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

    val quickPrompts: List<Pair<String, String>> = listOf(
        "سلام" to "سلام",
        "العلامات الحيوية" to
            "اشرح لي العلامات الحيوية (les paramètres vitaux) وقيمها الطبيعية بطريقة منظمة وسهلة للحفظ للامتحان.",
        "Soins de base" to
            "Chre7 liya b tariqa mndma la règle des 5 B w l'hygiène des mains f les soins de base.",
        "HTA & Diabète" to
            "3tini résumé mratab 3la l'HTA w l'diabète (signes, seuils, rôle infirmier)."
    )

    fun selectLanguage(language: AiReplyLanguage) {
        _uiState.update { it.copy(selectedLanguage = language) }
    }

    fun onInputChanged(value: String) {
        _uiState.update { it.copy(inputText = value, statusNotice = null) }
    }

    fun attachImage(bitmap: Bitmap) {
        _uiState.update { it.copy(pendingImage = bitmap, statusNotice = null) }
    }

    fun clearPendingImage() {
        _uiState.update { it.copy(pendingImage = null) }
    }

    fun setListening(listening: Boolean) {
        _uiState.update { it.copy(isListening = listening) }
    }

    fun showNotice(message: String?) {
        _uiState.update { it.copy(statusNotice = message) }
    }

    fun applyVoiceText(recognizedText: String) {
        val cleaned = recognizedText.trim()
        if (cleaned.isEmpty()) return
        _uiState.update { state ->
            val updated = if (state.inputText.isBlank()) {
                cleaned
            } else {
                "${state.inputText.trim()} $cleaned"
            }
            state.copy(inputText = updated, isListening = false, statusNotice = null)
        }
    }

    fun sendQuickPrompt(fullPrompt: String) {
        sendPrompt(prompt = fullPrompt, imageBitmap = null)
    }

    fun sendCurrentInput() {
        val currentState = _uiState.value
        val typedText = currentState.inputText.trim()
        val image = currentState.pendingImage
        if (typedText.isEmpty() && image == null) return

        val finalPrompt = if (typedText.isEmpty() && image != null) {
            "Chre7 liya had l'cours / had s-sfha b darija w lkhasso liya f noqat mratbin l'examen."
        } else {
            typedText
        }

        _uiState.update { it.copy(inputText = "", pendingImage = null, statusNotice = null) }
        sendPrompt(prompt = finalPrompt, imageBitmap = image)
    }

    fun retryLastPrompt() {
        val failedPrompt = _uiState.value.lastFailedPrompt ?: return
        val failedImage = _uiState.value.lastFailedImage
        _uiState.update { state ->
            state.copy(
                messages = state.messages.dropLastWhile { it.isError },
                lastFailedPrompt = null,
                lastFailedImage = null
            )
        }
        sendPrompt(
            prompt = failedPrompt,
            imageBitmap = failedImage,
            skipAddingUserMessage = true
        )
    }

    fun clearConversation() {
        activeJob?.cancel()
        val lang = _uiState.value.selectedLanguage
        _uiState.update { AssistantUiState(selectedLanguage = lang) }
    }

    private fun sendPrompt(
        prompt: String,
        imageBitmap: Bitmap?,
        skipAddingUserMessage: Boolean = false
    ) {
        if (_uiState.value.status is AssistantStatus.Loading ||
            _uiState.value.status is AssistantStatus.Streaming
        ) {
            return
        }

        val priorHistory = _uiState.value.messages.filter { !it.isError }
        val userMsgId = UUID.randomUUID().toString()
        val assistantMsgId = UUID.randomUUID().toString()

        if (!skipAddingUserMessage) {
            _uiState.update { state ->
                state.copy(
                    messages = state.messages + AiChatMessage(
                        id = userMsgId,
                        isUser = true,
                        text = prompt,
                        imageBitmap = imageBitmap
                    ),
                    status = AssistantStatus.Loading,
                    lastFailedPrompt = null,
                    lastFailedImage = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    status = AssistantStatus.Loading,
                    lastFailedPrompt = null,
                    lastFailedImage = null
                )
            }
        }

        val chosenLanguage = _uiState.value.selectedLanguage
        activeJob = viewModelScope.launch {
            var assistantMessageCreated = false
            try {
                aiRepository.streamChatReply(
                    historyMessages = priorHistory,
                    userPrompt = prompt,
                    imageBitmap = imageBitmap,
                    replyLanguage = chosenLanguage
                ).collect { accumulatedText ->
                    if (!assistantMessageCreated) {
                        assistantMessageCreated = true
                        _uiState.update { state ->
                            state.copy(
                                status = AssistantStatus.Streaming,
                                messages = state.messages + AiChatMessage(
                                    id = assistantMsgId,
                                    isUser = false,
                                    text = accumulatedText
                                )
                            )
                        }
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                status = AssistantStatus.Streaming,
                                messages = state.messages.map { msg ->
                                    if (msg.id == assistantMsgId) {
                                        msg.copy(text = accumulatedText)
                                    } else {
                                        msg
                                    }
                                }
                            )
                        }
                    }
                }
                _uiState.update { it.copy(status = AssistantStatus.Idle) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat request timed out", e)
                appendErrorState(
                    errorText = "T3attal l'jawab chwiya. Chouf l'connexion w 3awed jarrab.",
                    failedPrompt = prompt,
                    failedImage = imageBitmap
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat request failed", e)
                val errorText = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Ma qdernach ntaslo b l'assistant IA daba."
                appendErrorState(errorText, prompt, imageBitmap)
            }
        }
    }

    private fun appendErrorState(
        errorText: String,
        failedPrompt: String,
        failedImage: Bitmap?
    ) {
        _uiState.update { state ->
            state.copy(
                status = AssistantStatus.Error(errorText),
                lastFailedPrompt = failedPrompt,
                lastFailedImage = failedImage,
                messages = state.messages + AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = errorText,
                    isError = true
                )
            )
        }
    }
}
