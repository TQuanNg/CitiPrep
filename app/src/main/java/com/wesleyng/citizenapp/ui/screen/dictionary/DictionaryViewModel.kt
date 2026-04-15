package com.wesleyng.citizenapp.ui.screen.dictionary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wesleyng.citizenapp.data.model.QuestionVocab
import com.wesleyng.citizenapp.data.model.WritingVocab
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.FeatureType
import com.wesleyng.citizenapp.data.repository.BookmarkRepository
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import com.wesleyng.citizenapp.domain.repository.TextToSpeechEngine
import com.wesleyng.citizenapp.domain.usecase.dictionary.GetDictionaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VocabItem(
    val id: Int,
    val word: String,
    val translation: String,
    val category: String,
    val isBookmarked: Boolean = false,
    val vocabType: VocabType // Add type to distinguish between vocab types
)

data class DictionaryUiState(
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val isLoading: Boolean = true,
    val error: String? = null,
    val allWritingVocab: List<WritingVocab> = emptyList(),
    val allQuestionVocab: List<QuestionVocab> = emptyList(),
    val filteredVocab: List<VocabItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val bookmarkedIds: Map<VocabType, Set<Int>> = emptyMap(), // Separate bookmarks by type
    val vocabType: VocabType = VocabType.WRITING,
    val showBookmarkedOnly: Boolean = false // Add filter for bookmarked items
)

enum class VocabType {
    WRITING,
    QUESTION
}

