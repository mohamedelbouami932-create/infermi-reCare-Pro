package com.example.ui.assistant

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AiChatMessage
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
    val status: AssistantStatus = AssistantStatus.Idle,
    val lastFailedPrompt: String? = null
)

class AssistantViewModel(
    private val aiRepository: ClinicalAiRepository = ClinicalAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

    val quickPrompts: List<Pair<String, String>> = listOf(
        "Expliquer un bilan biologique" to
            "Peux-tu m'expliquer comment interpréter rapidement une NFS et un ionogramme sanguin pour une surveillance infirmière ?",
        "Effets secondaires d'un médicament" to
            "Quels sont les principaux effets indésirables et la surveillance infirmière pour les corticoïdes et les anticoagulants (HBPM/AVK) ?",
        "Préparer une transmission ciblée (DAR)" to
            "Aide-moi à rédiger un modèle structuré de transmission ciblée (Données, Actions, Résultats) pour un patient fébrile à 38,9°C avec SpO2 à 90%."
    )

    fun onInputChanged(value: String) {
        _uiState.update { it.copy(inputText = value) }
    }

    fun sendQuickPrompt(fullPrompt: String) {
        sendPrompt(fullPrompt)
    }

    fun sendCurrentInput() {
        val text = _uiState.value.inputText.trim()
        if (text.isEmpty()) return
        _uiState.update { it.copy(inputText = "") }
        sendPrompt(text)
    }

    fun retryLastPrompt() {
        val failedPrompt = _uiState.value.lastFailedPrompt ?: return
        _uiState.update { state ->
            state.copy(
                messages = state.messages.dropLastWhile { it.isError },
                lastFailedPrompt = null
            )
        }
        sendPrompt(failedPrompt, skipAddingUserMessage = true)
    }

    fun clearConversation() {
        activeJob?.cancel()
        _uiState.update {
            AssistantUiState(inputText = "")
        }
    }

    private fun sendPrompt(prompt: String, skipAddingUserMessage: Boolean = false) {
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
                        text = prompt
                    ),
                    status = AssistantStatus.Loading,
                    lastFailedPrompt = null
                )
            }
        } else {
            _uiState.update { it.copy(status = AssistantStatus.Loading, lastFailedPrompt = null) }
        }

        activeJob = viewModelScope.launch {
            var assistantMessageCreated = false
            try {
                aiRepository.streamChatReply(
                    historyMessages = priorHistory,
                    userPrompt = prompt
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
                val errorText = "Délai d'attente dépassé. Vérifiez votre connexion réseau et réessayez."
                appendErrorState(errorText, prompt)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat request failed", e)
                val errorText = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Impossible de contacter l'assistant IA."
                appendErrorState(errorText, prompt)
            }
        }
    }

    private fun appendErrorState(errorText: String, failedPrompt: String) {
        _uiState.update { state ->
            state.copy(
                status = AssistantStatus.Error(errorText),
                lastFailedPrompt = failedPrompt,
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
