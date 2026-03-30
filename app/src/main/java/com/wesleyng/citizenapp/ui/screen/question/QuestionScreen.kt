package com.wesleyng.citizenapp.ui.screen.question

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.wesleyng.citizenapp.R
import com.wesleyng.citizenapp.data.model.CitizenshipQuestion
import com.wesleyng.citizenapp.data.model.enums.LanguageCode


@Composable
fun QuestionScreen(
    viewModel: QuestionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Initialize lazily when screen is first composed
    LaunchedEffect(Unit) {
        viewModel.initialize()
    }

    when {
        uiState.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        uiState.error != null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = uiState.error ?: stringResource(R.string.unknown_error),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = { viewModel.loadQuestions() }) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
        }
        else -> {
            QuestionContent(
                questions = uiState.currentPageQuestions,
                selectedLanguage = uiState.selectedLanguage,
                availableCategories = uiState.availableCategories,
                selectedCategory = uiState.selectedCategory,
                bookmarkedQuestions = uiState.bookmarkedQuestions,
                isAutoPlaying = uiState.isAutoPlaying,
                showOnlyBookmarks = uiState.showOnlyBookmarks,
                currentPage = uiState.currentPage,
                totalPages = uiState.totalPages,
                onBookmarkClick = { questionId -> viewModel.toggleBookmark(questionId) },
                onPlayQuestionAudio = { questionId -> viewModel.speakQuestionById(questionId) },
                onPlayAnswerAudio = { questionId -> viewModel.speakAnswerById(questionId) },
                onCategoryClick = { category -> viewModel.filterByCategory(category) },
                onLanguageChange = { language -> viewModel.changeLanguage(language) },
                onPreviousPage = { viewModel.previousPage() },
                onNextPage = { viewModel.nextPage() },
                onToggleAutoPlay = { viewModel.toggleAutoPlay() },
                onToggleBookmarkFilter = { viewModel.toggleBookmarkFilter() }
            )
        }
    }
}

