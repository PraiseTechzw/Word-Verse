package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.LocalGameProgress
import com.example.data.local.LocalStageProgress
import com.example.games.GameCatalog
import com.example.games.GameCategory
import com.example.games.GameDefinition
import com.example.ui.components.LocalAnimationsEnabled
import com.example.ui.theme.*
import com.example.util.SoundFeedback

private enum class LibraryFilterMode(val label: String, val icon: ImageVector) {
    ALL("All", Icons.Rounded.Apps),
    UNPLAYED("New", Icons.Rounded.FiberNew),
    AI("AI", Icons.Rounded.AutoAwesome),
    TIMED("Timed", Icons.Rounded.Timer),
    MASTERED("Cleared", Icons.Rounded.CheckCircle)
}

@Composable
fun LibraryScreen(
    selectedCategory: GameCategory?,
    progressMap: Map<Int, LocalGameProgress>,
    stageProgressMap: Map<Pair<Int, Int>, LocalStageProgress>,
    onSelectCategory: (GameCategory?) -> Unit,
    onLaunchGame: (GameDefinition) -> Unit
) {
    val view = LocalView.current
    val animationsEnabled = LocalAnimationsEnabled.current
    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(LibraryFilterMode.ALL) }

    val totalStagesCleared = remember(stageProgressMap) {
        stageProgressMap.values.count { it.cleared }
    }
    val totalStars = remember(stageProgressMap) {
        stageProgressMap.values.sumOf { it.stars }
    }
    val completedGamesCount = remember(progressMap) {
        progressMap.values.count { it.completed }
    }

    val filteredGames = remember(selectedCategory, query, filterMode, progressMap) {
        val q = query.trim()
        GameCatalog.allGames.filter { game ->
            val catMatch = selectedCategory == null || game.category == selectedCategory
            val textMatch = q.isEmpty() ||
                game.title.contains(q, ignoreCase = true) ||
                game.description.contains(q, ignoreCase = true) ||
                game.modeTag.contains(q, ignoreCase = true) ||
                game.number.toString() == q
            val played = (progressMap[game.number]?.timesPlayed ?: 0) > 0
            val completed = progressMap[game.number]?.completed == true
            val modeMatch = when (filterMode) {
                LibraryFilterMode.ALL -> true
                LibraryFilterMode.UNPLAYED -> !played
                LibraryFilterMode.AI -> game.supportsAi
                LibraryFilterMode.TIMED -> game.isTimed
                LibraryFilterMode.MASTERED -> completed
            }
            catMatch && textMatch && modeMatch
        }
    }

    val surpriseGame = remember(progressMap, filteredGames) {
        val pool = if (filteredGames.isNotEmpty()) filteredGames else GameCatalog.allGames
        pool.firstOrNull { (progressMap[it.number]?.timesPlayed ?: 0) == 0 } ?: pool.random()
    }

    val heroPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_library_hero_thumb_1798365997494)
    } else null

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 108.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Full-bleed 3D arcade library hero banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp),
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 6.dp,
                border = BorderStroke(1.5.dp, GoldTrimSoft)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = R.drawable.img_library_hero_thumb_1798365997494,
                        contentDescription = "WordVerse 90 games library banner",
                        placeholder = heroPreview,
                        error = heroPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE60E2163),
                                        Color(0xB8173691),
                                        Color(0x18173691)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                            .widthIn(max = 250.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = MarigoldBright.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = "90 GAMES • 9,000 STAGES",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    color = InkOnLight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "Arcade Library",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "$completedGamesCount/90 won • $totalStagesCleared stages • $totalStars ★",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(role = Role.Button) {
                                    SoundFeedback.tap(view)
                                    onLaunchGame(surpriseGame)
                                }
                                .testTag("library_quick_play_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = MarigoldBright,
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Casino,
                                    contentDescription = "Quick play random game",
                                    tint = InkOnLight,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Quick Play",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = InkOnLight
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search input + quick mode filter chips
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search 90 games, tags, or #number...") },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    SoundFeedback.tick(view)
                                    query = ""
                                }
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("library_search_input"),
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LibraryFilterMode.entries) { mode ->
                        val selected = filterMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = {
                                SoundFeedback.tick(view)
                                filterMode = mode
                            },
                            label = {
                                Text(
                                    mode.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = mode.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                // Rich Category Selector Pills with counts
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        CategoryPillChip(
                            label = "All",
                            countText = "${GameCatalog.TOTAL_GAMES}",
                            accent = MaterialTheme.colorScheme.primary,
                            icon = Icons.Rounded.GridView,
                            selected = selectedCategory == null,
                            animationsEnabled = animationsEnabled,
                            onClick = {
                                SoundFeedback.tap(view)
                                onSelectCategory(null)
                            }
                        )
                    }
                    items(GameCategory.entries) { cat ->
                        val catGames = remember(cat) { GameCatalog.byCategory(cat) }
                        val catWon = remember(cat, progressMap) {
                            catGames.count { progressMap[it.number]?.completed == true }
                        }
                        CategoryPillChip(
                            label = cat.shortTitle,
                            countText = "$catWon/${catGames.size}",
                            accent = cat.accent,
                            icon = cat.icon,
                            selected = selectedCategory == cat,
                            animationsEnabled = animationsEnabled,
                            onClick = {
                                SoundFeedback.tap(view)
                                onSelectCategory(if (selectedCategory == cat) null else cat)
                            }
                        )
                    }
                }
            }
        }

        // Animated Category Spotlight Banner when filtered
        item(span = { GridItemSpan(maxLineSpan) }) {
            AnimatedVisibility(
                visible = selectedCategory != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                selectedCategory?.let { cat ->
                    val catGames = remember(cat) { GameCatalog.byCategory(cat) }
                    val catStagesCleared = remember(cat, stageProgressMap) {
                        catGames.sumOf { g ->
                            (1..GameCatalog.STAGES_PER_GAME).count { stage ->
                                stageProgressMap[g.number to stage]?.cleared == true
                            }
                        }
                    }
                    val catMaxStages = catGames.size * GameCatalog.STAGES_PER_GAME
                    val ratio = if (catMaxStages > 0) catStagesCleared.toFloat() / catMaxStages else 0f
                    val stickerRes = category3DStickerRes(cat)
                    val previewPainter = if (LocalInspectionMode.current) painterResource(stickerRes) else null

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = cat.container,
                        border = BorderStroke(1.2.dp, cat.accent.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = stickerRes,
                                contentDescription = cat.title,
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkOnLight
                                )
                                Text(
                                    text = cat.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkOnLight.copy(alpha = 0.78f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { ratio.coerceIn(0f, 1f) },
                                        color = cat.accent,
                                        trackColor = Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                    )
                                    Text(
                                        text = "$catStagesCleared/$catMaxStages",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkOnLight
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Result count bar
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${filteredGames.size} games available",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (query.isNotBlank() || selectedCategory != null || filterMode != LibraryFilterMode.ALL) {
                    TextButton(
                        onClick = {
                            SoundFeedback.tick(view)
                            query = ""
                            filterMode = LibraryFilterMode.ALL
                            onSelectCategory(null)
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Clear Filters")
                    }
                }
            }
        }

        if (filteredGames.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "No matching games found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Try another keyword or clear your filters to browse all 90 games.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                SoundFeedback.tap(view)
                                query = ""
                                filterMode = LibraryFilterMode.ALL
                                onSelectCategory(null)
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Reset Filters")
                        }
                    }
                }
            }
        } else {
            items(filteredGames, key = { it.number }) { game ->
                val stagesCleared = remember(game.number, stageProgressMap) {
                    (1..GameCatalog.STAGES_PER_GAME).count { stage ->
                        stageProgressMap[game.number to stage]?.cleared == true
                    }
                }
                val starsEarned = remember(game.number, stageProgressMap) {
                    (1..GameCatalog.STAGES_PER_GAME).sumOf { stage ->
                        stageProgressMap[game.number to stage]?.stars ?: 0
                    }
                }
                GameIconGridTile(
                    game = game,
                    stagesCleared = stagesCleared,
                    starsEarned = starsEarned,
                    completed = progressMap[game.number]?.completed == true,
                    animationsEnabled = animationsEnabled,
                    onClick = {
                        SoundFeedback.tap(view)
                        onLaunchGame(game)
                    }
                )
            }
        }
    }
}

