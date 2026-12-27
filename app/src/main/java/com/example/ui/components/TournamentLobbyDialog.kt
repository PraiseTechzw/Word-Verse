package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.firebase.onGoogleSignInClicked
import com.example.games.GameCatalog
import com.example.games.TournamentCatalog
import com.example.games.TournamentEvent
import com.example.ui.TournamentStandingsUiState
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

@Composable
fun TournamentLobbyDialog(
    event: TournamentEvent,
    standingsFlow: Flow<TournamentStandingsUiState>,
    currentUserId: String?,
    onAuthSuccess: () -> Unit,
    onPlayRound: (TournamentEvent) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var signingIn by remember { mutableStateOf(false) }

    val standingsState by standingsFlow.collectAsStateWithLifecycle(initialValue = TournamentStandingsUiState.Loading)

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(event.id) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val countdown = TournamentCatalog.formatCountdown(event.endsAtEpochMs, nowMs)
    val tier = remember(event.stageNumber) { GameCatalog.stageTierFor(event.stageNumber) }
    val previewPainter = if (LocalInspectionMode.current) painterResource(event.thumbnailRes) else null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .heightIn(max = 720.dp),
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, GoldTrim),
                shadowElevation = 16.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Full-bleed 3D Tournament Hero Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    ) {
                        AsyncImage(
                            model = event.thumbnailRes,
                            contentDescription = event.title,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x660F172A),
                                            Color(0xE60F172A)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = event.cadence.accent
                            ) {
                                Text(
                                    text = if (event.isCustomRoom) "ROOM ${event.roomCode}" else event.cadence.badgeText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = {
                                        SoundFeedback.tap(view)
                                        val shareText = if (event.isCustomRoom) {
                                            "Join my live WordVerse tournament! Enter room code ${event.roomCode} in Arena (${event.game.title}, Stage ${event.stageNumber})."
                                        } else {
                                            "Compete with me in WordVerse's ${event.title} (${event.game.title}, Stage ${event.stageNumber}) — ends in $countdown!"
                                        }
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Invite friends online"))
                                    },
                                    modifier = Modifier.testTag("tournament_share_button")
                                ) {
                                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.45f)) {
                                        Icon(
                                            Icons.Rounded.Share,
                                            contentDescription = "Share tournament invite",
                                            tint = Color.White,
                                            modifier = Modifier.padding(7.dp).size(18.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { SoundFeedback.tick(view); onDismiss() }) {
                                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.45f)) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Close tournament lobby",
                                            tint = Color.White,
                                            modifier = Modifier.padding(7.dp).size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${event.game.title} • Stage ${event.stageNumber} (${tier.label})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Countdown + Rewards Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LobbyStatChip(
                            icon = Icons.Rounded.Timer,
                            label = "Ends In",
                            value = countdown,
                            accent = CoralError,
                            modifier = Modifier.weight(1f)
                        )
                        LobbyStatChip(
                            icon = Icons.Rounded.MonetizationOn,
                            label = "Pool",
                            value = "+${event.rewardCoins}",
                            accent = MarigoldSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        LobbyStatChip(
                            icon = Icons.Rounded.Bolt,
                            label = "XP",
                            value = "+${event.rewardXp}",
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = event.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Live Online Standings Section
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldBright)
                            )
                            Text(
                                text = "Live Online Standings",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (standingsState is TournamentStandingsUiState.Success) {
                            val count = (standingsState as TournamentStandingsUiState.Success).entries.size
                            Text(
                                text = "$count joined",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .heightIn(min = 120.dp, max = 250.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        when (val state = standingsState) {
                            is TournamentStandingsUiState.SignedOut -> {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Sign in with Google to appear on the live online board and compete against real players.",
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                signingIn = true
                                                onGoogleSignInClicked(
                                                    context = context,
                                                    credentialManager = credentialManager,
                                                    onAuthSuccess = { signingIn = false; onAuthSuccess() },
                                                    onAuthError = { signingIn = false },
                                                    scope = scope,
                                                    onAuthCancelled = { signingIn = false }
                                                )
                                            },
                                            enabled = !signingIn,
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(if (signingIn) "Signing in..." else "Sign in with Google")
                                        }
                                    }
                                }
                            }
                            is TournamentStandingsUiState.Loading -> {
                                Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                }
                            }
                            is TournamentStandingsUiState.Error -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.errorContainer
                                ) {
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            is TournamentStandingsUiState.Success -> {
                                if (state.entries.isEmpty()) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.EmojiEvents,
                                                contentDescription = null,
                                                tint = MarigoldBright,
                                                modifier = Modifier.size(30.dp)
                                            )
                                            Text(
                                                "Claim the #1 spot!",
                                                fontWeight = FontWeight.ExtraBold,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                "Play a round to post your score live or share this room with friends online.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        itemsIndexed(state.entries, key = { _, e -> e.userId }) { idx, entry ->
                                            val isMe = entry.userId == currentUserId
                                            val rankColor = when (idx) {
                                                0 -> MarigoldBright
                                                1 -> Color(0xFF94A3B8)
                                                2 -> AccentCoral
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier.size(26.dp).clip(CircleShape).background(rankColor),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            "${idx + 1}",
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (idx <= 2) InkOnLight else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = if (isMe) "${entry.displayName} (You)" else entry.displayName,
                                                            fontWeight = FontWeight.Bold,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = "${entry.runs} runs • ${entry.wins} wins",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    Text(
                                                        text = "${entry.bestScore} pts",
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.ExtraBold,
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

                    // Action Footer
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Button(
                            onClick = {
                                SoundFeedback.correct(view, combo = 2)
                                onPlayRound(event)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("tournament_play_round_button"),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = event.cadence.accent)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PLAY ROUND • STAGE ${event.stageNumber}",
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LobbyStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
                Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = accent)
            }
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
