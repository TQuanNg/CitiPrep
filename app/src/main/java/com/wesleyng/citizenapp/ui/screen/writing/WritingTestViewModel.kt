package com.wesleyng.citizenapp.ui.screen.writing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wesleyng.citizenapp.data.audio.AndroidTtsEngine
import com.wesleyng.citizenapp.data.model.WritingTestSentence
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.domain.usecase.quiz.SaveQuizResultUseCase
import com.wesleyng.citizenapp.domain.usecase.writing.GenerateWritingTestUseCase
import com.wesleyng.citizenapp.domain.usecase.writing.ValidateWritingAnswerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WritingTestViewModel @Inject constructor(
    private val generateWritingTestUseCase: GenerateWritingTestUseCase,
    private val saveWritingTestResultUseCase: SaveQuizResultUseCase,
    private val validateWritingAnswerUseCase: ValidateWritingAnswerUseCase,
    private val ttsEngine: AndroidTtsEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(WritingTestUiState())
    val uiState: StateFlow<WritingTestUiState> = _uiState.asStateFlow()

    fun generateWritingTest(questionCount: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val questions = generateWritingTestUseCase(questionCount)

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
                            testStarted = true
                        )
                    }

                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to generate writing test"
                    )
                }
            }
        }


    }

    fun nextQuestion() {
        val currentState = _uiState.value

        if (currentState.currentQuestionIndex < currentState.totalQuestions - 1) {
            _uiState.update {
                it.copy(
                    currentQuestionIndex = it.currentQuestionIndex + 1,
                    userAnswers = null,
                    showAnswer = false,
                    showTranslation = false,
                    isCurrentAnswerCorrect = false,
                    answerFeedback = ""
                )
            }
        } else {
            finishTest()
        }
    }

    fun submitAnswer() {
        val currentState = _uiState.value
        val currentQuestion = currentState.questions.getOrNull(currentState.currentQuestionIndex)

        if (currentQuestion != null && currentState.userAnswers != null) {
            val validationResult = validateWritingAnswerUseCase(currentState.userAnswers, currentQuestion.en)

            val updatedCorrect = if (validationResult.isCorrect) currentState.correctAnswer + 1 else currentState.correctAnswer
            val updatedIncorrect = if (!validationResult.isCorrect) currentState.incorrectAnswers + 1 else currentState.incorrectAnswers

            _uiState.update {
                it.copy(
                    correctAnswer = updatedCorrect,
                    incorrectAnswers = updatedIncorrect,
                    showAnswer = true,
                    isCurrentAnswerCorrect = validationResult.isCorrect,
                    answerFeedback = validationResult.feedback
                )
            }
        }
    }

    fun finishTest() {
        viewModelScope.launch {
            val currentState = _uiState.value

            try {
                saveWritingTestResultUseCase(
                    version = currentState.version,
                    correctAnswers = currentState.correctAnswer,
                    incorrectAnswers = currentState.incorrectAnswers,
                    questionCount = currentState.totalQuestions
                )

                _uiState.update {
                    it.copy(
                        testCompleted = true
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        testCompleted = true
                    )
                }
            }
        }
    }

    fun speakQuestion() {
        val currentState = _uiState.value
        val currentQuestion = currentState.questions.getOrNull(currentState.currentQuestionIndex)

        currentQuestion?.let {
            ttsEngine.speak(it.en)
        }
    }

    fun stopSpeaking() {
        ttsEngine.stop()
    }

    fun toggleTranslation() {
        _uiState.update { it.copy(showTranslation = !it.showTranslation) }
    }

    fun updateAnswer(answer: String) {
        _uiState.update { it.copy(userAnswers = answer) }
    }

    override fun onCleared() {
        super.onCleared()
        ttsEngine.stop()
    }

}
data class WritingTestUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val questions: List<WritingTestSentence> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val totalQuestions: Int = 0,
    val userAnswers: String? = null,
    val correctAnswer: Int = 0,
    val incorrectAnswers: Int = 0,
    val testStarted: Boolean = false,
    val testCompleted: Boolean = false,
    val showAnswer: Boolean = false,
    val showTranslation: Boolean = false,
    val version: CivicVersion = CivicVersion.VERSION_2025,
    val isCurrentAnswerCorrect: Boolean = false,
    val answerFeedback: String = ""
)