package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.ui.theme.*

@Composable
fun LibraryScreen(
    selectedCategory: GameCategory?,
    progressMap: Map<Int, LocalGameProgress>,
    stageProgressMap: Map<Pair<Int, Int>, LocalStageProgress>,
    onSelectCategory: (GameCategory?) -> Unit,
    onLaunchGame: (GameDefinition) -> Unit
) {
    var query by remember { mutableStateOf("") }

    val filteredGames = remember(selectedCategory, query) {
        GameCatalog.allGames.filter { game ->
            val catMatch = selectedCategory == null || game.category == selectedCategory
            val q = query.trim()
            val textMatch = q.isEmpty() ||
                game.title.contains(q, ignoreCase = true) ||
                game.description.contains(q, ignoreCase = true) ||
                game.number.toString() == q
            catMatch && textMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "WordVerse",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "All",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Surface(
                    shape = CircleShape,
                    color = CobaltPrimary
                ) {
                    Text(
                        text = "${filteredGames.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Word Games",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search 90 games...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InkMuted) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("library_search_input"),
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = CreamWarmPill,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = CobaltPrimary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    CategoryPillChip(
                        label = "All",
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) }
                    )
                }
                items(GameCategory.entries) { cat ->
                    CategoryPillChip(
                        label = cat.shortTitle,
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) }
                    )
                }
            }
        }

        if (filteredGames.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.SearchOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("No matching games found", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { query = ""; onSelectCategory(null) }) {
                        Text("Reset Filters")
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 104.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredGames, key = { it.number }) { game ->
                    val stagesCleared = (1..GameCatalog.STAGES_PER_GAME).count { stage ->
                        stageProgressMap[game.number to stage]?.cleared == true
                    }
                    val starsEarned = (1..GameCatalog.STAGES_PER_GAME).sumOf { stage ->
                        stageProgressMap[game.number to stage]?.stars ?: 0
                    }
                    GameIconGridTile(
                        game = game,
                        stagesCleared = stagesCleared,
                        starsEarned = starsEarned,
                        completed = progressMap[game.number]?.completed == true,
                        onClick = { onLaunchGame(game) }
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun CategoryPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) CobaltPrimary else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.5.dp, CobaltPrimary)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else InkOnLight
            )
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
    onClick: () -> Unit
) {
    val stickerRes = category3DStickerRes(game.category)
    val previewPainter = if (LocalInspectionMode.current) painterResource(stickerRes) else null

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("game_card_${game.number}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, if (completed) EmeraldTertiary.copy(alpha = 0.45f) else IvoryOutlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Glossy 3D game tile sticker!
            Box(
                modifier = Modifier.size(68.dp),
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
                // Tiny subtle unique game-number micro-pill in top-left for instant scanning across 90 games
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(2.dp),
                    shape = CircleShape,
                    color = InkOnLight.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = "${game.number}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
                if (game.supportsAi) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(18.dp)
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
                }
                // Mini specific mechanic icon badge in bottom-right so every game tile feels uniquely identifiable
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, game.category.accent.copy(alpha = 0.4f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = game.icon,
                            contentDescription = null,
                            tint = game.category.accent,
                            modifier = Modifier.size(12.dp)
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

            Text(
                text = "$stagesCleared/${GameCatalog.STAGES_PER_GAME} stages",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Warm cream star pill matching the library tile footer
            Surface(
                shape = CircleShape,
                color = CreamWarmPill
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (starsEarned > 0) "$starsEarned" else "#${game.number}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = InkOnLight
                    )
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MarigoldBright,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}
