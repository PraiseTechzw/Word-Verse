package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ExtraSettingsState
import com.example.data.PlayerInventoryState
import com.example.data.PlayerProfileState
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutFromGoogle
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GamificationCatalog
import com.example.ui.components.DeveloperContactCard
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralError
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.CreamWarmPill
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldTrim
import com.example.ui.theme.GoldTrimSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkOnLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MarigoldBright
import com.example.ui.theme.MarigoldSecondary
import com.example.util.ReminderScheduler
import com.example.util.SoundFeedback

@Composable
fun SettingsScreenDialog(
    player: PlayerProfileState,
    extraSettings: ExtraSettingsState,
    inventory: PlayerInventoryState = PlayerInventoryState(),
    recentMatchCount: Int,
    isSignedIn: Boolean,
    userEmail: String?,
    onUpdateName: (String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleAnimations: (Boolean) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onToggleHelpfulHints: (Boolean) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onOpenCoinShop: () -> Unit = {},
    onSyncNow: () -> Unit,
    onClearMatchHistory: () -> Unit,
    onAuthChanged: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleReminders(true)
            ReminderScheduler.scheduleDaily(context)
            Toast.makeText(context, "Daily streak reminder scheduled for 7:00 PM!", Toast.LENGTH_SHORT).show()
        } else {
            onToggleReminders(false)
            ReminderScheduler.cancelDaily(context)
            Toast.makeText(context, "Notification permission denied — reminders stay off.", Toast.LENGTH_SHORT).show()
        }
    }

    var showEditName by remember { mutableStateOf(false) }
    var nameDraft by remember(player.displayName) { mutableStateOf(player.displayName) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var signingIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val cardBorder = if (player.darkMode) GoldTrim.copy(alpha = 0.35f) else GoldTrim
    val cardBorderSoft = if (player.darkMode) MaterialTheme.colorScheme.outlineVariant else GoldTrimSoft

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // Consistent Warm Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, cardBorderSoft),
                        shadowElevation = 2.dp
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Personalize your WordVerse arcade",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSignedIn) EmeraldTertiary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isSignedIn) EmeraldTertiary.copy(alpha = 0.5f) else cardBorderSoft
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = if (isSignedIn) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isSignedIn) "Synced" else "Guest",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSignedIn) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Account & Cloud Sync
                    item {
                        SettingsSectionHeader(title = "ACCOUNT & SYNC")
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, cardBorder),
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val owlPreview = if (LocalInspectionMode.current) painterResource(R.drawable.sticker_3d_owl) else null
                                    Surface(
                                        modifier = Modifier.size(54.dp),
                                        shape = CircleShape,
                                        color = CobaltPrimary.copy(alpha = 0.14f),
                                        border = BorderStroke(2.dp, GoldTrim)
                                    ) {
                                        AsyncImage(
                                            model = R.drawable.sticker_3d_owl,
                                            contentDescription = "Player avatar",
                                            placeholder = owlPreview,
                                            error = owlPreview,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = player.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isSignedIn) userEmail ?: "Signed in with Google" else "Playing offline as guest",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Level ${GamificationCatalog.levelForXp(player.xp)} • ${GamificationCatalog.rankTitleForLevel(GamificationCatalog.levelForXp(player.xp))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (player.darkMode) MarigoldBright else GoldDeep
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        IconButton(
                                            onClick = {
                                                nameDraft = player.displayName
                                                showEditName = true
                                            },
                                            modifier = Modifier.testTag("settings_edit_name_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Edit display name",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                authError?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CoralError
                                    )
                                }

                                if (isSignedIn) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = onSyncNow,
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("settings_sync_now_button")
                                        ) {
                                            Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Sync Now", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                signOutFromGoogle(credentialManager, scope) { onAuthChanged() }
                                            },
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.2.dp, CoralError.copy(alpha = 0.55f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("settings_sign_out_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Sign Out", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            signingIn = true
                                            authError = null
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = { signingIn = false; onAuthChanged() },
                                                onAuthError = { signingIn = false; authError = it },
                                                scope = scope,
                                                onAuthCancelled = { signingIn = false }
                                            )
                                        },
                                        enabled = !signingIn,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_google_sign_in_button")
                                    ) {
                                        if (signingIn) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                color = Color.White,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Surface(modifier = Modifier.size(22.dp), shape = CircleShape, color = Color.White) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        painter = painterResource(R.drawable.ic_google_g),
                                                        contentDescription = "Google logo",
                                                        tint = Color.Unspecified,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Sign in with Google to Sync", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Appearance Card (Theme Preview Picker + Animations)
                    item {
                        SettingsSectionHeader(title = "APPEARANCE")
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, cardBorder),
                            shadowElevation = 2.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ThemePreviewOption(
                                        label = "Warm Cream",
                                        subtitle = "Light",
                                        icon = Icons.Rounded.LightMode,
                                        selected = !player.darkMode,
                                        previewBg = CreamCanvas,
                                        previewCard = Color.White,
                                        previewAccent = CobaltPrimary,
                                        onClick = { onToggleDarkMode(false) },
                                        modifier = Modifier.weight(1f).testTag("theme_light_option")
                                    )
                                    ThemePreviewOption(
                                        label = "Midnight Ink",
                                        subtitle = "Dark",
                                        icon = Icons.Rounded.DarkMode,
                                        selected = player.darkMode,
                                        previewBg = DarkBackground,
                                        previewCard = DarkSurface,
                                        previewAccent = MarigoldBright,
                                        onClick = { onToggleDarkMode(true) },
                                        modifier = Modifier.weight(1f).testTag("theme_dark_option")
                                    )
                                }
                                HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                                SettingsToggleRow(
                                    icon = Icons.Rounded.AutoAwesome,
                                    iconTint = AccentViolet,
                                    title = "Celebration Animations",
                                    subtitle = "Confetti, shimmer sweeps & spring transitions",
                                    checked = extraSettings.animationsEnabled,
                                    onCheckedChange = onToggleAnimations,
                                    testTag = "settings_animations_switch"
                                )
                            }
                        }
                    }

                    // 3. Gameplay & Feedback Card
                    item {
                        SettingsSectionHeader(title = "GAMEPLAY & FEEDBACK")
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, cardBorder),
                            shadowElevation = 2.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SettingsIconBadge(Icons.Rounded.Tune, CobaltPrimary)
                                    Column {
                                        Text(
                                            text = "Default Difficulty",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Applies when launching new challenges",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Difficulty.entries.forEach { diff ->
                                        val selected = player.preferredDifficulty == diff
                                        val bg by animateColorAsState(
                                            targetValue = if (selected) CobaltPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                            label = "diffBg"
                                        )
                                        val fg by animateColorAsState(
                                            targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            label = "diffFg"
                                        )
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    onSelectDifficulty(diff)
                                                    SoundFeedback.tap(view)
                                                }
                                                .testTag("settings_diff_${diff.name.lowercase()}"),
                                            shape = RoundedCornerShape(14.dp),
                                            color = bg,
                                            border = BorderStroke(
                                                1.2.dp,
                                                if (selected) CobaltPrimary else cardBorderSoft
                                            )
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = diff.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = fg
                                                )
                                                Text(
                                                    text = "${diff.pointsMultiplier}× pts",
                                                    fontSize = 10.sp,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    color = fg.copy(alpha = 0.85f)
                                                )
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                                SettingsToggleRow(
                                    icon = Icons.Rounded.VolumeUp,
                                    iconTint = EmeraldTertiary,
                                    title = "Sound Effects",
                                    subtitle = "Button chimes, match dings & victory tones",
                                    checked = player.soundEnabled,
                                    onCheckedChange = { enabled ->
                                        onToggleSound(enabled)
                                        if (enabled) SoundFeedback.tap(view)
                                    },
                                    testTag = "settings_sound_switch"
                                )
                                HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                                SettingsToggleRow(
                                    icon = Icons.Rounded.Vibration,
                                    iconTint = MarigoldSecondary,
                                    title = "Haptic Feedback",
                                    subtitle = "Crisp tactile vibrations on taps & wins",
                                    checked = extraSettings.hapticsEnabled,
                                    onCheckedChange = { enabled ->
                                        onToggleHaptics(enabled)
                                        if (enabled) SoundFeedback.tap(view)
                                    },
                                    testTag = "settings_haptics_switch"
                                )
                                HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                                SettingsToggleRow(
                                    icon = Icons.Rounded.Lightbulb,
                                    iconTint = AccentCyan,
                                    title = "Helpful Hints",
                                    subtitle = "Show subtle clues after tricky mistakes",
                                    checked = extraSettings.helpfulHintsEnabled,
                                    onCheckedChange = onToggleHelpfulHints,
                                    testTag = "settings_hints_switch"
                                )
                            }
                        }
                    }

                    // 4. Reminders & Data Card
                    item {
                        SettingsSectionHeader(title = "REMINDERS & DATA")
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, cardBorder),
                            shadowElevation = 2.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SettingsToggleRow(
                                    icon = Icons.Rounded.NotificationsActive,
                                    iconTint = MarigoldBright,
                                    title = "Daily Streak Reminders",
                                    subtitle = "Schedules a 7:00 PM nudge to keep your ${player.streakDays}-day streak",
                                    checked = extraSettings.dailyRemindersEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                !ReminderScheduler.hasNotificationPermission(context)
                                            ) {
                                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                onToggleReminders(true)
                                                ReminderScheduler.scheduleDaily(context)
                                                Toast.makeText(context, "Daily streak reminder scheduled for 7:00 PM!", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            onToggleReminders(false)
                                            ReminderScheduler.cancelDaily(context)
                                            Toast.makeText(context, "Daily streak reminders turned off.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    testTag = "settings_reminders_switch"
                                )
                                HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            onDismiss()
                                            onOpenCoinShop()
                                        }
                                        .padding(vertical = 6.dp)
                                        .testTag("settings_open_coin_shop_row"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SettingsIconBadge(Icons.Rounded.Storefront, MarigoldSecondary)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Coin Shop & Boosters",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${player.coins} coins • ${inventory.hintTokens} hints • ${inventory.timeBoosts} +20s • ${inventory.streakFreezes} freeze",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Open Coin Shop",
                                        tint = CobaltPrimary
                                    )
                                }
                                HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = recentMatchCount > 0) { showClearConfirm = true }
                                        .padding(vertical = 6.dp)
                                        .testTag("settings_clear_history_row"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SettingsIconBadge(Icons.Rounded.DeleteSweep, CoralError)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Clear Recent Game History",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (recentMatchCount > 0) MaterialTheme.colorScheme.onSurface
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (recentMatchCount > 0) "$recentMatchCount saved entries • keeps coins, stars & badges"
                                            else "No recent game history saved",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (recentMatchCount > 0) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. About WordVerse Card
                    item {
                        SettingsSectionHeader(title = "ABOUT")
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, cardBorderSoft),
                            shadowElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val iconPreview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_wordverse_fg) else null
                                    Surface(
                                        modifier = Modifier.size(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        color = CobaltPrimary.copy(alpha = 0.12f),
                                        border = BorderStroke(1.2.dp, GoldTrim)
                                    ) {
                                        AsyncImage(
                                            model = R.drawable.ic_wordverse_fg,
                                            contentDescription = "WordVerse icon",
                                            placeholder = iconPreview,
                                            error = iconPreview,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "WordVerse",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = "Version 1.0 • Build 1",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AboutStatPill("90 Games", Modifier.weight(1f))
                                    AboutStatPill("${GameCatalog.TOTAL_STAGES} Stages", Modifier.weight(1f))
                                    AboutStatPill("${GameCatalog.badges.size} Badges", Modifier.weight(1f))
                                }
                                Text(
                                    text = "Designed for offline-first play with instant local saves and optional Google cloud leaderboard sync.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 6. Developer Card (Praise Masunga • WhatsApp & Gmail)
                    item {
                        SettingsSectionHeader(title = "DEVELOPER")
                        Spacer(modifier = Modifier.height(8.dp))
                        DeveloperContactCard(borderColor = cardBorder)
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }

    if (showEditName) {
        AlertDialog(
            onDismissRequest = { showEditName = false },
            title = { Text("Edit Display Name", fontWeight = FontWeight.ExtraBold) },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it.take(40) },
                    label = { Text("Player name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("settings_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameDraft.isNotBlank()) onUpdateName(nameDraft.trim())
                        showEditName = false
                    },
                    shape = RoundedCornerShape(50)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) { Text("Cancel") }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear Match History?", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text("This removes your recent game log entries only. Your coins, stars, cleared stages, stickers, and achievements will stay completely safe.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearMatchHistory()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralError),
                    shape = RoundedCornerShape(50)
                ) { Text("Clear History") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
fun SettingsIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SettingsToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon, iconTint)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CobaltPrimary
            )
        )
    }
}

@Composable
private fun ThemePreviewOption(
    label: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    previewBg: Color,
    previewCard: Color,
    previewAccent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) CobaltPrimary else MaterialTheme.colorScheme.outlineVariant,
        label = "themeBorder"
    )
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = previewBg,
        border = BorderStroke(if (selected) 2.2.dp else 1.dp, borderColor),
        shadowElevation = if (selected) 4.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = previewAccent,
                    modifier = Modifier.size(18.dp)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        tint = CobaltPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            // Mini UI preview swatch
            Surface(
                modifier = Modifier.fillMaxWidth().height(26.dp),
                shape = RoundedCornerShape(8.dp),
                color = previewCard,
                border = BorderStroke(0.8.dp, previewAccent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(previewAccent))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(previewAccent.copy(alpha = 0.3f))
                    )
                }
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (previewBg == DarkBackground) Color.White else InkOnLight
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (previewBg == DarkBackground) Color(0xFFA7AEC4) else InkMuted
                )
            }
        }
    }
}

@Composable
private fun AboutStatPill(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
        ) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
