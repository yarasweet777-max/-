package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.ui.components.SoftPlannerCard
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalPlannerColors

@Composable
fun SettingsScreen(
    profile: UserProfile?,
    notificationsEnabled: Boolean,
    darkModeEnabled: Boolean,
    languageCode: String,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleLanguage: () -> Unit,
    onUpdateProfileInfo: (displayName: String, bio: String) -> Unit,
) {
    val colors = LocalPlannerColors.current
    val strings = LocalAppStrings.current

    val displayName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "يارا"
    val bio = profile?.bio?.takeIf { it.isNotBlank() } ?: strings.defaultBio

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onToggleNotifications(granted)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 128.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { showEditProfileDialog = true }
                    .testTag("settings_profile_header")
                    .padding(vertical = 6.dp),
            ) {
                UserAvatar(
                    photoUrl = null,
                    displayName = displayName,
                    size = 98.dp,
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = strings.editProfileTitle,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(26.dp))
        }

        item {
            SoftPlannerCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 1. الإشعارات
                    SettingsRow(
                        icon = Icons.Outlined.Notifications,
                        label = strings.notifications,
                        iconTint = colors.accent,
                        testTag = "settings_notifications_row",
                        onClick = {
                            if (!notificationsEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onToggleNotifications(!notificationsEnabled)
                            }
                        },
                        trailing = {
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onToggleNotifications(enable)
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                            )
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = colors.cardBorder.copy(alpha = 0.7f),
                    )

                    // 2. المظهر
                    SettingsRow(
                        icon = Icons.Outlined.DarkMode,
                        label = strings.appearance,
                        iconTint = colors.accent,
                        testTag = "settings_theme_row",
                        onClick = { onToggleDarkMode(!darkModeEnabled) },
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (darkModeEnabled) strings.darkModeLabel else strings.lightModeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.inkMuted,
                                    modifier = Modifier.padding(end = 8.dp),
                                )
                                Switch(
                                    checked = darkModeEnabled,
                                    onCheckedChange = onToggleDarkMode,
                                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                                )
                            }
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = colors.cardBorder.copy(alpha = 0.7f),
                    )

                    // 3. اللغة
                    SettingsRow(
                        icon = Icons.Outlined.Language,
                        label = strings.language,
                        iconTint = colors.accent,
                        testTag = "settings_language_row",
                        onClick = onToggleLanguage,
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.accentSoft,
                                ) {
                                    Text(
                                        text = if (languageCode == "ar") "العربية" else "English",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.inkSubtle,
                                )
                            }
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = colors.cardBorder.copy(alpha = 0.7f),
                    )

                    // 4. مساعدة ودعم
                    SettingsRow(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        label = strings.helpAndSupport,
                        iconTint = colors.accent,
                        testTag = "settings_help_row",
                        onClick = { showHelpDialog = true },
                        trailing = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.inkSubtle,
                            )
                        },
                    )
                }
            }
        }
    }

    if (showEditProfileDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        var bioInput by remember { mutableStateOf(bio) }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            containerColor = colors.card,
            title = { Text(strings.editProfileTitle, color = colors.inkPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(80) },
                        label = { Text(strings.displayNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input"),
                    )
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it.take(120) },
                        label = { Text(strings.bioLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_bio_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onUpdateProfileInfo(nameInput.trim(), bioInput.trim())
                            showEditProfileDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text(strings.cancel, color = colors.inkMuted)
                }
            },
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = colors.card,
            title = { Text(strings.helpTitle, color = colors.inkPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.helpBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkPrimary,
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.accentSoft,
                        border = BorderStroke(1.dp, colors.cardBorder),
                    ) {
                        Text(
                            text = strings.creditsLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.accent,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                ) {
                    Text(strings.close)
                }
            },
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    labelColor: Color = LocalPlannerColors.current.inkPrimary,
    testTag: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(23.dp),
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = labelColor,
            )
        }
        trailing()
    }
}
