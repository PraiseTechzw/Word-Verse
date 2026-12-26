package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerProfileState
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.onGoogleSignInClicked
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.ui.LeaderboardUiState
import com.example.ui.components.GoldenSunburstBackdrop
import com.example.ui.theme.*
import java.util.Calendar

@Composable
fun LeaderboardScreen(
    player: PlayerProfileState,
    leaderboardState: LeaderboardUiState,
    currentUserId: String?,
    onAuthSuccess: () -> Unit,
    onLaunchGame: (GameDefinition) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var signingIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val dailyGame = GameCatalog.dailyGame(Calendar.getInstance().get(Calendar.DAY_OF_YEAR))
    val trophyPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_daily_trophy) else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Arena & Leaderboard", style = MaterialTheme.typography.headlineLarge)
        }

        // Daily Challenge card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_daily_trophy,
                        contentDescription = "Daily trophy challenge",
                        placeholder = trophyPreview,
                        error = trophyPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(76.dp).clip(RoundedCornerShape(16.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DAILY RANKED RUN", style = MaterialTheme.typography.labelSmall, color = MarigoldSecondary)
                        Text(dailyGame.title, style = MaterialTheme.typography.titleMedium)
                        Text("Earn 2× streak points today", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = { onLaunchGame(dailyGame) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("arena_play_daily_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Play")
                    }
                }
            }
        }

        // Competitive modes shortcut row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val duel = GameCatalog.byNumber(51)
                val tourney = GameCatalog.byNumber(53)
                FilledTonalButton(
                    onClick = { onLaunchGame(duel) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.SportsMma, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("1v1 Battle")
                }
                FilledTonalButton(
                    onClick = { onLaunchGame(tourney) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tournament")
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Global Standings", style = MaterialTheme.typography.titleLarge)
        }

        when (leaderboardState) {
            is LeaderboardUiState.SignedOut -> {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
                            Text("Join Global Rankings", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Sign in with Google to publish your score (${player.totalPoints} pts) and compete live with WordVerse players worldwide.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            authError?.let {
                                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            Button(
                                onClick = {
                                    signingIn = true
                                    authError = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = { signingIn = false; onAuthSuccess() },
                                        onAuthError = { signingIn = false; authError = it },
                                        scope = scope,
                                        onAuthCancelled = { signingIn = false }
                                    )
                                },
                                enabled = !signingIn,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("leaderboard_sign_in_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                if (signingIn) CircularProgressIndicator(Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                                else Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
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
                                    Text("Sign in with Google")
                                }
                            }
                        }
                    }
                }
            }
            is LeaderboardUiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            is LeaderboardUiState.Error -> {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(
                            text = leaderboardState.message,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
            is LeaderboardUiState.Success -> {
                if (leaderboardState.entries.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                            Column(
                                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Leaderboard, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Be the first champion!", style = MaterialTheme.typography.titleMedium)
                                Text("Finish any game to claim #1 on the board.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    item {
                        WinnersPodiumCard(
                            topEntries = leaderboardState.entries.take(3),
                            currentUserId = currentUserId
                        )
                    }
                    itemsIndexed(leaderboardState.entries, key = { _, e -> e.userId }) { index, entry ->
                        val isMe = entry.userId == currentUserId
                        val rankColor = when (index) {
                            0 -> MarigoldBright
                            1 -> MaterialTheme.colorScheme.outline
                            2 -> AccentCoral
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(34.dp).clip(CircleShape).background(rankColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${index + 1}",
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = InkOnLight
                                    )
                                }
                                Box(
                                    modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(entry.avatarInitial, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isMe) "${entry.displayName} (You)" else entry.displayName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${entry.wins} wins • ${entry.streakDays}d streak",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${entry.totalPoints} pts",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WinnersPodiumCard(
    topEntries: List<CloudLeaderboardEntry>,
    currentUserId: String?
) {
    if (topEntries.isEmpty()) return
    val first = topEntries.getOrNull(0)
    val second = topEntries.getOrNull(1)
    val third = topEntries.getOrNull(2)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(196.dp)) {
            GoldenSunburstBackdrop(
                rayColor = MarigoldBright.copy(alpha = 0.14f),
                glowColor = MarigoldBright.copy(alpha = 0.22f),
                rayCount = 12
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PodiumColumn(
                    rank = 2,
                    entry = second,
                    heightDp = 76,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    badgeColor = MaterialTheme.colorScheme.outline,
                    isMe = second?.userId == currentUserId,
                    modifier = Modifier.weight(1f)
                )
                PodiumColumn(
                    rank = 1,
                    entry = first,
                    heightDp = 104,
                    color = MarigoldContainer,
                    badgeColor = MarigoldBright,
                    isMe = first?.userId == currentUserId,
                    modifier = Modifier.weight(1.1f)
                )
                PodiumColumn(
                    rank = 3,
                    entry = third,
                    heightDp = 62,
                    color = AccentCoralContainer,
                    badgeColor = AccentCoral,
                    isMe = third?.userId == currentUserId,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PodiumColumn(
    rank: Int,
    entry: CloudLeaderboardEntry?,
    heightDp: Int,
    color: androidx.compose.ui.graphics.Color,
    badgeColor: androidx.compose.ui.graphics.Color,
    isMe: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        if (entry != null) {
            if (rank == 1) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = "Champion crown",
                    tint = MarigoldSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = if (isMe) "You" else entry.displayName.substringBefore(" "),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = "${entry.totalPoints}",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
        Surface(
            modifier = Modifier.fillMaxWidth().height(heightDp.dp),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            color = color
        ) {
            Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.padding(top = 10.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#$rank",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = InkOnLight
                    )
                }
            }
        }
    }
}
