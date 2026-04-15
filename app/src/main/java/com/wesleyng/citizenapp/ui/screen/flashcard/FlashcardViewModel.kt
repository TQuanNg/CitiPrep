package com.wesleyng.citizenapp.ui.screen.flashcard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wesleyng.citizenapp.data.dao.FlashcardReviewDao
import com.wesleyng.citizenapp.data.model.local.FlashcardReviewEntity
import com.wesleyng.citizenapp.data.model.local.FlashcardStats
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode
import com.wesleyng.citizenapp.data.model.enums.ReviewQuality
import com.wesleyng.citizenapp.data.repository.FlashcardStatsRepository
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import com.wesleyng.citizenapp.domain.repository.TextToSpeechEngine
import com.wesleyng.citizenapp.domain.usecase.flashcard.Flashcard
import com.wesleyng.citizenapp.domain.usecase.flashcard.GetFlashcadsUseCase
import com.wesleyng.citizenapp.domain.usecase.flashcard.UpdateFlashcardReviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


data class FlashcardUiState(
    val isLoading: Boolean = true,
    val cards: List<Flashcard> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val showReviewButtons: Boolean = false,
    val error: String? = null,
    val totalCards: Int = 0,
    val cardsReviewedToday: Int = 0,
    val showTranslation: Boolean = false
)

@HiltViewModel
class FlashcardViewModel @Inject constructor(
    private val statsRepository: FlashcardStatsRepository,
    private val updateReview: UpdateFlashcardReviewUseCase,
    private val getFlashcards: GetFlashcadsUseCase,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val flashcardReviewDao: FlashcardReviewDao,
    private val ttsEngine: TextToSpeechEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlashcardUiState())
    val uiState: StateFlow<FlashcardUiState> = _uiState.asStateFlow()

    private var isFlashcardMuted: Boolean = false

    init {
        // Observe user preferences to get the daily review count
        // The DataStore automatically resets cardsReviewedToday at midnight
        viewModelScope.launch {
            userPreferencesRepository.userPreferences.collect { prefs ->
                isFlashcardMuted = prefs.flashcardAudioMuted
                ttsEngine.setSpeechRate(prefs.playbackSpeed.rate)
                _uiState.update { it.copy(cardsReviewedToday = prefs.cardsReviewedToday) }
            }
        }
    }

    fun loadFlashcards(version: CivicVersion, language: LanguageCode) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                
                val cards = getFlashcards(version, language)
                
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        cards = cards,
                        currentIndex = 0,
                        totalCards = cards.size,
                        isFlipped = false,
                        showReviewButtons = false,
                        showTranslation = false
                    )
                }

                // Play sound for first card
                cards.firstOrNull()?.let { card ->
                    playCardSound(card, isAnswer = false)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load flashcards"
                    )
                }
            }
        }
    }

    fun flipCard() {
        val wasFlipped = _uiState.value.isFlipped
        _uiState.update {
            it.copy(
                isFlipped = !it.isFlipped,
                showReviewButtons = !it.isFlipped // Show buttons when flipped to answer
            )
        }
        // Play sound based on which side is being shown
        val currentCard = getCurrentCard()
        if (currentCard != null) {
            if (!wasFlipped) {
                // Flipping to answer
                playCardSound(currentCard, isAnswer = true)
            } else {
                // Flipping back to question
                playCardSound(currentCard, isAnswer = false)
            }
        }
    }

    fun toggleTranslation() {
        _uiState.update {
            it.copy(showTranslation = !it.showTranslation)
        }
    }

    fun playCardSound(card: Flashcard, isAnswer: Boolean = false) {
        if (isFlashcardMuted) return
        val text = if (isAnswer) card.answer else card.question
        if (text.isNotEmpty()) {
            ttsEngine.speak(text)
        }
    }

    fun submitFlashcardReview(quality: ReviewQuality) {
        viewModelScope.launch {
            val currentState = _uiState.value
            val currentCard = currentState.cards.getOrNull(currentState.currentIndex)

            if (currentCard != null) {
                try {
                    // Get or create stats for this card
                    val existingStats = currentCard.stats ?: FlashcardStats(
                        questionId = currentCard.id,
                        version = currentCard.version,
                        intervalDays = 1,
                        easeFactor = 2.5,
                        nextReviewAt = System.currentTimeMillis()
                    )

                    // Update stats based on review quality
                    val newStats = updateReview(existingStats, quality)

                    // Save spaced repetition state
                    statsRepository.upsertStats(newStats)

                    // Log review attempt (capped)
                    flashcardReviewDao.insert(
                        FlashcardReviewEntity(
                            questionId = currentCard.id,
                            version = currentCard.version,
                            quality = quality
                        )
                    )
                    flashcardReviewDao.pruneToLastN(currentCard.version, 200)

                    // Increment the persistent daily counter
                    userPreferencesRepository.incrementCardsReviewedToday()

                    // Move to next card
                    moveToNextCard()

                } catch (e: Exception) {
                    _uiState.update { it.copy(error = e.message) }
                }
            }
        }
    }

    private fun moveToNextCard() {
        _uiState.update { currentState ->
            val nextIndex = currentState.currentIndex + 1
            
            if (nextIndex >= currentState.cards.size) {
                // Reached end of cards
                currentState.copy(
                    currentIndex = currentState.cards.size - 1,
                    isFlipped = false,
                    showReviewButtons = false,
                    showTranslation = false
                )
            } else {
                currentState.copy(
                    currentIndex = nextIndex,
                    isFlipped = false,
                    showReviewButtons = false,
                    showTranslation = false
                )
            }
        }

        // Play sound for the new card
        val newCard = getCurrentCard()
        if (newCard != null) {
            playCardSound(newCard, isAnswer = false)
        }
    }

    fun previousCard() {
        _uiState.update { currentState ->
            val prevIndex = (currentState.currentIndex - 1).coerceAtLeast(0)
            currentState.copy(
                currentIndex = prevIndex,
                isFlipped = false,
                showReviewButtons = false,
                showTranslation = false
            )
        }

        // Play sound for the new card
        val newCard = getCurrentCard()
        if (newCard != null) {
            playCardSound(newCard, isAnswer = false)
        }
    }

    fun resetProgress() {
        _uiState.update {
            it.copy(
                currentIndex = 0,
                isFlipped = false,
                showReviewButtons = false
            )
        }
    }

    fun getCurrentCard(): Flashcard? {
        return _uiState.value.cards.getOrNull(_uiState.value.currentIndex)
    }

    fun isLastCard(): Boolean {
        val state = _uiState.value
        return state.currentIndex >= state.cards.size - 1
    }

    fun isFirstCard(): Boolean {
        return _uiState.value.currentIndex == 0
    }
}