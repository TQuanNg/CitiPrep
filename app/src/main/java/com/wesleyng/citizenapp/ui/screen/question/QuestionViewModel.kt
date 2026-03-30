package com.wesleyng.citizenapp.ui.screen.question

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wesleyng.citizenapp.data.audio.AndroidTtsEngine
import com.wesleyng.citizenapp.data.model.CitizenshipQuestion
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.FeatureType
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.repository.BookmarkRepository
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuestionViewModel @Inject constructor(
    private val civicsRepository: CivicsRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val ttsEngine: AndroidTtsEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestionUiState())
    val uiState: StateFlow<QuestionUiState> = _uiState.asStateFlow()

    private var allQuestions: List<CitizenshipQuestion> = emptyList()
    private val questionsPerPage = 20
    private var isInitialized = false

    /**
     * Initialize questions - call this from UI instead of init block
     */
    fun initialize() {
        if (!isInitialized) {
            isInitialized = true
            loadQuestions()
        }
    }

    /**
     * Load questions by version
     */
    fun loadQuestions(version: CivicVersion = CivicVersion.VERSION_2025) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                allQuestions = civicsRepository.getQuestionsByVersion(version)

                if (allQuestions.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "No questions found for this version"
                        )
                    }
                } else {
                    // Extract all unique categories
                    val categories = listOf("All") + allQuestions.map { it.category }.distinct().sorted()

                    // Update UI state first to stop loading indicator
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            version = version,
                            totalQuestions = allQuestions.size,
                            totalPages = (allQuestions.size + questionsPerPage - 1) / questionsPerPage,
                            availableCategories = categories,
                            selectedCategory = "All"
                        )
                    }

                    // Load first page asynchronously (non-blocking)
                    updateCurrentPage(0)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load questions"
                    )
                }
            }
        }
    }

    /**
     * Navigate to a specific page
     */
    private fun updateCurrentPage(pageIndex: Int) {
        val startIndex = pageIndex * questionsPerPage
        val endIndex = minOf(startIndex + questionsPerPage, allQuestions.size)
        val pageQuestions = allQuestions.subList(startIndex, endIndex)

        _uiState.update {
            it.copy(
                currentPage = pageIndex,
                currentPageQuestions = pageQuestions,
                currentQuestionIndex = 0,
                currentQuestion = pageQuestions.firstOrNull()
            )
        }

        // Check bookmarks asynchronously to avoid blocking UI
        viewModelScope.launch {
            checkAllBookmarkStatuses()
        }
    }

    /**
     * Navigate to next question
     */
    fun nextQuestion() {
        val currentState = _uiState.value
        val nextIndex = currentState.currentQuestionIndex + 1

        if (nextIndex < currentState.currentPageQuestions.size) {
            // Move to next question in current page
            _uiState.update {
                it.copy(
                    currentQuestionIndex = nextIndex,
                    currentQuestion = it.currentPageQuestions.getOrNull(nextIndex)
                )
            }
        } else if (currentState.currentPage < currentState.totalPages - 1) {
            // Move to next page
            nextPage()
        }
    }

    /**
     * Navigate to previous question
     */
    fun previousQuestion() {
        val currentState = _uiState.value
        val prevIndex = currentState.currentQuestionIndex - 1

        if (prevIndex >= 0) {
            // Move to previous question in current page
            _uiState.update {
                it.copy(
                    currentQuestionIndex = prevIndex,
                    currentQuestion = it.currentPageQuestions.getOrNull(prevIndex)
                )
            }
        } else if (currentState.currentPage > 0) {
            // Move to previous page
            previousPage()
        }
    }

    /**
     * Navigate to next page
     */
    fun nextPage() {
        val currentState = _uiState.value
        if (currentState.currentPage < currentState.totalPages - 1) {
            updateCurrentPage(currentState.currentPage + 1)
        }
    }

    /**
     * Navigate to previous page
     */
    fun previousPage() {
        val currentState = _uiState.value
        if (currentState.currentPage > 0) {
            updateCurrentPage(currentState.currentPage - 1)
            _uiState.update {
                it.copy(
                    currentQuestionIndex = it.currentPageQuestions.size - 1,
                    currentQuestion = it.currentPageQuestions.lastOrNull()
                )
            }
        }
    }

    /**
     * Toggle bookmark for a specific question by ID
     */
    fun toggleBookmark(questionId: Int) {
        viewModelScope.launch {
            val question = allQuestions.find { it.id == questionId }
            if (question != null) {
                try {
                    bookmarkRepository.toggleBookmark(
                        itemId = question.id,
                        version = question.version,
                        featureType = FeatureType.QUESTION_BANK
                    )
                    // Refresh bookmark status for all questions
                    checkAllBookmarkStatuses()
                } catch (e: Exception) {
                    _uiState.update { it.copy(error = "Failed to toggle bookmark: ${e.message}") }
                }
            }
        }
    }

    /**
     * Check bookmark status for ALL questions (not just current page)
     * This ensures bookmarks from other pages are recognized
     */
    private fun checkAllBookmarkStatuses() {
        viewModelScope.launch {
            val currentState = _uiState.value

            if (allQuestions.isEmpty()) {
                return@launch
            }

            try {
                // Extract ALL question IDs (not just current page)
                val questionIds = allQuestions.map { it.id }
                val version = allQuestions.first().version

                // Single batch query to get all bookmarked IDs
                val bookmarkedIds = bookmarkRepository.getBookmarkedIds(questionIds, version)

                _uiState.update { it.copy(bookmarkedQuestions = bookmarkedIds.toSet()) }
            } catch (_: Exception) {
                // Ignore bookmark check errors
            }
        }
    }

    /**
     * Speak question text by question ID
     * Always uses English since English is always displayed in the main question section
     */
    fun speakQuestionById(questionId: Int, language: LanguageCode = LanguageCode.EN) {
        val question = allQuestions.find { it.id == questionId }
        // Always use English translation for audio since English is always displayed
        val translation = question?.translations?.find { it.language == LanguageCode.EN }

        translation?.let {
            ttsEngine.speak(it.question)
        }
    }

    /**
     * Speak answer text by question ID
     * Always uses English since English is always displayed in the main answer section
     */
    fun speakAnswerById(questionId: Int, language: LanguageCode = LanguageCode.EN) {
        val question = allQuestions.find { it.id == questionId }
        // Always use English translation for audio since English is always displayed
        val translation = question?.translations?.find { it.language == LanguageCode.EN }

        translation?.possibleAnswers?.let { answers ->
            val answerText = answers.joinToString(", ")
            ttsEngine.speak(answerText)
        }
    }

    /**
     * Speak question text using TTS
     * Always uses English since English is always displayed
     */
    fun speakQuestion(language: LanguageCode = LanguageCode.EN) {
        val currentQuestion = _uiState.value.currentQuestion
        // Always use English translation for audio
        val translation = currentQuestion?.translations?.find { it.language == LanguageCode.EN }

        translation?.let {
            ttsEngine.speak(it.question)
        }
    }

    /**
     * Speak answer text using TTS
     * Always uses English since English is always displayed
     */
    fun speakAnswer(language: LanguageCode = LanguageCode.EN) {
        val currentQuestion = _uiState.value.currentQuestion
        // Always use English translation for audio
        val translation = currentQuestion?.translations?.find { it.language == LanguageCode.EN }

        translation?.possibleAnswers?.let { answers ->
            val answerText = answers.joinToString(", ")
            ttsEngine.speak(answerText)
        }
    }

    /**
     * Stop TTS playback
     */
    fun stopSpeaking() {
        ttsEngine.stop()
    }

    /**
     * Auto-play all questions (reads question and answer sequentially)
     * Always uses English for audio
     */
    fun toggleAutoPlay(language: LanguageCode = LanguageCode.EN) {
        _uiState.update { it.copy(isAutoPlaying = !it.isAutoPlaying) }

        if (_uiState.value.isAutoPlaying) {
            startAutoPlay()
        } else {
            stopSpeaking()
        }
    }

    /**
     * Start auto-play mode
     * Always uses English for audio playback
     * Waits for each TTS utterance to complete before moving to the next
     */
    private fun startAutoPlay() {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (!currentState.isAutoPlaying) return@launch

            // Read current question in English and wait for completion
            speakQuestionWithCallback {
                // Only proceed if auto-play is still enabled
                if (!_uiState.value.isAutoPlaying) return@speakQuestionWithCallback

                // Add a small delay between question and answer for better UX
                viewModelScope.launch {
                    kotlinx.coroutines.delay(500)

                    if (_uiState.value.isAutoPlaying) {
                        // Read answer and wait for completion
                        speakAnswerWithCallback {
                            // Only proceed if auto-play is still enabled
                            if (!_uiState.value.isAutoPlaying) return@speakAnswerWithCallback

                            // Add delay between answer and next question
                            viewModelScope.launch {
                                kotlinx.coroutines.delay(500)

                                if (_uiState.value.isAutoPlaying) {
                                    nextQuestion()
                                    // Recursively start autoplay for next question
                                    startAutoPlay()
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Speak question with completion callback
     * Waits for TTS to finish speaking before invoking callback
     */
    private fun speakQuestionWithCallback(onComplete: () -> Unit) {
        val currentQuestion = _uiState.value.currentQuestion
        val translation = currentQuestion?.translations?.find { it.language == LanguageCode.EN }

        translation?.let {
            ttsEngine.speak(it.question, onComplete)
        }
    }

    /**
     * Speak answer with completion callback
     * Waits for TTS to finish speaking before invoking callback
     */
    private fun speakAnswerWithCallback(onComplete: () -> Unit) {
        val currentQuestion = _uiState.value.currentQuestion
        val translation = currentQuestion?.translations?.find { it.language == LanguageCode.EN }

        translation?.possibleAnswers?.let { answers ->
            val answerText = answers.joinToString(", ")
            ttsEngine.speak(answerText, onComplete)
        }
    }

    /**
     * Change language for viewing questions
     */
    fun changeLanguage(language: LanguageCode) {
        _uiState.update { it.copy(selectedLanguage = language) }
    }

    /**
     * Filter by category
     */
    fun filterByCategory(category: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                allQuestions = if (category == "All") {
                    civicsRepository.getQuestionsByVersion(_uiState.value.version)
                } else {
                    civicsRepository.getQuestionsByVersion(_uiState.value.version)
                        .filter { it.category == category }
                }

                updateCurrentPage(0)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        selectedCategory = category,
                        totalQuestions = allQuestions.size,
                        totalPages = (allQuestions.size + questionsPerPage - 1) / questionsPerPage
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to filter questions: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Toggle bookmark filter - show only bookmarked questions
     */
    fun toggleBookmarkFilter() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val currentState = _uiState.value
                val isShowingBookmarks = !currentState.showOnlyBookmarks

                allQuestions = if (isShowingBookmarks) {
                    civicsRepository.getQuestionsByVersion(currentState.version)
                        .filter { currentState.bookmarkedQuestions.contains(it.id) }
                } else {
                    civicsRepository.getQuestionsByVersion(currentState.version)
                }

                // Apply category filter if not "All"
                if (currentState.selectedCategory != "All") {
                    allQuestions = allQuestions.filter { it.category == currentState.selectedCategory }
                }

                updateCurrentPage(0)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showOnlyBookmarks = isShowingBookmarks,
                        totalQuestions = allQuestions.size,
                        totalPages = (allQuestions.size + questionsPerPage - 1) / questionsPerPage
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to filter bookmarks: ${e.message}"
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsEngine.release()
    }
}

data class QuestionUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val currentQuestion: CitizenshipQuestion? = null,
    val currentPageQuestions: List<CitizenshipQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val totalQuestions: Int = 0,
    val version: CivicVersion = CivicVersion.VERSION_2025,
    val selectedLanguage: LanguageCode = LanguageCode.EN,
    val selectedCategory: String = "All",
    val availableCategories: List<String> = emptyList(),
    val bookmarkedQuestions: Set<Int> = emptySet(),
    val isAutoPlaying: Boolean = false,
    val showOnlyBookmarks: Boolean = false
)