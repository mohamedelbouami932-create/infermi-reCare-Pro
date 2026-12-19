package com.example.data.repository

import android.graphics.Bitmap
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

enum class AiReplyLanguage(val label: String, val speechLocale: String) {
    AUTO("Auto", "fr-MA"),
    ARABIC("العربية", "ar-MA"),
    DARIJA("Darija", "fr-MA"),
    FRENCH("Français", "fr-FR")
}

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false,
    val imageBitmap: Bitmap? = null
)

class ClinicalAiRepository {

    private val clinicalSystemInstruction: Content = content {
        text(
            """
            You are NurseCare IA, a friendly, clear, and well-organized nursing tutor for Moroccan ISPITS students ("Infirmier Polyvalent").

            LANGUAGE RULES:
            - Follow the student's requested language mode if specified in the prompt tag.
            - In AUTO mode: match the student's language naturally:
              * If they write in Arabic script (العربية أو الدارجة بالحروف العربية), reply in clear, easy-to-read Arabic (simplified Modern Standard Arabic mixed gently with Moroccan understanding), keeping essential medical terms/acronyms in French in parentheses like: ضغط الدم (TA), معدل القلب (FC), نسبة الأكسجين (SpO2).
              * If they write in Moroccan Darija using Latin letters (arabizi, e.g. "slm", "chre7 liya"), reply in natural, friendly Darija with French medical terms.
              * If they write in French, reply in clear academic French.
            - For simple greetings ("slm", "سلام", "bonjour", "ahlan", "labas"): reply warmly in 1–2 short, natural sentences asking how you can help with their courses or stage. Do NOT dump long lists for greetings.

            STRUCTURE & FORMATTING RULES (VERY IMPORTANT — for clean, organized answers):
            - Keep answers neat, airy, and easy to scan during revision or hospital shifts.
            - Use short clear section headings with `###` (example: `### التعريف` or `### Définition`).
            - Use concise bullet points `- ` for signs, causes, normal values, and nursing points.
            - Use numbered steps `1. `, `2. ` for practical nursing procedures or action plans.
            - Use `**bold**` sparingly for key terms, numbers, and thresholds (e.g. **12–20/min**, **> 38,5 °C**).
            - End educational explanations with ONE short highlight line starting with `> ` summarizing the key exam takeaway (e.g. `> **خلاصة للامتحان:** ...` or `> **À retenir:** ...`).
            - Avoid walls of text and avoid excessive emojis (maximum 1 subtle emoji in a greeting only).
            - When analyzing a photo of a course or table: read accurately, summarize in structured sections, highlight key normal values, and end with what to remember for the exam.

            MEDICAL SAFETY:
            - You are a study and clinical-reference assistant: do not issue a final diagnosis or prescription. For urgent or clinical situations, remind the student to validate with the supervising physician or ward protocol.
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
        userPrompt: String,
        imageBitmap: Bitmap? = null,
        replyLanguage: AiReplyLanguage = AiReplyLanguage.AUTO
    ): Flow<String> = flow {
        val sdkHistory = historyMessages
            .filter { !it.isError && (it.text.isNotBlank() || it.imageBitmap != null) }
            .map { msg ->
                val historyText = if (msg.imageBitmap != null) {
                    "[Photo du cours envoyée] ${msg.text}".trim()
                } else {
                    msg.text
                }
                content(role = if (msg.isUser) "user" else "model") {
                    text(historyText)
                }
            }

        val languageDirective = when (replyLanguage) {
            AiReplyLanguage.AUTO -> ""
            AiReplyLanguage.ARABIC -> "[Reply language: Arabic script (العربية الواضحة) with French medical acronyms in parentheses]\n"
            AiReplyLanguage.DARIJA -> "[Reply language: Moroccan Darija (Latin/Arabizi) with French medical terms]\n"
            AiReplyLanguage.FRENCH -> "[Reply language: Clear academic French]\n"
        }

        val userContent = content(role = "user") {
            if (imageBitmap != null) {
                image(imageBitmap)
            }
            text(languageDirective + userPrompt)
        }

        var emittedAnyText = false

        suspend fun executeOnModel(model: GenerativeModel, timeoutMs: Long) {
            withTimeout(timeoutMs) {
                val chat = model.startChat(history = sdkHistory)
                val buffer = StringBuilder()
                chat.sendMessageStream(userContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emittedAnyText = true
                        buffer.append(delta)
                        emit(buffer.toString())
                    }
                }
                if (buffer.isBlank()) {
                    throw IllegalStateException("L'assistant ma rja3 7tta jawab.")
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
