package com.wesleyng.citizenapp.ui.screen.dictionary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.wesleyng.citizenapp.R

@Composable
fun DictionaryScreen(
    navController: NavController,
    viewModel: DictionaryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Initialize lazily when screen is first composed
    LaunchedEffect(Unit) {
        viewModel.initialize()
    }

    // Show error snackbar when error occurs
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(
                message = error,
                duration = SnackbarDuration.Short
            )
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        DictionaryContent(
            uiState = uiState,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onCategorySelected = viewModel::selectCategory,
            onVocabTypeChanged = viewModel::switchVocabType,
            onBookmarkToggle = viewModel::toggleBookmark,
            onSpeakWord = viewModel::speakWord,
            onBookmarkFilterToggle = viewModel::toggleBookmarkFilter,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryContent(
    uiState: DictionaryUiState,
    onSearchQueryChange: (String) -> Unit = {},
    onCategorySelected: (String) -> Unit = {},
    onVocabTypeChanged: (VocabType) -> Unit = {},
    onBookmarkToggle: (Int) -> Unit = {},
    onSpeakWord: (String) -> Unit = {},
    onBookmarkFilterToggle: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Loading State
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        // Error State
        else if (uiState.error != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        // Vocabulary List with collapsible header
        else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sticky collapsible header with search and filters
                stickyHeader {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Search Bar with Bookmark Filter
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = uiState.searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    modifier = Modifier.weight(1f),
                                    placeholder = { Text(stringResource(R.string.search_vocabulary)) },
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Search"
                                        )
                                    },
                                    shape = RoundedCornerShape(24.dp)
                                )

                                // Bookmark Filter Toggle Button
                                FilterChip(
                                    selected = uiState.showBookmarkedOnly,
                                    onClick = onBookmarkFilterToggle,
                                    label = {
                                        Icon(
                                            imageVector = Icons.Default.Bookmark,
                                            contentDescription = if (uiState.showBookmarkedOnly) "Show all" else "Show bookmarked only"
                                        )
                                    }
                                )
                            }

                            // Vocab Type Tabs
                            TabRow(selectedTabIndex = if (uiState.vocabType == VocabType.WRITING) 0 else 1) {
                                Tab(
                                    selected = uiState.vocabType == VocabType.WRITING,
                                    onClick = { onVocabTypeChanged(VocabType.WRITING) },
                                    text = { Text(stringResource(R.string.writing_vocab)) }
                            )
                            Tab(
                                selected = uiState.vocabType == VocabType.QUESTION,
                                onClick = { onVocabTypeChanged(VocabType.QUESTION) },
                                text = { Text(stringResource(R.string.question_vocab)) }
                                )
                            }

                            // Category Chips (only for Writing Vocab)
                            if (uiState.vocabType == VocabType.WRITING) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(uiState.categories) { category ->
                                        FilterChip(
                                            selected = uiState.selectedCategory == category,
                                            onClick = { onCategorySelected(category) },
                                            label = { Text(category) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Vocabulary Items
                items(uiState.filteredVocab) { vocab ->
                    VocabularyCard(
                        vocab = vocab,
                        onBookmarkToggle = { onBookmarkToggle(vocab.id) },
                        onSpeakWord = { onSpeakWord(vocab.word) }
                    )
                }

                // Empty State
                if (uiState.filteredVocab.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No vocabulary found",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VocabularyCard(
    vocab: VocabItem,
    onBookmarkToggle: () -> Unit = {},
    onSpeakWord: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Speak Button at the front
            IconButton(
                onClick = onSpeakWord,
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Speak word",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = vocab.word,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = vocab.translation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = vocab.category,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Bookmark Button
            IconButton(onClick = onBookmarkToggle) {
                Icon(
                    imageVector = if (vocab.isBookmarked)
                        Icons.Filled.Bookmark
                    else
                        Icons.Outlined.BookmarkBorder,
                    contentDescription = if (vocab.isBookmarked)
                        "Remove bookmark"
                    else
                        "Add bookmark",
                    tint = if (vocab.isBookmarked)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

