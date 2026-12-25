package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.PlayerProfileState
import com.example.data.local.LocalMatchHistory
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutFromGoogle
import com.example.games.GameCatalog
import com.example.games.GamificationCatalog
import com.example.ui.components.XpLevelBar
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.AccentVioletContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MarigoldContainer
import com.example.ui.theme.MarigoldSecondary

@Composable
fun ProfileScreen(
    player: PlayerProfileState,
    recentMatches: List<LocalMatchHistory>,
    totalStagesCleared: Int,
    totalStarsEarned: Int,
    isSignedIn: Boolean,
    userEmail: String?,
    onUpdateName: (String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onOpenStickerAlbum: () -> Unit,
    onAuthChanged: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var editingName by remember { mutableStateOf(false) }
    var nameDraft by remember(player.displayName) { mutableStateOf(player.displayName) }
    var signingIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = player.displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "W",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (editingName) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = nameDraft,
                                onValueChange = { nameDraft = it.take(40) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = { onUpdateName(nameDraft); editingName = false }) {
                                Text("Save")
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(player.displayName, style = MaterialTheme.typography.headlineMedium)
                            IconButton(onClick = { editingName = true }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit display name", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Text(
                        text = if (isSignedIn) userEmail ?: "Signed in with Google" else "Offline Guest Mode",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    authError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    if (isSignedIn) {
                        OutlinedButton(
                            onClick = {
                                signOutFromGoogle(credentialManager, scope) { onAuthChanged() }
                            },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign Out")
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
                            modifier = Modifier.heightIn(min = 48.dp).testTag("profile_sign_in_button")
                        ) {
                            if (signingIn) CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            else Text("Sign in with Google to Sync")
                        }
                    }
                }
            }
        }

        // Stats Tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricBox("POINTS", "${player.totalPoints}", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    MetricBox("COINS", "${player.coins}", MarigoldContainer, MarigoldSecondary, Modifier.weight(1f))
                    MetricBox("WINS", "${player.wins}", EmeraldContainer, EmeraldTertiary, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricBox(
                        "STAGES",
                        "$totalStagesCleared/${GameCatalog.TOTAL_STAGES}",
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.onSurface,
                        Modifier.weight(1f)
                    )
                    MetricBox(
                        "STARS",
                        "$totalStarsEarned/${GameCatalog.MAX_TOTAL_STARS} ★",
                        MarigoldContainer,
                        MarigoldSecondary,
                        Modifier.weight(1f)
                    )
                }
                XpLevelBar(
                    xp = player.xp,
                    streakDays = player.streakDays,
                    onOpenStickers = onOpenStickerAlbum
                )
                FilledTonalButton(
                    onClick = onOpenStickerAlbum,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("profile_stickers_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = AccentVioletContainer,
                        contentColor = AccentViolet
                    )
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open 3D Sticker Album (${player.unlockedStickers.size}/${GamificationCatalog.stickers.size})")
                }
            }
        }

        // Settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Dark Theme", style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(checked = player.darkMode, onCheckedChange = onToggleDarkMode)
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Sound Effects", style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(checked = player.soundEnabled, onCheckedChange = onToggleSound)
                    }
                }
            }
        }

        // Badges
        item {
            Text("Achievements (${player.unlockedBadges.size}/${GameCatalog.badges.size})", style = MaterialTheme.typography.titleLarge)
        }
        items(GameCatalog.badges.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { badge ->
                    val unlocked = badge.id in player.unlockedBadges
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) badge.color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.outlineVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    badge.icon,
                                    contentDescription = null,
                                    tint = if (unlocked) badge.color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(badge.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(badge.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }

        // Recent Matches
        if (recentMatches.isNotEmpty()) {
            item {
                Text("Recent Games", style = MaterialTheme.typography.titleLarge)
            }
            items(recentMatches.take(8), key = { it.id }) { m ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(m.gameTitle, style = MaterialTheme.typography.titleSmall)
                            Text("${m.difficulty} • ${m.durationSeconds}s", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "${if (m.won) "WIN " else ""}+${m.score}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (m.won) EmeraldTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    bg: androidx.compose.ui.graphics.Color,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = bg) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = accent)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = accent)
        }
    }
}