@Composable
private fun CategoryPillChip(
    label: String,
    countText: String,
    accent: Color,
    icon: ImageVector,
    selected: Boolean,
    animationsEnabled: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected && animationsEnabled) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f),
        label = "cat_pill_scale"
    )
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(role = Role.Tab, onClick = onClick),
        shape = CircleShape,
        color = if (selected) accent else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
        shadowElevation = if (selected) 3.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = CircleShape,
                color = if (selected) Color.White.copy(alpha = 0.24f) else accent.copy(alpha = 0.14f)
            ) {
                Text(
                    text = countText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) Color.White else accent,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

private fun category3DStickerRes(category: GameCategory): Int = when (category) {
    GameCategory.CLASSIC -> R.drawable.game_3d_classic
    GameCategory.BRAIN -> R.drawable.game_3d_brain
    GameCategory.SPEED -> R.drawable.game_3d_speed
    GameCategory.VOCAB -> R.drawable.game_3d_vocab
    GameCategory.CREATIVE -> R.drawable.game_3d_creative
    GameCategory.MULTIPLAYER -> R.drawable.game_3d_arena
    GameCategory.ADVANCED -> R.drawable.game_3d_ai
    GameCategory.BONUS -> R.drawable.game_3d_bonus
}

@Composable
private fun GameIconGridTile(
    game: GameDefinition,
    stagesCleared: Int,
    starsEarned: Int,
    completed: Boolean,
    animationsEnabled: Boolean,
    onClick: () -> Unit
) {
    val stickerRes = category3DStickerRes(game.category)
    val previewPainter = if (LocalInspectionMode.current) painterResource(stickerRes) else null
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && animationsEnabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "game_tile_press"
    )
    val progressRatio = (stagesCleared.toFloat() / GameCatalog.STAGES_PER_GAME).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick
            )
            .testTag("game_card_${game.number}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (completed) 4.dp else 2.dp,
        border = BorderStroke(
            width = if (completed) 1.6.dp else 1.dp,
            color = if (completed) MarigoldBright.copy(alpha = 0.72f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            game.category.accent.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier.size(72.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = stickerRes,
                    contentDescription = "${game.title} 3D sticker",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(3.dp),
                    shape = CircleShape,
                    color = Color(0xCC111522)
                ) {
                    Text(
                        text = "#${game.number}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                if (game.supportsAi) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .size(19.dp)
                            .clip(CircleShape)
                            .background(MarigoldBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "AI enhanced",
                            tint = InkOnLight,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                } else if (game.isTimed) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .size(19.dp)
                            .clip(CircleShape)
                            .background(CoralError),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Timed mode",
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(23.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.2.dp, game.category.accent.copy(alpha = 0.55f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = game.icon,
                            contentDescription = null,
                            tint = game.category.accent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Text(
                text = game.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Slim 100-stage campaign bar
            LinearProgressIndicator(
                progress = { progressRatio },
                color = if (completed) EmeraldBright else game.category.accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .height(4.dp)
                    .clip(CircleShape)
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$stagesCleared/100",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (starsEarned > 0) "$starsEarned" else game.modeTag.take(5),
                            fontFamily = if (starsEarned > 0) JetBrainsMonoFontFamily else null,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1
                        )
                        if (starsEarned > 0) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = MarigoldBright,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
