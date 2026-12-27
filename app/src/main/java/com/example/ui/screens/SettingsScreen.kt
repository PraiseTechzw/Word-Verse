package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.BuildConfig
import com.example.R
import com.example.data.ExtraSettingsState
import com.example.data.PlayerInventoryState
import com.example.data.PlayerProfileState
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutFromGoogle
import com.example.games.AppIconOption
import com.example.games.AppThemeOption
import com.example.games.CosmeticsCatalog
import com.example.games.Difficulty
import com.example.games.GameCatalog
import com.example.games.GamificationCatalog
import com.example.games.TileSkinOption
import com.example.ui.components.DeveloperContactCard
import com.example.ui.components.FairPlayInfoDialog
import com.example.ui.components.FeedbackDialog
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.RateAppDialog
import com.example.ui.components.TermsAndLicensesDialog
import com.example.ui.components.UpdatesHubDialog
import com.example.ui.theme.*
import com.example.util.AppUpdateHelper
import com.example.util.ReminderScheduler
import com.example.util.SoundFeedback
import com.example.util.UpdateChannel
import com.example.util.UpdateCheckResult
import kotlinx.coroutines.launch

@Composable
fun SettingsScreenDialog(
    player: PlayerProfileState,
    extraSettings: ExtraSettingsState,
    inventory: PlayerInventoryState = PlayerInventoryState(),
    updateState: UpdateCheckResult = UpdateCheckResult.Idle,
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
    onToggleConfirmExit: (Boolean) -> Unit = {},
    onToggleAutoUpdates: (Boolean) -> Unit = {},
    onSelectUpdateChannel: (UpdateChannel) -> Unit = {},
    onSaveUpdateRepoSlug: (String) -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    onSubmitRating: (Int) -> Unit = {},
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectTheme: (AppThemeOption) -> Unit = {},
    onSelectTileSkin: (TileSkinOption) -> Unit = {},
    onSelectAppIcon: (AppIconOption) -> Unit = {},
    onOpenCoinShop: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    onExportProgress: suspend () -> String = { "" },
    onResetAllProgress: () -> Unit = {},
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
    var showResetConfirm by remember { mutableStateOf(false) }
    var resetAckText by remember { mutableStateOf("") }
    var showUpdatesHub by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var feedbackStars by remember { mutableIntStateOf(if (extraSettings.userRatingStars > 0) extraSettings.userRatingStars else 5) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showFairPlayDialog by remember { mutableStateOf(false) }
    var signingIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val activeTheme = LocalAppTheme.current
    val themePrimary = MaterialTheme.colorScheme.primary
    val cardBorder = if (player.darkMode) {
        if (activeTheme.id == "classic") GoldTrim.copy(alpha = 0.35f) else themePrimary.copy(alpha = 0.4f)
    } else {
        if (activeTheme.id == "classic") GoldTrim else themePrimary.copy(alpha = 0.32f)
    }
    val cardBorderSoft = if (player.darkMode) MaterialTheme.colorScheme.outlineVariant else {
        if (activeTheme.id == "classic") GoldTrimSoft else themePrimary.copy(alpha = 0.2f)
    }
    val hasUpdate = updateState is UpdateCheckResult.UpdateAvailable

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
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, cardBorderSoft),
                            shadowElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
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
                            text = "Personalize, update & stay safe",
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
                        SettingsCard(border = cardBorder) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val equippedAvatar = remember(extraSettings.activeAvatarId) {
                                    CosmeticsCatalog.avatarById(extraSettings.activeAvatarId)
                                }
                                val avatarPreview = if (LocalInspectionMode.current && equippedAvatar.drawableRes != null) {
                                    painterResource(equippedAvatar.drawableRes)
                                } else null
                                Surface(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            onDismiss()
                                            onOpenCoinShop()
                                        }
                                        .testTag("settings_avatar_button"),
                                    shape = CircleShape,
                                    color = themePrimary.copy(alpha = 0.14f),
                                    border = BorderStroke(2.2.dp, equippedAvatar.ringColor)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(equippedAvatar.bgStart, equippedAvatar.bgEnd)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (equippedAvatar.drawableRes != null) {
                                            AsyncImage(
                                                model = equippedAvatar.drawableRes,
                                                contentDescription = "Player avatar: ${equippedAvatar.name}",
                                                placeholder = avatarPreview,
                                                error = avatarPreview,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Text(
                                                text = player.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "W",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                        }
                                    }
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
                                IconButton(
                                    onClick = {
                                        nameDraft = player.displayName
                                        showEditName = true
                                    },
                                    modifier = Modifier.testTag("settings_edit_name_button")
                                ) {
                                    Surface(
                                        modifier = Modifier.size(38.dp),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Edit display name",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            authError?.let {
                                Text(text = it, style = MaterialTheme.typography.bodySmall, color = CoralError)
                            }

                            if (isSignedIn) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onSyncNow,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_sync_now_button")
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
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("settings_sign_out_button")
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
                                    colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_google_sign_in_button")
                                ) {
                                    if (signingIn) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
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

                    // 2. Appearance — Mode, Color Themes, Tile Skins & Home Screen App Icons
                    item {
                        SettingsSectionHeader(title = "APPEARANCE & COSMETICS")
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsCard(border = cardBorder) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ThemePreviewOption(
                                    label = "Light Mode",
                                    subtitle = activeTheme.name,
                                    icon = Icons.Rounded.LightMode,
                                    selected = !player.darkMode,
                                    isDarkPreview = false,
                                    previewBg = activeTheme.backgroundLight,
                                    previewCard = activeTheme.surfaceLight,
                                    previewAccent = activeTheme.primaryLight,
                                    onClick = { onToggleDarkMode(false) },
                                    modifier = Modifier.weight(1f).testTag("theme_light_option")
                                )
                                ThemePreviewOption(
                                    label = "Dark Mode",
                                    subtitle = activeTheme.name,
                                    icon = Icons.Rounded.DarkMode,
                                    selected = player.darkMode,
                                    isDarkPreview = true,
                                    previewBg = activeTheme.backgroundDark,
                                    previewCard = activeTheme.surfaceDark,
                                    previewAccent = activeTheme.primaryDarkMode,
                                    onClick = { onToggleDarkMode(true) },
                                    modifier = Modifier.weight(1f).testTag("theme_dark_option")
                                )
                            }

                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))

                            // Color Themes Picker (all 5 themes; unlocked = 1-tap apply, locked = open Shop)
                            SettingsCosmeticHeaderRow(
                                title = "Color Themes",
                                countLabel = "${extraSettings.unlockedThemes.size}/${CosmeticsCatalog.themes.size} owned",
                                onOpenShop = {
                                    onDismiss()
                                    onOpenCoinShop()
                                }
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                items(CosmeticsCatalog.themes, key = { it.id }) { theme ->
                                    val owned = theme.id in extraSettings.unlockedThemes
                                    val active = theme.id == extraSettings.activeThemeId
                                    val previewBg = if (player.darkMode) theme.backgroundDark else theme.backgroundLight
                                    val previewAccent = if (player.darkMode) theme.primaryDarkMode else theme.primaryLight
                                    Surface(
                                        modifier = Modifier
                                            .width(120.dp)
                                            .heightIn(min = 96.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                if (owned) {
                                                    onSelectTheme(theme)
                                                } else {
                                                    onDismiss()
                                                    onOpenCoinShop()
                                                }
                                            }
                                            .testTag("settings_theme_${theme.id}"),
                                        shape = RoundedCornerShape(16.dp),
                                        color = previewBg,
                                        border = BorderStroke(
                                            width = if (active) 2.2.dp else 1.dp,
                                            color = if (active) previewAccent else cardBorderSoft
                                        ),
                                        shadowElevation = if (active) 3.dp else 0.dp
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    theme.swatchColors.take(3).forEach { swatch ->
                                                        Box(
                                                            modifier = Modifier
                                                                .size(13.dp)
                                                                .clip(CircleShape)
                                                                .background(swatch)
                                                        )
                                                    }
                                                }
                                                if (active) {
                                                    Icon(
                                                        Icons.Rounded.CheckCircle,
                                                        contentDescription = "Active theme",
                                                        tint = previewAccent,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                } else if (!owned) {
                                                    Icon(
                                                        Icons.Rounded.Lock,
                                                        contentDescription = "Locked theme",
                                                        tint = if (player.darkMode) Color(0xFFA7AEC4) else InkMuted,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = theme.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (player.darkMode) Color.White else InkOnLight,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = when {
                                                    active -> "ACTIVE"
                                                    owned -> "TAP TO APPLY"
                                                    else -> "${theme.costCoins}c • SHOP"
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = when {
                                                    active -> previewAccent
                                                    owned -> EmeraldTertiary
                                                    else -> MarigoldSecondary
                                                },
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))

                            // Tile Skins Picker
                            SettingsCosmeticHeaderRow(
                                title = "Letter Tile Skins",
                                countLabel = "${extraSettings.unlockedTileSkins.size}/${CosmeticsCatalog.tileSkins.size} owned",
                                onOpenShop = {
                                    onDismiss()
                                    onOpenCoinShop()
                                }
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                items(CosmeticsCatalog.tileSkins, key = { it.id }) { skin ->
                                    val owned = skin.id in extraSettings.unlockedTileSkins
                                    val active = skin.id == extraSettings.activeTileSkinId
                                    Surface(
                                        modifier = Modifier
                                            .width(104.dp)
                                            .heightIn(min = 96.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                if (owned) {
                                                    onSelectTileSkin(skin)
                                                } else {
                                                    onDismiss()
                                                    onOpenCoinShop()
                                                }
                                            }
                                            .testTag("settings_tile_skin_${skin.id}"),
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(
                                            width = if (active) 2.2.dp else 1.dp,
                                            color = if (active) themePrimary else cardBorderSoft
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(skin.lipTint)
                                                    .padding(bottom = 4.dp)
                                            ) {
                                                Surface(
                                                    modifier = Modifier.fillMaxSize(),
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = skin.faceTint,
                                                    border = BorderStroke(1.2.dp, skin.borderColor)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "W",
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 15.sp,
                                                            color = if (skin.darkFace) Color.White else InkOnLight
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = skin.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = when {
                                                    active -> "ACTIVE"
                                                    owned -> "EQUIP"
                                                    else -> "${skin.costCoins}c"
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = when {
                                                    active -> themePrimary
                                                    owned -> EmeraldTertiary
                                                    else -> MarigoldSecondary
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))

                            // Home Screen App Icons Picker (switches real Android launcher icon!)
                            SettingsCosmeticHeaderRow(
                                title = "Home Screen App Icon",
                                countLabel = "${extraSettings.unlockedAppIcons.size}/${CosmeticsCatalog.appIcons.size} owned",
                                onOpenShop = {
                                    onDismiss()
                                    onOpenCoinShop()
                                }
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                items(CosmeticsCatalog.appIcons, key = { it.id }) { iconOpt ->
                                    val owned = iconOpt.id in extraSettings.unlockedAppIcons
                                    val active = iconOpt.id == extraSettings.activeAppIconId
                                    val previewPainter = if (LocalInspectionMode.current) painterResource(iconOpt.drawableRes) else null
                                    Surface(
                                        modifier = Modifier
                                            .width(96.dp)
                                            .heightIn(min = 104.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                if (owned) {
                                                    onSelectAppIcon(iconOpt)
                                                } else {
                                                    onDismiss()
                                                    onOpenCoinShop()
                                                }
                                            }
                                            .testTag("settings_app_icon_${iconOpt.id}"),
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(
                                            width = if (active) 2.2.dp else 1.dp,
                                            color = if (active) iconOpt.frameColor else cardBorderSoft
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.TopEnd) {
                                                Surface(
                                                    modifier = Modifier.size(48.dp),
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = iconOpt.frameColor.copy(alpha = 0.16f),
                                                    border = BorderStroke(1.5.dp, iconOpt.frameColor)
                                                ) {
                                                    AsyncImage(
                                                        model = iconOpt.drawableRes,
                                                        contentDescription = "App icon: ${iconOpt.name}",
                                                        placeholder = previewPainter,
                                                        error = previewPainter,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                                if (active) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = themePrimary,
                                                        border = BorderStroke(1.5.dp, Color.White),
                                                        modifier = Modifier.size(18.dp).offset(x = 4.dp, y = (-4).dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.Check,
                                                            contentDescription = "Active icon",
                                                            tint = Color.White,
                                                            modifier = Modifier.padding(2.dp)
                                                        )
                                                    }
                                                } else if (!owned) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = Color.Black.copy(alpha = 0.65f),
                                                        modifier = Modifier.size(18.dp).offset(x = 4.dp, y = (-4).dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.Lock,
                                                            contentDescription = "Locked icon",
                                                            tint = Color.White,
                                                            modifier = Modifier.padding(3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = iconOpt.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = when {
                                                    active -> "ACTIVE"
                                                    owned -> "SET ICON"
                                                    else -> "${iconOpt.costCoins}c"
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = when {
                                                    active -> themePrimary
                                                    owned -> EmeraldTertiary
                                                    else -> MarigoldSecondary
                                                }
                                            )
                                        }
                                    }
                                }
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

                    // 3. Gameplay, Comfort & Anti-Cheat
                    item {
                        SettingsSectionHeader(title = "GAMEPLAY & FAIR PLAY")
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsCard(border = cardBorder) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SettingsIconBadge(Icons.Rounded.TrendingUp, themePrimary)
                                Column {
                                    Text("Adaptive Stage Progression", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Every game climbs automatically through 100 stages", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                com.example.games.StageTier.entries.forEach { tier ->
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        color = tier.container.copy(alpha = 0.72f),
                                        border = BorderStroke(1.dp, tier.accent.copy(alpha = 0.35f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 7.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = tier.label,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = tier.accent,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = tier.rangeLabel,
                                                fontSize = 8.sp,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                color = tier.accent.copy(alpha = 0.85f),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsToggleRow(
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                iconTint = EmeraldTertiary,
                                title = "Sound Effects",
                                subtitle = "Button chimes, match dings & victory tones",
                                checked = player.soundEnabled,
                                onCheckedChange = { enabled ->
                                    onToggleSound(enabled)
                                    if (enabled) SoundFeedback.correct(view)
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
                                subtitle = "Show smart hint button during puzzles",
                                checked = extraSettings.helpfulHintsEnabled,
                                onCheckedChange = onToggleHelpfulHints,
                                testTag = "settings_hints_switch"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsToggleRow(
                                icon = Icons.AutoMirrored.Rounded.ExitToApp,
                                iconTint = themePrimary,
                                title = "Confirm Before Exiting Game",
                                subtitle = "Ask before leaving an active stage",
                                checked = extraSettings.confirmExitGame,
                                onCheckedChange = onToggleConfirmExit,
                                testTag = "settings_confirm_exit_switch"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsNavRow(
                                icon = Icons.Rounded.Shield,
                                iconTint = AccentViolet,
                                title = "Fair Play & Anti-Cheat Shield",
                                subtitle = "Active • Keeps scores & daily rewards fair",
                                trailingBadge = "ON",
                                trailingBadgeColor = EmeraldTertiary,
                                onClick = { showFairPlayDialog = true },
                                testTag = "settings_fair_play_row"
                            )
                        }
                    }

                    // 4. Updates & What's New
                    item {
                        SettingsSectionHeader(title = "UPDATES & WHAT'S NEW")
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsCard(border = if (hasUpdate) themePrimary else cardBorder) {
                            SettingsNavRow(
                                icon = Icons.Rounded.SystemUpdate,
                                iconTint = if (hasUpdate) MarigoldSecondary else themePrimary,
                                title = if (hasUpdate) "Update Available!" else "Update Hub & Changelog",
                                subtitle = when (updateState) {
                                    is UpdateCheckResult.UpdateAvailable -> "Tap to review & download ${updateState.latestVersion}"
                                    is UpdateCheckResult.Checking -> "Checking ${extraSettings.updateChannel.label} channel..."
                                    else -> "${AppUpdateHelper.currentVersionLabel()} • ${extraSettings.updateChannel.label} channel"
                                },
                                trailingBadge = if (hasUpdate) "NEW" else if (extraSettings.autoCheckUpdates) "AUTO" else null,
                                trailingBadgeColor = if (hasUpdate) CoralError else EmeraldTertiary,
                                onClick = { showUpdatesHub = true },
                                testTag = "settings_updates_hub_row"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsToggleRow(
                                icon = Icons.Rounded.Autorenew,
                                iconTint = EmeraldTertiary,
                                title = "Automatic Update Checks",
                                subtitle = "Silently checks daily when online",
                                checked = extraSettings.autoCheckUpdates,
                                onCheckedChange = onToggleAutoUpdates,
                                testTag = "settings_auto_updates_switch"
                            )
                        }
                    }

                    // 5. Reminders, Shop & Data
                    item {
                        SettingsSectionHeader(title = "REMINDERS & DATA")
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsCard(border = cardBorder) {
                            SettingsToggleRow(
                                icon = Icons.Rounded.NotificationsActive,
                                iconTint = MarigoldBright,
                                title = "Daily Streak Reminders",
                                subtitle = "7:00 PM nudge to keep your ${player.streakDays}-day streak",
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
                            SettingsNavRow(
                                icon = Icons.Rounded.MarkEmailRead,
                                iconTint = if (ReminderScheduler.hasNotificationPermission(context)) EmeraldTertiary else AccentViolet,
                                title = "Test Streak Notification",
                                subtitle = if (ReminderScheduler.hasNotificationPermission(context)) "Notifications active • Tap to send a live test"
                                else "Grant permission to receive daily streak nudges",
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !ReminderScheduler.hasNotificationPermission(context)
                                    ) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        val sent = ReminderScheduler.sendTestNotification(context)
                                        Toast.makeText(
                                            context,
                                            if (sent) "Test notification sent!" else "Check notification settings in Android.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                testTag = "settings_test_notification_row"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsNavRow(
                                icon = Icons.Rounded.Storefront,
                                iconTint = MarigoldSecondary,
                                title = "Coin Shop & Boosters",
                                subtitle = "${player.coins}c • ${inventory.hintTokens} hints • ${inventory.timeBoosts} +20s • ${inventory.streakFreezes} freeze",
                                onClick = {
                                    onDismiss()
                                    onOpenCoinShop()
                                },
                                testTag = "settings_open_coin_shop_row"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsNavRow(
                                icon = Icons.Rounded.IosShare,
                                iconTint = themePrimary,
                                title = "Export Progress Summary",
                                subtitle = "Share or back up a text snapshot of your stats",
                                onClick = {
                                    scope.launch {
                                        val summary = onExportProgress()
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "My WordVerse Progress")
                                            putExtra(Intent.EXTRA_TEXT, summary)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Export Progress"))
                                    }
                                },
                                testTag = "settings_export_progress_row"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsNavRow(
                                icon = Icons.Rounded.DeleteSweep,
                                iconTint = CoralError,
                                title = "Clear Recent Game History",
                                subtitle = if (recentMatchCount > 0) "$recentMatchCount entries • keeps coins, stars & badges" else "No recent game history saved",
                                enabled = recentMatchCount > 0,
                                onClick = { showClearConfirm = true },
                                testTag = "settings_clear_history_row"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsNavRow(
                                icon = Icons.Rounded.RestartAlt,
                                iconTint = CoralError,
                                title = "Reset All Local Progress",
                                subtitle = "Fresh start: clears local stars, coins & stages",
                                onClick = {
                                    resetAckText = ""
                                    showResetConfirm = true
                                },
                                testTag = "settings_reset_all_row"
                            )
                        }
                    }

                    // 6. Community & Support
                    item {
                        SettingsSectionHeader(title = "COMMUNITY & SUPPORT")
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsCard(border = cardBorder) {
                            SettingsNavRow(
                                icon = Icons.Rounded.StarRate,
                                iconTint = MarigoldBright,
                                title = "Rate WordVerse",
                                subtitle = if (extraSettings.userRatingStars > 0) "You rated ${extraSettings.userRatingStars}/5 stars — thank you!" else "Enjoying the 90 games? Leave a rating",
                                onClick = { showRateDialog = true },
                                testTag = "settings_rate_app_row"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsNavRow(
                                icon = Icons.Rounded.Share,
                                iconTint = themePrimary,
                                title = "Share WordVerse with Friends",
                                subtitle = "Challenge friends to beat your ${player.totalPoints} pts!",
                                onClick = {
                                    val shareMsg = "I'm playing WordVerse (90 word games, 9,000 stages!) and I've scored ${player.totalPoints} pts at Level ${GamificationCatalog.levelForXp(player.xp)}. Can you beat my score? #WordVerse"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Try WordVerse!")
                                        putExtra(Intent.EXTRA_TEXT, shareMsg)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share WordVerse"))
                                },
                                testTag = "settings_share_app_row"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsNavRow(
                                icon = Icons.Rounded.Feedback,
                                iconTint = AccentViolet,
                                title = "Send Feedback / Report a Bug",
                                subtitle = "Ideas, word fixes & bug reports go straight to Praise",
                                onClick = {
                                    feedbackStars = if (extraSettings.userRatingStars > 0) extraSettings.userRatingStars else 5
                                    showFeedbackDialog = true
                                },
                                testTag = "settings_feedback_row"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsNavRow(
                                icon = Icons.Rounded.AutoAwesome,
                                iconTint = EmeraldTertiary,
                                title = "Replay Welcome Tour",
                                subtitle = "See quick highlights of games, chimes & themes",
                                onClick = {
                                    onDismiss()
                                    onReplayTour()
                                },
                                testTag = "settings_replay_tour_row"
                            )
                        }
                    }

                    // 7. Legal & About
                    item {
                        SettingsSectionHeader(title = "PRIVACY & ABOUT")
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsCard(border = cardBorderSoft) {
                            SettingsNavRow(
                                icon = Icons.Rounded.PrivacyTip,
                                iconTint = EmeraldTertiary,
                                title = "Privacy Policy",
                                subtitle = "Offline-first • Zero third-party ad tracking",
                                onClick = { showPrivacyDialog = true },
                                testTag = "settings_privacy_row"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            SettingsNavRow(
                                icon = Icons.Rounded.Gavel,
                                iconTint = themePrimary,
                                title = "Terms & Open Source Licenses",
                                subtitle = "Fair play rules & library credits",
                                onClick = { showTermsDialog = true },
                                testTag = "settings_terms_row"
                            )
                            HorizontalDivider(color = cardBorderSoft.copy(alpha = 0.6f))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val iconPreview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_wordverse_fg) else null
                                Surface(
                                    modifier = Modifier.size(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = themePrimary.copy(alpha = 0.12f),
                                    border = BorderStroke(1.2.dp, GoldTrim)
                                ) {
                                    val activeIcon = com.example.games.CosmeticsCatalog.appIconById(extraSettings.activeAppIconId)
                                    val activeIconPreview = if (LocalInspectionMode.current) painterResource(activeIcon.drawableRes) else null
                                    AsyncImage(
                                        model = activeIcon.drawableRes,
                                        contentDescription = "WordVerse icon: ${activeIcon.name}",
                                        placeholder = activeIconPreview,
                                        error = activeIconPreview,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column {
                                    Text("WordVerse", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        text = "Version ${BuildConfig.VERSION_NAME} • Build ${BuildConfig.VERSION_CODE}",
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
                        }
                    }

                    // 8. Developer Card (Praise Masunga • WhatsApp & Gmail)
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
            text = { Text("This removes your recent game log entries only. Your coins, stars, cleared stages, stickers, and achievements stay safe.") },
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

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset All Local Progress?", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("This resets your local points, coins, stars, cleared stages, stickers, and backpack to a fresh start. Type RESET below to confirm.")
                    OutlinedTextField(
                        value = resetAckText,
                        onValueChange = { resetAckText = it.uppercase().take(10) },
                        label = { Text("Type RESET") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("settings_reset_confirm_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllProgress()
                        showResetConfirm = false
                    },
                    enabled = resetAckText.trim() == "RESET",
                    colors = ButtonDefaults.buttonColors(containerColor = CoralError),
                    shape = RoundedCornerShape(50)
                ) { Text("Reset Everything") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showUpdatesHub) {
        UpdatesHubDialog(
            extraSettings = extraSettings,
            updateState = updateState,
            onToggleAutoCheck = onToggleAutoUpdates,
            onSelectChannel = onSelectUpdateChannel,
            onSaveRepoSlug = onSaveUpdateRepoSlug,
            onCheckNow = onCheckForUpdates,
            onDismiss = { showUpdatesHub = false }
        )
    }

    if (showRateDialog) {
        RateAppDialog(
            initialStars = extraSettings.userRatingStars,
            onSubmitRating = onSubmitRating,
            onOpenFeedback = { stars ->
                feedbackStars = stars
                showFeedbackDialog = true
            },
            onDismiss = { showRateDialog = false }
        )
    }

    if (showFeedbackDialog) {
        FeedbackDialog(
            playerName = player.displayName,
            gamesPlayed = player.gamesPlayed,
            initialStars = feedbackStars,
            onDismiss = { showFeedbackDialog = false }
        )
    }

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
    }

    if (showTermsDialog) {
        TermsAndLicensesDialog(onDismiss = { showTermsDialog = false })
    }

    if (showFairPlayDialog) {
        FairPlayInfoDialog(onDismiss = { showFairPlayDialog = false })
    }
}

@Composable
private fun SettingsCard(
    border: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, border),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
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
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    trailingBadge: String? = null,
    trailingBadgeColor: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
    onClick: () -> Unit,
    testTag: String? = null
) {
    val mod = Modifier
        .fillMaxWidth()
        .heightIn(min = 50.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(enabled = enabled) { onClick() }
        .padding(vertical = 4.dp)
        .let { if (testTag != null) it.testTag(testTag) else it }
    Row(
        modifier = mod,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon, if (enabled) iconTint else MaterialTheme.colorScheme.outline)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
        if (trailingBadge != null) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = trailingBadgeColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = trailingBadge,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = trailingBadgeColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        if (enabled) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsCosmeticHeaderRow(
    title: String,
    countLabel: String,
    onOpenShop: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(
            onClick = onOpenShop,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Icon(
                Icons.Rounded.Storefront,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Shop", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ThemePreviewOption(
    label: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    isDarkPreview: Boolean,
    previewBg: Color,
    previewCard: Color,
    previewAccent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccent = MaterialTheme.colorScheme.primary
    val borderColor by animateColorAsState(
        targetValue = if (selected) activeAccent else MaterialTheme.colorScheme.outlineVariant,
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
                Icon(imageVector = icon, contentDescription = null, tint = previewAccent, modifier = Modifier.size(18.dp))
                if (selected) {
                    Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = activeAccent, modifier = Modifier.size(18.dp))
                }
            }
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
                    Box(modifier = Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(50)).background(previewAccent.copy(alpha = 0.3f)))
                }
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDarkPreview) Color.White else InkOnLight
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isDarkPreview) Color(0xFFA7AEC4) else InkMuted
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
