package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerProfileState
import com.example.firebase.CloudLeaderboardEntry
import com.example.firebase.onGoogleSignInClicked
import com.example.games.GameCatalog
import com.example.games.GameDefinition
import com.example.games.TournamentCatalog
import com.example.games.TournamentEvent
import com.example.ui.LeaderboardUiState
import com.example.ui.TournamentStandingsUiState
import com.example.ui.components.GoldenSunburstBackdrop
import com.example.ui.components.LocalAnimationsEnabled
import com.example.ui.components.TournamentLobbyDialog
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

private enum class ArenaTab(val label: String, val icon: ImageVector) {
    TOURNAMENTS("Tournaments", Icons.Rounded.EmojiEvents),
    ROOMS("Rooms & 1v1", Icons.Rounded.Groups),
    GLOBAL("Global", Icons.Rounded.Public)
}

@Composable
fun LeaderboardScreen(
    player: PlayerProfileState,
    leaderboardState: LeaderboardUiState,
    currentUserId: String?,
    observeTournamentStandings: (String) -> Flow<TournamentStandingsUiState>,
    onAuthSuccess: () -> Unit,
    onLaunchGame: (GameDefinition) -> Unit,
    onStartTournament: (TournamentEvent) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val animationsEnabled = LocalAnimationsEnabled.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var activeTab by remember { mutableStateOf(ArenaTab.TOURNAMENTS) }
    var signingIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var selectedEvent by remember { mutableStateOf<TournamentEvent?>(null) }
    var roomCodeInput by remember { mutableStateOf("") }
    var roomError by remember { mutableStateOf<String?>(null) }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val liveEvents = remember(nowMs / 60_000L) {
        TournamentCatalog.generateLiveEvents(nowMs)
    }

    val heroPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_arena_hero_thumb_1798365997552)
    } else null

    val myGlobalRank = remember(leaderboardState, currentUserId) {
        if (leaderboardState is LeaderboardUiState.Success && !currentUserId.isNullOrBlank()) {
            val idx = leaderboardState.entries.indexOfFirst { it.userId == currentUserId }
            if (idx >= 0) "#${idx + 1}" else "Unranked"
        } else "—"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Full-bleed 3D Arena Colosseum Hero Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp),
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 8.dp,
                border = BorderStroke(1.8.dp, GoldTrim)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = R.drawable.img_arena_hero_thumb_1798365997552,
                        contentDescription = "WordVerse Arena colosseum banner",
                        placeholder = heroPreview,
                        error = heroPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x440D1B4C),
                                        Color(0xCC0D1B4C)
                                    )
                                )
                            )
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                        shape = CircleShape,
                        color = CoralError
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Text(
                                text = "LIVE ONLINE ARENA",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                color = Color.White
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Arena & Tournaments",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ArenaHeroPill(Icons.Rounded.Star, "${player.totalPoints} pts")
                            ArenaHeroPill(Icons.Rounded.Leaderboard, myGlobalRank)
                            ArenaHeroPill(Icons.Rounded.LocalFireDepartment, "${player.streakDays}d")
                        }
                    }
                }
            }
        }

        // Tactile Segmented Tab Switcher
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ArenaTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val scale by animateFloatAsState(
                            targetValue = if (selected && animationsEnabled) 1.03f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 460f),
                            label = "arena_tab_scale_${tab.name}"
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(role = Role.Tab) {
                                    if (activeTab != tab) {
                                        SoundFeedback.tap(view)
                                        activeTab = tab
                                    } else {
                                        SoundFeedback.tick(view)
                                    }
                                }
                                .testTag("arena_tab_${tab.name.lowercase()}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    if (animationsEnabled) {
                        fadeIn(tween(190)) togetherWith fadeOut(tween(130))
                    } else {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    }
                },
                label = "arena_tab_content"
            ) { tab ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (tab) {
                        ArenaTab.TOURNAMENTS -> {
                            Text(
                                text = "Auto-Generated Live Events",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Fresh rotating tournaments are generated automatically worldwide so everyone competes on the same board.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            liveEvents.forEachIndexed { idx, event ->
                                TournamentEventCard(
                                    event = event,
                                    nowMs = nowMs,
                                    featured = idx == 0,
                                    animationsEnabled = animationsEnabled,
                                    onClick = {
                                        SoundFeedback.tap(view)
                                        selectedEvent = event
                                    }
                                )
                            }
                        }

                        ArenaTab.ROOMS -> {
                            // Instant AI-smart room generator card
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, GoldTrimSoft),
                                shadowElevation = 4.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(44.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Rounded.AddCircle,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "Host Online Tournament Room",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                "Auto-picks a themed game & live scoreboard code to share with friends.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            SoundFeedback.correct(view, combo = 1)
                                            val code = TournamentCatalog.generateRoomCode()
                                            val generated = TournamentCatalog.eventForRoomCode(code)
                                            if (generated != null) {
                                                selectedEvent = generated
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .testTag("arena_create_room_button"),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Generate Smart Tournament Room", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }

                            // Join by code card
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        "Join a Friend's Room",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = roomCodeInput,
                                            onValueChange = {
                                                roomCodeInput = TournamentCatalog.normalizeRoomCode(it)
                                                roomError = null
                                            },
                                            placeholder = { Text("Enter code (e.g. W7K9P2)") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("arena_room_code_input"),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        Button(
                                            onClick = {
                                                val ev = TournamentCatalog.eventForRoomCode(roomCodeInput)
                                                if (ev == null) {
                                                    SoundFeedback.wrong(view)
                                                    roomError = "Enter at least 4 letters/digits."
                                                } else {
                                                    SoundFeedback.tap(view)
                                                    selectedEvent = ev
                                                }
                                            },
                                            modifier = Modifier.heightIn(min = 52.dp).testTag("arena_join_room_button"),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Text("Join", fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    roomError?.let {
                                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }

                            // Quick Head-to-Head Modes Grid
                            Text(
                                text = "Competitive Game Modes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            val competitiveQuick = listOf(51, 52, 55, 61)
                            competitiveQuick.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { num ->
                                        val game = GameCatalog.byNumber(num)
                                        CompetitiveModeTile(
                                            game = game,
                                            thumbRes = when (num) {
                                                51 -> R.drawable.img_tourney_live_thumb_1798365997300
                                                52 -> R.drawable.game_3d_arena
                                                55 -> R.drawable.game_3d_brain
                                                else -> R.drawable.game_3d_ai
                                            },
                                            animationsEnabled = animationsEnabled,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                SoundFeedback.tap(view)
                                                onLaunchGame(game)
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        ArenaTab.GLOBAL -> {
                            when (leaderboardState) {
                                is LeaderboardUiState.SignedOut -> {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(24.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.CloudSync,
                                                contentDescription = null,
                                                modifier = Modifier.size(44.dp),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Text("Join Global Rankings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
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
                                                    SoundFeedback.tap(view)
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
                                                shape = RoundedCornerShape(16.dp)
                                            ) {
                                                if (signingIn) {
                                                    CircularProgressIndicator(
                                                        Modifier.size(20.dp),
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                        strokeWidth = 2.dp
                                                    )
                                                } else {
                                                    Row(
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
                                                        Text("Sign in with Google", fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                is LeaderboardUiState.Loading -> {
                                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator()
                                    }
                                }
                                is LeaderboardUiState.Error -> {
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
                                is LeaderboardUiState.Success -> {
                                    if (leaderboardState.entries.isEmpty()) {
                                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                                            Column(
                                                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Leaderboard,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(40.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Text("Be the first champion!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(
                                                    "Finish any game to claim #1 on the global board.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    } else {
                                        WinnersPodiumCard(
                                            topEntries = leaderboardState.entries.take(3),
                                            currentUserId = currentUserId
                                        )
                                        leaderboardState.entries.forEachIndexed { index, entry ->
                                            GlobalStandingRow(
                                                index = index,
                                                entry = entry,
                                                isMe = entry.userId == currentUserId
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
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    selectedEvent?.let { ev ->
        TournamentLobbyDialog(
            event = ev,
            standingsFlow = remember(ev.id) { observeTournamentStandings(ev.id) },
            currentUserId = currentUserId,
            onAuthSuccess = onAuthSuccess,
            onPlayRound = { chosen ->
                selectedEvent = null
                onStartTournament(chosen)
            },
            onDismiss = { selectedEvent = null }
        )
    }
}

@Composable
private fun ArenaHeroPill(icon: ImageVector, text: String) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MarigoldBright, modifier = Modifier.size(13.dp))
            Text(text, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
private fun TournamentEventCard(
    event: TournamentEvent,
    nowMs: Long,
    featured: Boolean,
    animationsEnabled: Boolean,
    onClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(event.thumbnailRes) else null
    val countdown = TournamentCatalog.formatCountdown(event.endsAtEpochMs, nowMs)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && animationsEnabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 480f),
        label = "tourney_card_press"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick
            )
            .testTag("tournament_card_${event.cadence.id}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (featured) 6.dp else 3.dp,
        border = BorderStroke(
            width = if (featured) 1.8.dp else 1.dp,
            color = if (featured) MarigoldBright else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        if (featured) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth().height(136.dp)) {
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
                                Brush.verticalGradient(listOf(Color(0x220F172A), Color(0xDD0F172A)))
                            )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(shape = CircleShape, color = event.cadence.accent) {
                            Text(
                                text = "FEATURED • ${event.cadence.badgeText}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Surface(shape = CircleShape, color = Color(0xCC111522)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = MarigoldBright, modifier = Modifier.size(12.dp))
                                Text(countdown, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(event.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("${event.game.title} • Stage ${event.stageNumber}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = MarigoldBright, modifier = Modifier.size(18.dp))
                        Text("+${event.rewardCoins} coins", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        Text("• +${event.rewardXp} XP", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = event.cadence.accent) {
                        Text(
                            text = "ENTER",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.size(76.dp)) {
                    AsyncImage(
                        model = event.thumbnailRes,
                        contentDescription = event.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp))
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
                        shape = CircleShape,
                        color = event.cadence.accent
                    ) {
                        Text(
                            text = event.cadence.badgeText.take(6),
                            fontSize = 7.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${event.game.title} • Stage ${event.stageNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "⏱ $countdown",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = event.cadence.accent
                        )
                        Text(
                            text = "🪙 +${event.rewardCoins}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MarigoldSecondary
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = event.cadence.accent.copy(alpha = 0.14f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Open tournament",
                        tint = event.cadence.accent,
                        modifier = Modifier.padding(8.dp).size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompetitiveModeTile(
    game: GameDefinition,
    thumbRes: Int,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(thumbRes) else null
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && animationsEnabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 480f),
        label = "comp_tile_press"
    )
    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick
            ),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = thumbRes,
                contentDescription = game.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(86.dp)
            )
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = game.modeTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = game.category.accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun GlobalStandingRow(
    index: Int,
    entry: CloudLeaderboardEntry,
    isMe: Boolean
) {
    val rankColor = when (index) {
        0 -> MarigoldBright
        1 -> Color(0xFF94A3B8)
        2 -> AccentCoral
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = if (isMe) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary) else null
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
                    color = if (index <= 2) InkOnLight else MaterialTheme.colorScheme.onSurface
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
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, GoldTrimSoft)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(198.dp)) {
            GoldenSunburstBackdrop(
                rayColor = MarigoldBright.copy(alpha = 0.14f),
                glowColor = MarigoldBright.copy(alpha = 0.24f),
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
                    badgeColor = Color(0xFF94A3B8),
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
    color: Color,
    badgeColor: Color,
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
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = if (isMe) "You" else entry.displayName.substringBefore(" "),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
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
