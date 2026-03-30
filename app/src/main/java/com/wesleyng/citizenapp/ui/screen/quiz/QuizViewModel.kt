package com.wesleyng.citizenapp.ui.screen.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wesleyng.citizenapp.data.audio.AndroidTtsEngine
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.repository.ProgressRepository
import com.wesleyng.citizenapp.domain.usecase.quiz.GenerateQuizUseCase
import com.wesleyng.citizenapp.domain.usecase.quiz.QuizQuestion
import com.wesleyng.citizenapp.domain.usecase.quiz.SaveQuizResultUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val generateQuizUseCase: GenerateQuizUseCase,
    private val saveQuizResultUseCase: SaveQuizResultUseCase,
    private val progressRepository: ProgressRepository,
    private val ttsEngine: AndroidTtsEngine
): ViewModel()  {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    /**
     * Generate a quiz with the specified number of questions
     */
    fun generateQuiz(
        questionCount: Int,
        version: CivicVersion = CivicVersion.VERSION_2025,
        language: LanguageCode = LanguageCode.EN
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val questions = generateQuizUseCase(version, language, questionCount)

                if (questions.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "No questions available for this quiz"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            questions = questions,
                            totalQuestions = questions.size,
                            currentQuestionIndex = 0,
                            quizStarted = true,
                            version = version,
                            language = language
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to generate quiz"
                    )
                }
            }
        }
    }

    /**
     * Submit an answer for the current question
     * Also records progress for the question
     */
    fun submitAnswer(answer: String) {
        val currentState = _uiState.value
        val currentQuestion = currentState.questions.getOrNull(currentState.currentQuestionIndex)

        if (currentQuestion != null) {
            val isCorrect = answer == currentQuestion.correctAnswer

            val updatedAnswers = currentState.userAnswers + (currentQuestion.id to answer)
            val newCorrectCount = if (isCorrect) currentState.correctAnswers + 1 else currentState.correctAnswers
            val newIncorrectCount = if (!isCorrect) currentState.incorrectAnswers + 1 else currentState.incorrectAnswers

            _uiState.update {
                it.copy(
                    userAnswers = updatedAnswers,
                    correctAnswers = newCorrectCount,
                    incorrectAnswers = newIncorrectCount,
                    showAnswer = true,
                    selectedAnswer = answer
                )
            }

            // Record progress for this question
            viewModelScope.launch {
                try {
                    progressRepository.recordAnswer(
                        questionId = currentQuestion.id,
                        version = currentState.version,
                        isCorrect = isCorrect
                    )
                } catch (e: Exception) {
                    // Log error but don't interrupt quiz flow
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * Move to the next question
     */
    fun nextQuestion() {
        val currentState = _uiState.value

        if (currentState.currentQuestionIndex < currentState.totalQuestions - 1) {
            val newIndex = currentState.currentQuestionIndex + 1
            val nextQuestion = currentState.questions.getOrNull(newIndex)
            val nextAnswer = currentState.userAnswers[nextQuestion?.id]

            _uiState.update {
                it.copy(
                    currentQuestionIndex = newIndex,
                    showAnswer = nextAnswer != null, // Show answer if it was previously answered
                    selectedAnswer = nextAnswer, // Restore the previously selected answer
                    showTranslation = false // Reset translation toggle
                )
            }
        } else {
            // Quiz completed
            finishQuiz()
        }
    }

    /**
     * Move to the previous question
     */
    fun previousQuestion() {
        val currentState = _uiState.value

        if (currentState.currentQuestionIndex > 0) {
            val newIndex = currentState.currentQuestionIndex - 1
            val previousQuestion = currentState.questions.getOrNull(newIndex)
            val previousAnswer = currentState.userAnswers[previousQuestion?.id]

            _uiState.update {
                it.copy(
                    currentQuestionIndex = newIndex,
                    showAnswer = previousAnswer != null, // Show answer if it was previously answered
                    selectedAnswer = previousAnswer, // Restore the previously selected answer
                    showTranslation = false // Reset translation toggle
                )
            }
        }
    }

    /**
     * Finish the quiz and save results
     */
    private fun finishQuiz() {
        viewModelScope.launch {
            val currentState = _uiState.value

            try {
                saveQuizResultUseCase(
                    version = currentState.version,
                    questionCount = currentState.totalQuestions,
                    correctAnswers = currentState.correctAnswers,
                    incorrectAnswers = currentState.incorrectAnswers
                )

                _uiState.update {
                    it.copy(
                        quizCompleted = true,
                        showAnswer = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Failed to save quiz results: ${e.message}")
                }
            }
        }
    }

    /**
     * Reset the quiz to start over
     */
    fun resetQuiz() {
        _uiState.value = QuizUiState()
    }

    /**
     * Speak the question text using TTS
     */
    fun speakQuestion() {
        val currentState = _uiState.value
        val currentQuestion = currentState.questions.getOrNull(currentState.currentQuestionIndex)

        currentQuestion?.let {
            ttsEngine.speak(it.question)
        }
    }

    /**
     * Speak the correct answer using TTS
     */
    fun speakAnswer() {
        val currentState = _uiState.value
        val currentQuestion = currentState.questions.getOrNull(currentState.currentQuestionIndex)

        currentQuestion?.let {
            ttsEngine.speak(it.correctAnswer)
        }
    }

    /**
     * Stop TTS
     */
    fun stopSpeaking() {
        ttsEngine.stop()
    }

    /**
     * Toggle showing translation (if needed in the future)
     */
    fun toggleTranslation() {
        _uiState.update { it.copy(showTranslation = !it.showTranslation) }
    }

    override fun onCleared() {
        super.onCleared()
        ttsEngine.release()
    }
}

data class QuizUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val totalQuestions: Int = 0,
    val userAnswers: Map<Int, String> = emptyMap(), // questionId to answer
    val correctAnswers: Int = 0,
    val incorrectAnswers: Int = 0,
    val quizStarted: Boolean = false,
    val quizCompleted: Boolean = false,
    val showAnswer: Boolean = false,
    val selectedAnswer: String? = null,
    val version: CivicVersion = CivicVersion.VERSION_2025,
    val language: LanguageCode = LanguageCode.EN,
    val showTranslation: Boolean = false
)
