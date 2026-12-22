package com.maximozzilla.profpm.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.maximozzilla.profpm.data.PmpModule
import com.maximozzilla.profpm.data.PmpRepository
import com.maximozzilla.profpm.data.Question
import com.maximozzilla.profpm.data.SubmitOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QuizState(
    val module: PmpModule,
    /** The subset drawn for this attempt, not the module's whole pool. */
    val questions: List<Question>,
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val streak: Int = 0,
    val isFinished: Boolean = false,
    val selectedOptionIndex: Int? = null,
    val showExplanation: Boolean = false,
    val outcome: SubmitOutcome? = null
)

class QuizViewModel(private val moduleId: String) : ViewModel() {
    private val isWeakSpots = moduleId == PmpRepository.WEAK_SPOTS_ID
    private val module = if (isWeakSpots) PmpRepository.weakSpotsModule()
    else PmpRepository.getModules().first { it.id == moduleId }

    private val _uiState = MutableStateFlow(newAttempt())
    val uiState: StateFlow<QuizState> = _uiState.asStateFlow()

    private fun newAttempt(): QuizState {
        val drawn = (if (isWeakSpots) PmpRepository.drawWeakSpots() else PmpRepository.drawQuestions(module))
            .map { shuffleOptions(it) }
        return QuizState(module = module, questions = drawn)
    }

    /**
     * Shuffles the answer order at presentation time so position cannot be
     * memorised. The stored question is untouched.
     */
    private fun shuffleOptions(question: Question): Question {
        val correctText = question.options[question.correctIndex]
        val reordered = question.options.shuffled()
        return question.copy(
            options = reordered,
            correctIndex = reordered.indexOf(correctText)
        )
    }

    fun selectOption(index: Int) {
        val state = _uiState.value
        if (state.selectedOptionIndex != null) return

        val question = state.questions[state.currentQuestionIndex]
        val isCorrect = index == question.correctIndex
        PmpRepository.recordAnswer(question.id, isCorrect)

        _uiState.value = state.copy(
            selectedOptionIndex = index,
            showExplanation = true,
            score = if (isCorrect) state.score + 1 else state.score,
            streak = if (isCorrect) state.streak + 1 else 0
        )
    }

    fun nextQuestion() {
        val state = _uiState.value
        val nextIndex = state.currentQuestionIndex + 1

        if (nextIndex < state.questions.size) {
            _uiState.value = state.copy(
                currentQuestionIndex = nextIndex,
                selectedOptionIndex = null,
                showExplanation = false
            )
        } else {
            // Weak-spot practice earns no points and never counts toward module
            // achievements, so it cannot be farmed or skew 'complete all modules'.
            val outcome = if (isWeakSpots) null
            else PmpRepository.submitResult(module, state.score, state.questions.size)
            _uiState.value = state.copy(isFinished = true, outcome = outcome)
        }
    }

    /** Retry draws a new set rather than replaying the same questions. */
    fun retry() {
        _uiState.value = newAttempt()
    }
}

class QuizViewModelFactory(private val moduleId: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuizViewModel(moduleId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
