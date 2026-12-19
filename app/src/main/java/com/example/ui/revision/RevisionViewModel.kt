package com.example.ui.revision

import androidx.lifecycle.ViewModel
import com.example.data.model.FlashcardCategory
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion
import com.example.data.model.RevisionCatalog
import com.example.data.model.RevisionFlashcard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class RevisionMode(val labelFr: String) {
    QCM("QCM Examen"),
    FLASHCARDS("Flashcards")
}

data class RevisionUiState(
    val mode: RevisionMode = RevisionMode.QCM,
    // QCM state
    val selectedQuizCategory: QuizCategory = QuizCategory.TOUS,
    val quizQuestions: List<QuizQuestion> = RevisionCatalog.quizQuestions,
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val score: Int = 0,
    val isQuizFinished: Boolean = false,
    // Flashcards state
    val selectedFlashcardCategory: FlashcardCategory = FlashcardCategory.TOUS,
    val flashcards: List<RevisionFlashcard> = RevisionCatalog.flashcards,
    val currentCardIndex: Int = 0,
    val isCardFlipped: Boolean = false,
    val knownCardIds: Set<String> = emptySet()
) {
    val currentQuestion: QuizQuestion?
        get() = quizQuestions.getOrNull(currentQuestionIndex)

    val currentCard: RevisionFlashcard?
        get() = flashcards.getOrNull(currentCardIndex)

    val knownInCurrentDeck: Int
        get() = flashcards.count { it.id in knownCardIds }
}

class RevisionViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RevisionUiState())
    val uiState: StateFlow<RevisionUiState> = _uiState.asStateFlow()

    fun selectMode(mode: RevisionMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    // --- QCM ---
    fun selectQuizCategory(category: QuizCategory) {
        val filtered = if (category == QuizCategory.TOUS) {
            RevisionCatalog.quizQuestions
        } else {
            RevisionCatalog.quizQuestions.filter { it.category == category }
        }
        _uiState.update {
            it.copy(
                selectedQuizCategory = category,
                quizQuestions = filtered,
                currentQuestionIndex = 0,
                selectedOptionIndex = null,
                score = 0,
                isQuizFinished = false
            )
        }
    }

    fun answerQuestion(optionIndex: Int) {
        val state = _uiState.value
        if (state.selectedOptionIndex != null || state.isQuizFinished) return
        val question = state.currentQuestion ?: return
        val isCorrect = optionIndex == question.correctIndex
        _uiState.update {
            it.copy(
                selectedOptionIndex = optionIndex,
                score = if (isCorrect) it.score + 1 else it.score
            )
        }
    }

    fun nextQuestion() {
        _uiState.update { state ->
            val nextIdx = state.currentQuestionIndex + 1
            if (nextIdx >= state.quizQuestions.size) {
                state.copy(isQuizFinished = true)
            } else {
                state.copy(
                    currentQuestionIndex = nextIdx,
                    selectedOptionIndex = null
                )
            }
        }
    }

    fun restartQuiz() {
        _uiState.update {
            it.copy(
                currentQuestionIndex = 0,
                selectedOptionIndex = null,
                score = 0,
                isQuizFinished = false
            )
        }
    }

    // --- Flashcards ---
    fun selectFlashcardCategory(category: FlashcardCategory) {
        val filtered = if (category == FlashcardCategory.TOUS) {
            RevisionCatalog.flashcards
        } else {
            RevisionCatalog.flashcards.filter { it.category == category }
        }
        _uiState.update {
            it.copy(
                selectedFlashcardCategory = category,
                flashcards = filtered,
                currentCardIndex = 0,
                isCardFlipped = false
            )
        }
    }

    fun flipCard() {
        _uiState.update { it.copy(isCardFlipped = !it.isCardFlipped) }
    }

    fun nextCard() {
        _uiState.update { state ->
            if (state.flashcards.isEmpty()) return@update state
            val next = (state.currentCardIndex + 1) % state.flashcards.size
            state.copy(currentCardIndex = next, isCardFlipped = false)
        }
    }

    fun previousCard() {
        _uiState.update { state ->
            if (state.flashcards.isEmpty()) return@update state
            val prev = if (state.currentCardIndex - 1 < 0) state.flashcards.lastIndex else state.currentCardIndex - 1
            state.copy(currentCardIndex = prev, isCardFlipped = false)
        }
    }

    fun toggleCurrentCardKnown() {
        _uiState.update { state ->
            val card = state.currentCard ?: return@update state
            val updated = if (card.id in state.knownCardIds) {
                state.knownCardIds - card.id
            } else {
                state.knownCardIds + card.id
            }
            state.copy(knownCardIds = updated)
        }
    }
}