@Composable
fun QuestionContent(
    modifier: Modifier = Modifier,
    questions: List<CitizenshipQuestion> = emptyList(),
    selectedLanguage: LanguageCode = LanguageCode.EN,
    availableCategories: List<String> = emptyList(),
    selectedCategory: String = "All",
    bookmarkedQuestions: Set<Int> = emptySet(),
    isAutoPlaying: Boolean = false,
    showOnlyBookmarks: Boolean = false,
    currentPage: Int = 0,
    totalPages: Int = 0,
    onBookmarkClick: (Int) -> Unit = {},
    onPlayQuestionAudio: (Int) -> Unit = {},
    onPlayAnswerAudio: (Int) -> Unit = {},
    onCategoryClick: (String) -> Unit = {},
    onLanguageChange: (LanguageCode) -> Unit = {},
    onPreviousPage: () -> Unit = {},
    onNextPage: () -> Unit = {},
    onToggleAutoPlay: () -> Unit = {},
    onToggleBookmarkFilter: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Fixed top row: Only Auto-play toggle and Bookmark Filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = isAutoPlaying,
                onClick = onToggleAutoPlay,
                label = {
                    Text(
                        text = if (isAutoPlaying) stringResource(R.string.stop_auto_play)
                        else stringResource(R.string.start_auto_play)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (isAutoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            // Bookmark Filter
            FilterChip(
                selected = showOnlyBookmarks,
                onClick = onToggleBookmarkFilter,
                label = { Text(stringResource(R.string.bookmarks)) },
                leadingIcon = {
                    Icon(
                        imageVector = if (showOnlyBookmarks) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }

        // Lazy list of questions (scrollable together with category filters)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            // Category filter chips inside scrollable content (at top)
            if (availableCategories.isNotEmpty()) {
                item {
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(availableCategories.size) { index ->
                            val category = availableCategories[index]
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { onCategoryClick(category) },
                                label = { Text(category) },
                                leadingIcon = if (selectedCategory == category) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Category,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }

            // Page info
            item {
                Text(
                    text = stringResource(
                        R.string.page_x_of_y_showing_z,
                        currentPage + 1,
                        totalPages,
                        questions.size
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()
            }

            // Questions list
            itemsIndexed(questions) { index, question ->
                val questionNumber = (currentPage * 20) + index + 1
                QuestionCard(
                    question = question,
                    questionNumber = questionNumber,
                    selectedLanguage = selectedLanguage,
                    isBookmarked = bookmarkedQuestions.contains(question.id),
                    onBookmarkClick = { onBookmarkClick(question.id) },
                    onPlayQuestionAudio = { onPlayQuestionAudio(question.id) },
                    onPlayAnswerAudio = { onPlayAnswerAudio(question.id) },
                    onLanguageChange = onLanguageChange
                )
            }
        }

        HorizontalDivider()

        // Page Navigation Buttons at bottom (always visible)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onPreviousPage,
                modifier = Modifier.weight(1f),
                enabled = currentPage > 0
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.previous_page))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = onNextPage,
                modifier = Modifier.weight(1f),
                enabled = currentPage < totalPages - 1
            ) {
                Text(stringResource(R.string.next_page))
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun QuestionCard(
    question: CitizenshipQuestion?,
    questionNumber: Int,
    selectedLanguage: LanguageCode,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
    onPlayQuestionAudio: () -> Unit,
    onPlayAnswerAudio: () -> Unit,
    onLanguageChange: (LanguageCode) -> Unit
) {
    var showTranslations by remember { mutableStateOf(false) }

    // Memoize translation lookups (avoids scanning translations list repeatedly during recomposition)
    val translations = question?.translations.orEmpty()
    val englishTranslation = remember(question?.id, translations) {
        translations.firstOrNull { it.language == LanguageCode.EN } ?: translations.firstOrNull()
    }
    val selectedTranslation = remember(question?.id, selectedLanguage, translations) {
        translations.firstOrNull { it.language == selectedLanguage }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row with Question Number and Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.question_number, questionNumber),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBookmarkClick) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = stringResource(R.string.bookmarks),
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = { showTranslations = !showTranslations }) {
                        Icon(
                            imageVector = if (showTranslations) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = stringResource(R.string.toggle_translations),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider()

            // Question Section (always in English)
            QuestionSection(
                questionText = englishTranslation?.question ?: stringResource(R.string.no_question_available),
                onPlayAudio = onPlayQuestionAudio
            )

            // Answer Section (always in English)
            AnswerSection(
                answers = englishTranslation?.possibleAnswers ?: emptyList(),
                onPlayAudio = onPlayAnswerAudio
            )

            // Translation Section (shows at bottom when expanded)
            AnimatedVisibility(
                visible = showTranslations,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider()

                // Language Selection Chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        question?.translations?.forEach { translation ->
                            if (translation.language != LanguageCode.EN) {
                                FilterChip(
                                    selected = selectedLanguage == translation.language,
                                    onClick = { onLanguageChange(translation.language) },
                                    label = {
                                        Text(
                                            when (translation.language) {
                                                LanguageCode.VI -> stringResource(R.string.vietnamese)
                                                LanguageCode.ES -> "Spanish"
                                                else -> translation.language.name
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }


                    // Display selected translation at bottom
                    if (selectedTranslation != null && selectedLanguage != LanguageCode.EN) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.translation_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    text = selectedTranslation.question,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )

                                if (!selectedTranslation.possibleAnswers.isNullOrEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.answer_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    selectedTranslation.possibleAnswers.forEach { answer ->
                                        Text(
                                            text = "• $answer",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuestionSection(
    questionText: String,
    onPlayAudio: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.question),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            IconButton(
                onClick = onPlayAudio,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.play_question_audio),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Text(
            text = questionText,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun AnswerSection(
    answers: List<String>,
    onPlayAudio: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.answer),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )

            IconButton(
                onClick = onPlayAudio,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.play_answer_audio),
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }

        answers.forEach { answer ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "• $answer",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun QuestionScreenPreview() {
    MaterialTheme {
        QuestionContent()
    }
}
