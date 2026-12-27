package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.games.TileSkinOption
import com.example.ui.theme.*
import com.example.util.SoundFeedback

/**
 * Interactive full-board preview modal for any Tile Skin in the Coin Shop.
 * Lets players tap actual 3D beveled tiles to feel the bounce, shimmer & chimes before buying.
 */
@Composable
fun TileSkinPreviewDialog(
    skin: TileSkinOption,
    owned: Boolean,
    active: Boolean,
    coins: Int,
    onBuyOrEquip: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val view = LocalView.current
    val canAfford = coins >= skin.costCoins || owned
    var lastTappedIndex by remember { mutableIntStateOf(-1) }
    var tapCount by remember { mutableIntStateOf(0) }
    val wordLetters = remember { listOf("W", "O", "R", "D", "S") }
    val kbLetters = remember { listOf("Q", "U", "E", "S", "T", "P", "L", "A", "Y") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 430.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, if (skin.darkFace) AccentViolet else skin.borderColor),
                shadowElevation = 18.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = skin.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = skin.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("tile_preview_close_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close preview")
                        }
                    }

                    // Live Interactive Board Stage
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = if (skin.darkFace) Color(0xFF0F172A) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.2.dp, skin.borderColor.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = if (skin.darkFace) Color(0xFF93C5FD) else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Tap any tile to test feel & chime!",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (skin.darkFace) Color.White.copy(alpha = 0.85f) else InkOnLight.copy(alpha = 0.72f)
                                )
                            }

                            // Hero Puzzle Row
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                wordLetters.forEachIndexed { idx, ch ->
                                    val isSelected = idx == lastTappedIndex
                                    val isFound = idx == 0 || idx == 3
                                    PreviewKeyTile(
                                        letter = ch,
                                        skin = skin,
                                        highlighted = isSelected,
                                        foundTint = if (isFound) EmeraldTertiary else null,
                                        sizeDp = 52,
                                        onClick = {
                                            lastTappedIndex = idx
                                            tapCount++
                                            SoundFeedback.correct(view, combo = (tapCount % 5) + 1)
                                        }
                                    )
                                }
                            }

                            // Mini Keyboard Preview Row
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                kbLetters.take(6).forEachIndexed { idx, ch ->
                                    PreviewKeyTile(
                                        letter = ch,
                                        skin = skin,
                                        highlighted = false,
                                        foundTint = null,
                                        sizeDp = 38,
                                        onClick = {
                                            tapCount++
                                            SoundFeedback.tap(view)
                                        }
                                    )
                                }
                            }

                            // Legend Chips
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (skin.darkFace) Color.White.copy(alpha = 0.14f) else Color.White
                                ) {
                                    Text(
                                        text = if (skin.shimmer) "✨ Animated Sheen" else "Clean Matte",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (skin.darkFace) Color.White else InkOnLight,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldTertiary.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "3D Beveled Lip",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (skin.darkFace) EmeraldBright else EmeraldTertiary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Applies automatically across Word Search, Word Hunt, Wordle, Scramble & all keyboard puzzles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    BeveledShopButton(
                        isEquipped = active,
                        isOwned = owned && !active,
                        costCoins = if (!owned) skin.costCoins else null,
                        enabled = active || canAfford,
                        accentColor = if (skin.darkFace) AccentViolet else skin.lipTint,
                        onClick = {
                            onBuyOrEquip()
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "tile_preview_action_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewKeyTile(
    letter: String,
    skin: TileSkinOption,
    highlighted: Boolean,
    foundTint: Color?,
    sizeDp: Int,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else if (highlighted) 1.09f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 460f),
        finishedListener = { pressed = false },
        label = "preview_tile_scale"
    )
    val face = foundTint ?: skin.faceTint
    val lip = foundTint?.copy(alpha = 0.72f) ?: skin.lipTint
    val textColor = when {
        foundTint != null -> Color.White
        skin.darkFace -> Color.White
        else -> InkOnLight
    }

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(lip)
            .clickable {
                pressed = true
                onClick()
            }
            .padding(bottom = 3.5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (skin.shimmer && foundTint == null) {
                        Brush.linearGradient(
                            listOf(
                                face,
                                Color.White.copy(alpha = if (skin.darkFace) 0.2f else 0.8f),
                                face
                            )
                        )
                    } else {
                        Brush.linearGradient(listOf(face, face))
                    }
                )
                .border(
                    width = if (highlighted) 2.2.dp else 1.4.dp,
                    color = if (highlighted) MarigoldBright else skin.borderColor,
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (sizeDp >= 50) 20.sp else 14.sp,
                color = textColor
            )
        }
    }
}