@HiltViewModel
class DictionaryViewModel @Inject constructor(
    private val getDictionaryUseCase: GetDictionaryUseCase,
    private val bookmarkRepository: BookmarkRepository,
    private val ttsEngine: TextToSpeechEngine,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DictionaryUiState())
    val uiState: StateFlow<DictionaryUiState> = _uiState.asStateFlow()

    private var isInitialized = false

    init {
        viewModelScope.launch {
            userPreferencesRepository.userPreferences.collect { prefs ->
                ttsEngine.setSpeechRate(prefs.playbackSpeed.rate)
            }
        }
    }

    /**
     * Initialize vocabulary - call this from UI instead of init block
     */
    fun initialize() {
        if (!isInitialized) {
            isInitialized = true
            loadVocabulary()
        }
    }

    private fun loadVocabulary() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val data = getDictionaryUseCase()

                // Get categories from writing vocab
                val categories = listOf("All") + data.writingVocab
                    .map { it.category }
                    .distinct()
                    .sorted()

                _uiState.update {
                    it.copy(
                        allWritingVocab = data.writingVocab,
                        allQuestionVocab = data.questionVocab,
                        categories = categories,
                        isLoading = false,
                        filteredVocab = emptyList() // Show empty first, then populate
                    )
                }

                // Apply filters asynchronously (non-blocking)
                applyFilters()

                // Load bookmarks in background without blocking UI
                launch {
                    loadBookmarkStatus()
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to load vocabulary: ${e.message}"
                    )
                }
            }
        }
    }

    private suspend fun loadBookmarkStatus() {
        try {
            val state = _uiState.value

            // Batch query for writing vocab bookmarks
            val writingIds = state.allWritingVocab.map { it.id }
            val writingBookmarkedIds = if (writingIds.isNotEmpty()) {
                bookmarkRepository.getBookmarkedIds(writingIds, CivicVersion.VERSION_2025)
            } else {
                emptyList()
            }

            // Batch query for question vocab bookmarks (with offset)
            val questionIds = state.allQuestionVocab.map { it.id + 10000 }
            val questionBookmarkedIdsWithOffset = if (questionIds.isNotEmpty()) {
                bookmarkRepository.getBookmarkedIds(questionIds, CivicVersion.VERSION_2025)
            } else {
                emptyList()
            }

            // Remove offset to get original IDs
            val questionBookmarkedIds = questionBookmarkedIdsWithOffset.map { it - 10000 }

            _uiState.update {
                it.copy(
                    bookmarkedIds = mapOf(
                        VocabType.WRITING to writingBookmarkedIds.toSet(),
                        VocabType.QUESTION to questionBookmarkedIds.toSet()
                    )
                )
            }

            // Refresh the filtered list with bookmark status
            applyFilters()
        } catch (_: Exception) {
            // Silently fail for bookmark loading
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        applyFilters()
    }

    fun switchVocabType(type: VocabType) {
        _uiState.update { it.copy(vocabType = type) }
        applyFilters()
    }

    fun toggleBookmarkFilter() {
        _uiState.update { it.copy(showBookmarkedOnly = !it.showBookmarkedOnly) }
        applyFilters()
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun applyFilters() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val state = _uiState.value
            val query = state.searchQuery.lowercase()

            val filtered = when (state.vocabType) {
                VocabType.WRITING -> {
                    val bookmarkedIds = state.bookmarkedIds[VocabType.WRITING] ?: emptySet()
                    state.allWritingVocab
                        .asSequence() // Use sequence for better performance
                        .filter { vocab ->
                            (state.selectedCategory == "All" || vocab.category == state.selectedCategory) &&
                            (query.isEmpty() ||
                             vocab.word.lowercase().contains(query) ||
                             vocab.translation.lowercase().contains(query)) &&
                            (!state.showBookmarkedOnly || bookmarkedIds.contains(vocab.id))
                        }
                        .map { vocab ->
                            VocabItem(
                                id = vocab.id,
                                word = vocab.word,
                                translation = vocab.translation,
                                category = vocab.category,
                                isBookmarked = bookmarkedIds.contains(vocab.id),
                                vocabType = VocabType.WRITING
                            )
                        }
                        .toList()
                }
                VocabType.QUESTION -> {
                    val bookmarkedIds = state.bookmarkedIds[VocabType.QUESTION] ?: emptySet()
                    state.allQuestionVocab
                        .asSequence() // Use sequence for better performance
                        .filter { vocab ->
                            (query.isEmpty() ||
                            vocab.en.lowercase().contains(query) ||
                            vocab.vi.lowercase().contains(query) ||
                            vocab.category.lowercase().contains(query)) &&
                            (!state.showBookmarkedOnly || bookmarkedIds.contains(vocab.id))
                        }
                        .map { vocab ->
                            VocabItem(
                                id = vocab.id,
                                word = vocab.en,
                                translation = vocab.vi,
                                category = vocab.category,
                                isBookmarked = bookmarkedIds.contains(vocab.id),
                                vocabType = VocabType.QUESTION
                            )
                        }
                        .toList()
                }
            }

            _uiState.update { it.copy(filteredVocab = filtered) }
        }
    }

    fun toggleBookmark(vocabId: Int) {
        viewModelScope.launch {
            val currentVocabType = _uiState.value.vocabType
            val bookmarkedIds = _uiState.value.bookmarkedIds[currentVocabType] ?: emptySet()

            // Use offset for question vocab to avoid ID collision with writing vocab
            val uniqueId = if (currentVocabType == VocabType.QUESTION) {
                vocabId + 10000
            } else {
                vocabId
            }

            // Optimistic UI update - update UI first for instant feedback
            val isCurrentlyBookmarked = bookmarkedIds.contains(vocabId)
            val updatedBookmarks = if (isCurrentlyBookmarked) {
                bookmarkedIds - vocabId
            } else {
                bookmarkedIds + vocabId
            }

            _uiState.update {
                it.copy(
                    bookmarkedIds = it.bookmarkedIds + (currentVocabType to updatedBookmarks)
                )
            }
            applyFilters()

            // Then update the database
            try {
                if (isCurrentlyBookmarked) {
                    bookmarkRepository.removeBookmark(
                        uniqueId,
                        CivicVersion.VERSION_2025,
                        FeatureType.VOCABULARY
                    )
                } else {
                    bookmarkRepository.addBookmark(
                        uniqueId,
                        CivicVersion.VERSION_2025,
                        FeatureType.VOCABULARY
                    )
                }
            } catch (e: Exception) {
                // If database update fails, revert the UI change
                _uiState.update {
                    it.copy(
                        bookmarkedIds = it.bookmarkedIds + (currentVocabType to bookmarkedIds),
                        error = "Failed to update bookmark: ${e.message}"
                    )
                }
                applyFilters()
            }
        }
    }

    fun speakWord(word: String) {
        ttsEngine.speak(word)
    }

    fun stopSpeaking() {
        ttsEngine.stop()
    }

    override fun onCleared() {
        super.onCleared()
        ttsEngine.release()
    }
}