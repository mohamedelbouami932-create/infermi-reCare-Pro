package com.example.data.repository

import android.util.Log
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "ClinicalAiRepository"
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
    "deadline exceeded"
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

class ClinicalAiRepository {

    private val clinicalSystemInstruction: Content = content {
        text(
            """
            Tu es NurseCare IA, un assistant clinique bienveillant et rigoureux conçu pour les infirmiers polyvalents et étudiants en soins infirmiers francophones (contexte hospitalier marocain et francophone).
            Règles de réponse :
            1. Réponds toujours en français clair, structuré (listes à puces concises, valeurs normales, éléments de surveillance).
            2. Pour les transmissions ciblées, utilise systématiquement le format DAR (Données, Actions, Résultats).
            3. Pour les médicaments, indique : classe, principales indications, effets indésirables majeurs et points de surveillance infirmière (constantes, bilan biologique, compatibilités IV).
            4. Pour les bilans biologiques, rappelle les valeurs usuelles adultes et les signes cliniques d'alerte.
            5. Ne pose jamais de diagnostic médical définitif et ne prescris pas ; rappelle brièvement de valider toute conduite avec le médecin ou le protocole du service en cas de situation critique.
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
            systemInstruction = clinicalSystemInstruction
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

    fun streamChatReply(
        historyMessages: List<AiChatMessage>,
        userPrompt: String
    ): Flow<String> = flow {
        val sdkHistory = historyMessages
            .filter { !it.isError && it.text.isNotBlank() }
            .map { msg ->
                content(role = if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }

        var emittedAnyText = false

        suspend fun executeOnModel(model: GenerativeModel, timeoutMs: Long) {
            withTimeout(timeoutMs) {
                val chat = model.startChat(history = sdkHistory)
                val buffer = StringBuilder()
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emittedAnyText = true
                        buffer.append(delta)
                        emit(buffer.toString())
                    }
                }
                if (buffer.isBlank()) {
                    throw IllegalStateException("L'assistant a renvoyé une réponse vide.")
                }
            }
        }

        try {
            executeOnModel(primaryModel, PRIMARY_TIMEOUT_MS)
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (emittedAnyText) throw e
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            executeOnModel(fallbackModel, FALLBACK_TIMEOUT_MS)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (emittedAnyText || !isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
            executeOnModel(fallbackModel, FALLBACK_TIMEOUT_MS)
        }
    }
}
