package com.wesleyng.citizenapp.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.wesleyng.citizenapp.data.model.enums.CivicVersion
import com.wesleyng.citizenapp.data.model.enums.ColorScheme
import com.wesleyng.citizenapp.data.model.enums.PlaybackSpeed
import com.wesleyng.citizenapp.data.model.enums.Theme
import com.wesleyng.citizenapp.data.model.remote.StateInfo
import kotlinx.coroutines.launch
import com.wesleyng.citizenapp.R
import androidx.compose.ui.text.font.FontWeight


/**
 * Settings Screen - Demonstrates UserPreferences usage
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val preferences by viewModel.userPreferences.collectAsState()
    val stateInfo by viewModel.stateInfo.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Theme Section
            ThemeSection(
                currentTheme = preferences.theme,
                onThemeChange = {
                    viewModel.updateTheme(it)
                }
            )

            HorizontalDivider()

            // Color Scheme Section
            ColorSchemeSection(
                currentColorScheme = preferences.colorScheme,
                onColorSchemeChange = {
                    viewModel.updateColorScheme(it)
                }
            )

            HorizontalDivider()

            // Flashcard Audio Section
            FlashcardAudioSection(
                isMuted = preferences.flashcardAudioMuted,
                onMutedChange = { viewModel.updateFlashcardAudioMuted(it) }
            )

            HorizontalDivider()

            // Playback Speed Section
            PlaybackSpeedSection(
                currentSpeed = preferences.playbackSpeed,
                onSpeedChange = { viewModel.updatePlaybackSpeed(it) }
            )

            HorizontalDivider()

            // Version Section
            VersionSection(
                currentVersion = preferences.version,
                onVersionChange = {
                    viewModel.updateVersion(it)
                    // Show confirmation
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Test version updated to ${if (it == CivicVersion.VERSION_2008) "2008" else "2025"}",
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            )

            HorizontalDivider()

            // Zipcode Section
            ZipcodeSection(
                currentZipcode = preferences.zipcode,
                stateInfo = stateInfo,
                onZipcodeChange = {
                    viewModel.updateZipcode(it)
                    // Show confirmation
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = if (it.isEmpty()) "Zipcode cleared" else "Zipcode updated to $it",
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            )

            HorizontalDivider()

            // Reset Button
            OutlinedButton(
                onClick = {
                    viewModel.resetPreferences()
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Settings reset to defaults",
                            duration = SnackbarDuration.Short
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset to Defaults")
            }

            HorizontalDivider()

            // About Section
            AboutSection()
        }
    }
}

@Composable
private fun ThemeSection(
    currentTheme: Theme,
    onThemeChange: (Theme) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.theme),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.choose_your_preferred_app_theme),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Theme.entries.forEach { theme ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RadioButton(
                    selected = currentTheme == theme,
                    onClick = { onThemeChange(theme) }
                )
                Text(
                    text = when (theme) {
                        Theme.LIGHT -> stringResource(R.string.light)
                        Theme.DARK -> stringResource(R.string.dark)
                        Theme.SYSTEM -> "System Default"
                    },
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ColorSchemeSection(
    currentColorScheme: ColorScheme,
    onColorSchemeChange: (ColorScheme) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.color_scheme),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.select_your_preferred_color_scheme),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        ColorScheme.entries.forEach { scheme ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RadioButton(
                    selected = currentColorScheme == scheme,
                    onClick = { onColorSchemeChange(scheme) }
                )
                Column(modifier = Modifier.padding(start = 8.dp)) {
                    Text(
                        text = when (scheme) {
                            ColorScheme.BLUE -> stringResource(R.string.blue)
                            ColorScheme.PURPLE -> stringResource(R.string.purple)
                            ColorScheme.GREEN -> stringResource(R.string.green)
                            ColorScheme.DYNAMIC -> "Dynamic (Android 12+)"
                        },
                        fontWeight = if (currentColorScheme == scheme)
                            FontWeight.Bold
                        else
                            FontWeight.Normal
                    )
                    Text(
                        text = when (scheme) {
                            ColorScheme.BLUE -> stringResource(R.string.modern_blue_theme)
                            ColorScheme.PURPLE -> stringResource(R.string.classic_purple_theme)
                            ColorScheme.GREEN -> stringResource(R.string.nature_inspired_green_theme)
                            ColorScheme.DYNAMIC -> stringResource(R.string.match_your_wallpaper)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun VersionSection(
    currentVersion: CivicVersion,
    onVersionChange: (CivicVersion) -> Unit
) {
    var selectedVersion by remember(currentVersion) { mutableStateOf(currentVersion) }
    val hasChanges = selectedVersion != currentVersion

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.test_version),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.select_which_citizenship_test_version_to_study),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (hasChanges)
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CivicVersion.entries.forEach { version ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RadioButton(
                            selected = selectedVersion == version,
                            onClick = { selectedVersion = version }
                        )
                        Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                            Text(
                                text = when (version) {
                                    CivicVersion.VERSION_2008 -> stringResource(R.string.version_2008)
                                    CivicVersion.VERSION_2025 -> stringResource(R.string.version_2025)
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selectedVersion == version)
                                    FontWeight.Bold
                                else
                                    FontWeight.Normal
                            )
                            Text(
                                text = when (version) {
                                    CivicVersion.VERSION_2008 -> stringResource(R.string.classic_test_format)
                                    CivicVersion.VERSION_2025 -> stringResource(R.string.updated_test_format_recommended)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (hasChanges) {
                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { selectedVersion = currentVersion },
                            modifier = Modifier.weight(1f)
                        ) {
                            stringResource(R.string.cancel)
                        }
                        Button(
                            onClick = { onVersionChange(selectedVersion) },
                            modifier = Modifier.weight(1f)
                        ) {
                            stringResource(R.string.apply)
                        }
                    }
                }
            }
        }

        if (hasChanges) {
            Text(
                text = stringResource(R.string.apply_will_reload_warning),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun ZipcodeSection(
    currentZipcode: String,
    stateInfo: StateInfo?,
    onZipcodeChange: (String) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var editedZipcode by remember(currentZipcode) { mutableStateOf(currentZipcode) }
    var isError by remember { mutableStateOf(false) }

    val hasChanges = editedZipcode != currentZipcode
    val isValidZipcode = editedZipcode.isEmpty() || (editedZipcode.length == 5 && editedZipcode.all { it.isDigit() })

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.zipcode),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.for_personalized_civics_information),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!isEditing) {
                OutlinedButton(
                    onClick = { isEditing = true }
                ) {
                    Text(stringResource(R.string.edit))
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isEditing)
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isEditing) {
                    OutlinedTextField(
                        value = editedZipcode,
                        onValueChange = { newValue ->
                            if (newValue.length <= 5 && newValue.all { it.isDigit() }) {
                                editedZipcode = newValue
                                isError = newValue.isNotEmpty() && newValue.length != 5
                            }
                        },
                        label = { Text(stringResource(R.string.zipcode)) },
                        placeholder = { Text("12345") },
                        isError = isError,
                        supportingText = {
                            when {
                                isError -> Text(stringResource(R.string.please_enter_valid_zipcode))
                                editedZipcode.isEmpty() -> Text(stringResource(R.string.leave_empty_if_you_dont_want_to_provide))
                                else -> Text(stringResource(R.string.zipcode_used_to_determine))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                editedZipcode = currentZipcode
                                isEditing = false
                                isError = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                        Button(
                            onClick = {
                                if (isValidZipcode) {
                                    onZipcodeChange(editedZipcode)
                                    isEditing = false
                                    isError = false
                                }
                            },
                            enabled = isValidZipcode && hasChanges,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.apply))
                        }
                    }
                } else {
                    // Display mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.current_zipcode),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (currentZipcode.isEmpty()) stringResource(R.string.not_set) else currentZipcode,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (currentZipcode.isEmpty())
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                else
                                    MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (currentZipcode.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.this_zipcode_is_used_to_determine_your_state_s_senators_governor_and_representative),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (stateInfo != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.state_information),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                StateInfoRow(stringResource(R.string.state), stateInfo.name)
                                StateInfoRow(stringResource(R.string.capital), stateInfo.capital)
                                StateInfoRow(stringResource(R.string.governor), stateInfo.governor)
                                if (stateInfo.senators.isNotEmpty()) {
                                    Text(
                                        text = stringResource(R.string.senators),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    stateInfo.senators.forEach { senator ->
                                        Text(
                                            text = "• $senator",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(start = 8.dp)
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
private fun AboutSection() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.about_this_app),
            style = MaterialTheme.typography.titleMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.disclaimer),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = stringResource(R.string.this_is_not_an_official_government_app),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Text(
            text = stringResource(R.string.app_version),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FlashcardAudioSection(
    isMuted: Boolean,
    onMutedChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.flashcard_audio),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.flashcard_audio_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = stringResource(R.string.mute_audio))
            Switch(
                checked = isMuted,
                onCheckedChange = onMutedChange
            )
        }
    }
}

@Composable
private fun PlaybackSpeedSection(
    currentSpeed: PlaybackSpeed,
    onSpeedChange: (PlaybackSpeed) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.playback_speed),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.playback_speed_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        PlaybackSpeed.entries.forEach { speed ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RadioButton(
                    selected = currentSpeed == speed,
                    onClick = { onSpeedChange(speed) }
                )
                Text(
                    text = when (speed) {
                        PlaybackSpeed.SLOW -> stringResource(R.string.playback_speed_slow)
                        PlaybackSpeed.NORMAL -> stringResource(R.string.playback_speed_normal)
                        PlaybackSpeed.FAST -> stringResource(R.string.playback_speed_fast)
                    },
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun StateInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
