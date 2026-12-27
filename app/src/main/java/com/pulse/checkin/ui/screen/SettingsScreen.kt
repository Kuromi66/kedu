package com.pulse.checkin.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.pulse.checkin.BuildConfig
import com.pulse.checkin.domain.model.Habit
import com.pulse.checkin.domain.model.AppLanguage
import com.pulse.checkin.domain.model.ThemeMode
import com.pulse.checkin.ui.components.DestructiveConfirmDialog
import com.pulse.checkin.ui.components.GlassCard
import com.pulse.checkin.ui.components.HabitGlyph
import com.pulse.checkin.ui.components.PulseActionIcon
import com.pulse.checkin.ui.components.PulseIconKind
import com.pulse.checkin.ui.components.ScreenHeader
import com.pulse.checkin.ui.i18n.LocalPulseStrings
import com.pulse.checkin.ui.SyncUiState
import com.pulse.checkin.ui.util.toPulseColor
import com.pulse.checkin.ui.util.toUserMessage
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    appLanguage: AppLanguage,
    notificationsGranted: Boolean,
    archivedHabits: List<Habit>,
    syncState: SyncUiState,
    listState: LazyListState,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (email: String, password: String) -> Unit,
    onLogout: () -> Unit,
    onSyncNow: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAppLanguageChange: (AppLanguage) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onExportData: () -> Unit,
    onImportData: () -> Unit,
    onExportCsv: () -> Unit,
    onCheckUpdate: () -> Unit,
    onRestoreHabit: (String) -> Unit,
    onDeleteHabitPermanently: (String) -> Unit,
    onOpenSyncRecords: () -> Unit,
) {
    val strings = LocalPulseStrings.current
    val compactLayout = LocalConfiguration.current.screenWidthDp <= 360
    val horizontalPadding = if (compactLayout) 16.dp else 20.dp
    val contentSpacing = if (compactLayout) 12.dp else 16.dp
    var showArchived by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = strings.settingsTitle, compactLayout = compactLayout)
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = contentSpacing,
                bottom = if (compactLayout) 84.dp else 92.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(contentSpacing),
        ) {
            item {
                GlassCard {
                    AccountSection(
                        syncState = syncState,
                        onLogin = onLogin,
                        onRegister = onRegister,
                        onLogout = onLogout,
                        onSyncNow = onSyncNow,
                        compactLayout = compactLayout,
                    )
                }
            }
            item {
                GlassCard {
                    SettingsSectionHeader(
                        title = strings.appearance,
                        icon = PulseIconKind.Theme,
                        compactLayout = compactLayout,
                    )
                    Spacer(modifier = Modifier.height(if (compactLayout) 12.dp else 14.dp))
                    ThemeChoiceGroup(themeMode, onThemeModeChange, compactLayout)
                }
            }
            item {
                GlassCard {
                    SettingsSectionHeader(
                        title = strings.languageTitle,
                        icon = PulseIconKind.Language,
                        compactLayout = compactLayout,
                    )
                    Spacer(modifier = Modifier.height(if (compactLayout) 12.dp else 14.dp))
                    LanguageChoiceGroup(appLanguage, onAppLanguageChange, compactLayout)
                }
            }
            item {
                GlassCard {
                    SettingsSectionHeader(
                        title = strings.data,
                        icon = PulseIconKind.Data,
                        compactLayout = compactLayout,
                    )
                    Spacer(modifier = Modifier.height(if (compactLayout) 12.dp else 14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onExportData,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
                        ) {
                            SettingsButtonContent(strings.export, PulseIconKind.Upload, MaterialTheme.colorScheme.primary, compactLayout)
                        }
                        Button(
                            onClick = onImportData,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) {
                            SettingsButtonContent(strings.import, PulseIconKind.Download, MaterialTheme.colorScheme.onPrimary, compactLayout)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.importOverwriteHint,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onExportCsv,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
                    ) {
                        SettingsButtonContent(
                            text = strings.exportCsv,
                            icon = PulseIconKind.Records,
                            color = MaterialTheme.colorScheme.primary,
                            compactLayout = compactLayout,
                        )
                    }
                }
            }
            item {
                GlassCard {
                    SettingsSectionHeader(
                        title = strings.recordsAndNotifications,
                        icon = PulseIconKind.Records,
                        compactLayout = compactLayout,
                    )
                    Spacer(modifier = Modifier.height(if (compactLayout) 12.dp else 14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(if (compactLayout) 22.dp else 24.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    ) {
                        SettingsEntryRow(
                            title = strings.archivedHabits,
                            description = strings.archivedHabitsDesc,
                            icon = PulseIconKind.Collapse,
                            compactLayout = compactLayout,
                            onClick = { showArchived = true },
                        )
                        SettingsEntryDivider(compactLayout)
                        SettingsEntryRow(
                            title = strings.syncRecordsEntry,
                            description = strings.syncRecordsEntryDesc,
                            icon = PulseIconKind.Upload,
                            compactLayout = compactLayout,
                            onClick = onOpenSyncRecords,
                        )
                        SettingsEntryDivider(compactLayout)
                        SettingsEntryRow(
                            title = strings.notifications,
                            description = if (notificationsGranted) strings.enabled else strings.disabled,
                            icon = PulseIconKind.Bell,
                            compactLayout = compactLayout,
                            onClick = if (notificationsGranted) null else onRequestNotificationPermission,
                            trailing = {
                                if (notificationsGranted) {
                                    PulseActionIcon(
                                        kind = PulseIconKind.Check,
                                        color = MaterialTheme.colorScheme.primary,
                                        compactLayout = compactLayout,
                                        modifier = Modifier.size(if (compactLayout) 18.dp else 20.dp),
                                    )
                                } else {
                                    Text(
                                        text = strings.enableNotifications,
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            },
                        )
                    }
                }
            }
            item {
                GlassCard {
                    SettingsSectionHeader(
                        title = strings.about,
                        icon = PulseIconKind.Info,
                        compactLayout = compactLayout,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.aboutText,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.versionName(BuildConfig.VERSION_NAME),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onCheckUpdate,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
                    ) {
                        SettingsButtonContent(
                            text = strings.checkUpdate,
                            icon = PulseIconKind.Info,
                            color = MaterialTheme.colorScheme.primary,
                            compactLayout = compactLayout,
                        )
                    }
                }
            }
        }
    }

    if (showArchived) {
        ArchivedHabitsSheet(
            habits = archivedHabits,
            compactLayout = compactLayout,
            onDismiss = { showArchived = false },
            onRestore = onRestoreHabit,
            onDelete = onDeleteHabitPermanently,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArchivedHabitsSheet(
    habits: List<Habit>,
    compactLayout: Boolean,
    onDismiss: () -> Unit,
    onRestore: (String) -> Unit,
    onDelete: (String) -> Unit,
) {
    val strings = LocalPulseStrings.current
    var pendingDelete by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compactLayout) 16.dp else 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.archivedHabits,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            if (habits.isEmpty()) {
                GlassCard {
                    Text(strings.noArchivedHabits, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                habits.forEach { habit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(habit.colorArgb.toPulseColor().copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            HabitGlyph(
                                glyph = habit.glyph,
                                color = habit.colorArgb.toPulseColor(),
                                modifier = Modifier.size(20.dp),
                                compactLayout = true,
                                textStyle = MaterialTheme.typography.titleLarge,
                            )
                        }
                        Text(
                            text = habit.name,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { onRestore(habit.id) }) {
                            Text(
                                text = strings.restore,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        TextButton(onClick = { pendingDelete = habit.id }) {
                            Text(
                                text = strings.confirmDelete,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { id ->
        DestructiveConfirmDialog(
            message = strings.confirmDeleteHabitPermanent,
            confirmLabel = strings.confirmDelete,
            dismissLabel = strings.cancel,
            onConfirm = {
                onDelete(id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun AccountSection(
    syncState: SyncUiState,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (email: String, password: String) -> Unit,
    onLogout: () -> Unit,
    onSyncNow: () -> Unit,
    compactLayout: Boolean,
) {
    val strings = LocalPulseStrings.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var pendingLogout by remember { mutableStateOf(false) }
    val session = syncState.session

    SettingsSectionHeader(
        title = strings.accountSection,
        icon = PulseIconKind.Account,
        compactLayout = compactLayout,
    )
    Spacer(modifier = Modifier.height(if (compactLayout) 12.dp else 14.dp))

    if (session == null) {
        Text(
            text = strings.accountSyncDesc,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(strings.emailLabel) },
            singleLine = true,
            enabled = !syncState.isSyncing,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(strings.passwordLabel) },
            singleLine = true,
            enabled = !syncState.isSyncing,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { onRegister(email, password) },
                enabled = !syncState.isSyncing,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
            ) {
                if (syncState.isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    SettingsButtonContent(
                        text = strings.register,
                        icon = PulseIconKind.Add,
                        color = MaterialTheme.colorScheme.primary,
                        compactLayout = compactLayout,
                    )
                }
            }
            Button(
                onClick = { onLogin(email, password) },
                enabled = !syncState.isSyncing,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                if (syncState.isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    SettingsButtonContent(
                        text = strings.login,
                        icon = PulseIconKind.Check,
                        color = MaterialTheme.colorScheme.onPrimary,
                        compactLayout = compactLayout,
                    )
                }
            }
        }
        syncState.authError?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error.toUserMessage(strings),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    } else {
        Text(
            text = session.email,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onSyncNow,
                enabled = !syncState.isSyncing,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
            ) {
                SettingsButtonContent(
                    text = if (syncState.isSyncing) strings.syncing else strings.syncNow,
                    icon = PulseIconKind.Upload,
                    color = MaterialTheme.colorScheme.onPrimary,
                    compactLayout = compactLayout,
                )
            }
            OutlinedButton(
                onClick = { pendingLogout = true },
                enabled = !syncState.isSyncing,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
            ) {
                SettingsButtonContent(
                    text = strings.logout,
                    icon = PulseIconKind.Account,
                    color = MaterialTheme.colorScheme.primary,
                    compactLayout = compactLayout,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = syncState.lastSyncAtEpochMillis?.let { millis ->
                strings.lastSyncTime(formatSyncTime(millis))
            } ?: strings.lastSyncNever,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        syncState.syncError?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error.toUserMessage(strings),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }

    if (pendingLogout) {
        DestructiveConfirmDialog(
            message = strings.logoutConfirmText,
            confirmLabel = strings.logout,
            dismissLabel = strings.cancel,
            onConfirm = {
                pendingLogout = false
                onLogout()
            },
            onDismiss = { pendingLogout = false },
        )
    }
}

private fun formatSyncTime(epochMillis: Long): String {
    return DateTimeFormatter.ofPattern("MM-dd HH:mm", Locale.getDefault())
        .format(Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()))
}

@Composable
private fun SettingsEntryRow(
    title: String,
    description: String,
    icon: PulseIconKind,
    compactLayout: Boolean,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(
                horizontal = if (compactLayout) 14.dp else 16.dp,
                vertical = if (compactLayout) 12.dp else 14.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(if (compactLayout) 34.dp else 38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            PulseActionIcon(
                kind = icon,
                color = MaterialTheme.colorScheme.primary,
                compactLayout = compactLayout,
                modifier = Modifier.size(if (compactLayout) 18.dp else 20.dp),
            )
        }
        Spacer(modifier = Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.size(8.dp))
            trailing()
        } else {
            PulseActionIcon(
                kind = PulseIconKind.ArrowRight,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                compactLayout = compactLayout,
                modifier = Modifier.size(if (compactLayout) 18.dp else 20.dp),
            )
        }
    }
}

@Composable
private fun SettingsEntryDivider(compactLayout: Boolean) {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = if (compactLayout) 14.dp else 16.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
    )
}

@Composable
private fun SettingsSectionHeader(
    title: String,
    icon: PulseIconKind,
    compactLayout: Boolean,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(if (compactLayout) 34.dp else 38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                PulseActionIcon(
                    kind = icon,
                    color = MaterialTheme.colorScheme.primary,
                    compactLayout = compactLayout,
                    modifier = Modifier.size(if (compactLayout) 18.dp else 20.dp),
                )
            }
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
        trailing?.invoke()
    }
}

@Composable
private fun SettingsButtonContent(
    text: String,
    icon: PulseIconKind,
    color: Color,
    compactLayout: Boolean,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PulseActionIcon(
            kind = icon,
            color = color,
            compactLayout = compactLayout,
            modifier = Modifier.size(if (compactLayout) 18.dp else 20.dp),
        )
        Text(text = text, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ThemeChoiceGroup(
    selected: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    compactLayout: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (compactLayout) 22.dp else 24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
    ) {
        ThemeMode.values().forEachIndexed { index, mode ->
            ThemeChoiceItem(mode, selected == mode, compactLayout) { onThemeModeChange(mode) }
            if (index != ThemeMode.values().lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = if (compactLayout) 14.dp else 16.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                )
            }
        }
    }
}

@Composable
private fun ThemeChoiceItem(
    mode: ThemeMode,
    selected: Boolean,
    compactLayout: Boolean,
    onClick: () -> Unit,
) {
    val strings = LocalPulseStrings.current
    val title = when (mode) {
        ThemeMode.LIGHT -> strings.lightMode
        ThemeMode.SYSTEM -> strings.systemMode
        ThemeMode.DARK -> strings.darkMode
    }
    val icon = when (mode) {
        ThemeMode.LIGHT -> PulseIconKind.LightMode
        ThemeMode.SYSTEM -> PulseIconKind.SystemMode
        ThemeMode.DARK -> PulseIconKind.DarkMode
    }

    ChoiceRow(title, icon, selected, compactLayout, onClick)
}

@Composable
private fun LanguageChoiceGroup(
    selected: AppLanguage,
    onAppLanguageChange: (AppLanguage) -> Unit,
    compactLayout: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (compactLayout) 22.dp else 24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
    ) {
        AppLanguage.values().forEachIndexed { index, language ->
            LanguageChoiceItem(language, selected == language, compactLayout) { onAppLanguageChange(language) }
            if (index != AppLanguage.values().lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = if (compactLayout) 14.dp else 16.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                )
            }
        }
    }
}

@Composable
private fun LanguageChoiceItem(
    language: AppLanguage,
    selected: Boolean,
    compactLayout: Boolean,
    onClick: () -> Unit,
) {
    val strings = LocalPulseStrings.current
    val title = when (language) {
        AppLanguage.ZH -> strings.chinese
        AppLanguage.EN -> strings.english
    }

    ChoiceRow(title, PulseIconKind.Info, selected, compactLayout, onClick)
}

@Composable
private fun ChoiceRow(
    title: String,
    icon: PulseIconKind,
    selected: Boolean,
    compactLayout: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = if (compactLayout) 14.dp else 16.dp, vertical = if (compactLayout) 14.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(if (compactLayout) 34.dp else 38.dp)
                .clip(CircleShape)
                .background(
                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surface,
                ),
            contentAlignment = Alignment.Center,
        ) {
            PulseActionIcon(
                kind = icon,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                compactLayout = compactLayout,
                modifier = Modifier.size(if (compactLayout) 18.dp else 20.dp),
            )
        }
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
        Box(
            modifier = Modifier
                .size(if (compactLayout) 20.dp else 22.dp)
                .clip(CircleShape)
                .background(
                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.surface,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(if (selected) 10.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
                    ),
            )
        }
    }
}
