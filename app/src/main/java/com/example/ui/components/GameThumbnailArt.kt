package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.games.GameCategory
import com.example.games.GameDefinition
import com.example.games.GameMechanic
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class GameTilePalette(
    val top: Color,
    val mid: Color,
    val bottom: Color,
    val accent: Color,
    val highlight: Color
)

/**
 * Generates a unique, vibrant harmonic palette for every game #1..#90 based on its category
 * anchored with a deterministic hue/value shift so neighboring tiles look unmistakably distinct.
 */
private fun paletteForGame(game: GameDefinition): GameTilePalette {
    val baseHue = when (game.category) {
        GameCategory.CLASSIC -> 216f   // Sapphire Cobalt
        GameCategory.BRAIN -> 268f     // Royal Amethyst
        GameCategory.SPEED -> 352f     // Crimson Rose
        GameCategory.VOCAB -> 158f     // Emerald Jade
        GameCategory.CREATIVE -> 36f   // Amber Gold
        GameCategory.MULTIPLAYER -> 16f // Flame Coral
        GameCategory.ADVANCED -> 192f  // Cyber Cyan
        GameCategory.BONUS -> 174f     // Luminous Teal
    }
    // Golden-angle inspired spread inside a harmonious +/- 38° band around category hue
    val slotOffset = ((game.number * 37) % 13) - 6
    val h1 = (baseHue + slotOffset * 6.5f + 360f) % 360f
    val h2 = (h1 + 26f + (game.number % 3) * 8f) % 360f
    val hAccent = (h1 + 148f) % 360f
    val satBoost = ((game.number * 7) % 15) / 100f // 0.00..0.14

    val top = Color(android.graphics.Color.HSVToColor(floatArrayOf(h1, (0.68f + satBoost).coerceAtMost(0.86f), 0.92f)))
    val mid = Color(android.graphics.Color.HSVToColor(floatArrayOf(h2, (0.76f + satBoost).coerceAtMost(0.92f), 0.72f)))
    val bottom = Color(android.graphics.Color.HSVToColor(floatArrayOf((h2 + 12f) % 360f, 0.86f, 0.42f)))
    val accent = Color(android.graphics.Color.HSVToColor(floatArrayOf(hAccent, 0.72f, 0.98f)))
    val highlight = Color(android.graphics.Color.HSVToColor(floatArrayOf(h1, 0.25f, 1.0f)))
    return GameTilePalette(top, mid, bottom, accent, highlight)
}

/**
 * Handcrafted, glossy, unique game thumbnail artwork tailored to each of the 90 WordVerse games.
 * Combines a per-game harmonic gradient, a mechanic-specific miniature gameplay board illustration,
 * subtle specular glass sheen, and a floating crisp emblem badge.
 */
@Composable
fun GameThumbnailArt(
    game: GameDefinition,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
    cornerRadius: Dp = 18.dp,
    showMedallion: Boolean = true
) {
    val palette = remember(game.number, game.category) { paletteForGame(game) }
    val seed = remember(game.number) { game.number }
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        modifier = modifier.size(size),
        shape = shape,
        shadowElevation = 3.dp,
        border = BorderStroke(1.4.dp, Color.White.copy(alpha = 0.55f)),
        color = palette.mid
    ) {
        Box(modifier = Modifier.fillMaxSize().clip(shape)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                // 1. Rich multi-stop diagonal background gradient unique per game
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(palette.top, palette.mid, palette.bottom),
                        start = Offset(if (seed % 2 == 0) 0f else w, 0f),
                        end = Offset(if (seed % 2 == 0) w else 0f, h)
                    )
                )

                // 2. Soft radiant spotlight glow behind miniature motif
                val glowCenter = Offset(
                    x = w * (0.35f + (seed % 3) * 0.15f),
                    y = h * (0.28f + (seed % 2) * 0.10f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.highlight.copy(alpha = 0.42f), Color.Transparent),
                        center = glowCenter,
                        radius = w * 0.72f
                    ),
                    center = glowCenter,
                    radius = w * 0.72f
                )

                // 3. Decorative background corner arc variation
                drawCircle(
                    color = Color.White.copy(alpha = 0.09f),
                    radius = w * 0.52f,
                    center = Offset(if (seed % 2 == 0) w * 0.95f else w * 0.05f, h * 0.96f),
                    style = Stroke(width = w * 0.06f)
                )

                // 4. Bespoke mechanic-specific miniature gameplay board art
                when (game.mechanic) {
                    GameMechanic.WORDLE -> drawWordleMotif(palette, seed)
                    GameMechanic.SCRAMBLE -> drawScrambleMotif(palette, seed)
                    GameMechanic.WORD_SEARCH -> drawWordSearchMotif(palette, seed)
                    GameMechanic.HANGMAN_MISSING -> drawHangmanMotif(palette)
                    GameMechanic.WORD_HUNT_WHEEL -> drawWheelMotif(palette, seed)
                    GameMechanic.CROSSWORD -> drawCrosswordMotif(palette, seed)
                    GameMechanic.QUIZ_CHOICE -> drawQuizMotif(palette, seed)
                    GameMechanic.MATCH_PAIRS -> drawMatchMotif(palette)
                    GameMechanic.WORD_CONNECTIONS -> drawConnectionsMotif(palette, seed)
                    GameMechanic.FAST_TYPE -> drawSpeedMotif(palette)
                    GameMechanic.WORD_CHAIN_LADDER -> drawLadderMotif(palette)
                    GameMechanic.CIPHER_DECODE -> drawCipherMotif(palette)
                    GameMechanic.SENTENCE_STORY -> drawStoryMotif(palette)
                    GameMechanic.AI_MASTER -> drawAiConstellationMotif(palette)
                }

                // 5. Crisp diagonal top-left specular glass sheen
                val sheen = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.85f, 0f)
                    lineTo(0f, h * 0.52f)
                    close()
                }
                drawPath(
                    path = sheen,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.28f),
                            Color.White.copy(alpha = 0.02f)
                        )
                    )
                )

                // 6. Subtle sparkle star unique position
                val sx = w * (0.20f + ((seed * 19) % 58) / 100f)
                val sy = h * 0.16f
                val sr = w * 0.045f
                val star = Path().apply {
                    moveTo(sx, sy - sr)
                    quadraticTo(sx, sy, sx + sr, sy)
                    quadraticTo(sx, sy, sx, sy + sr)
                    quadraticTo(sx, sy, sx - sr, sy)
                    quadraticTo(sx, sy, sx, sy - sr)
                    close()
                }
                drawPath(star, color = Color.White.copy(alpha = 0.72f))
            }

            // 7. Crisp elevated bottom-center / bottom-end game icon medallion
            if (showMedallion) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding((size * 0.06f).coerceAtLeast(3.dp))
                        .size((size * 0.34f).coerceIn(20.dp, 30.dp)),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.2.dp, palette.mid.copy(alpha = 0.45f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = game.icon,
                            contentDescription = null,
                            tint = palette.mid,
                            modifier = Modifier.size((size * 0.19f).coerceIn(12.dp, 18.dp))
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawWordleMotif(palette: GameTilePalette, seed: Int) {
    val cols = 3
    val rows = 3
    val pad = size.width * 0.18f
    val gap = size.width * 0.055f
    val cell = (size.width - pad * 2f - gap * (cols - 1)) / cols
    val exact = Color(0xFF10B981)
    val close = Color(0xFFFBBF24)
    val miss = Color.White.copy(alpha = 0.28f)
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val code = (r * 3 + c + seed) % 4
            val col = when {
                r == 2 -> exact
                code == 0 -> exact
                code == 1 -> close
                else -> miss
            }
            val x = pad + c * (cell + gap)
            val y = size.height * 0.19f + r * (cell + gap)
            drawRoundRect(
                color = col,
                topLeft = Offset(x, y),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(cell * 0.22f, cell * 0.22f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(x, y),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(cell * 0.22f, cell * 0.22f),
                style = Stroke(width = 1.2f)
            )
        }
    }
}

private fun DrawScope.drawScrambleMotif(palette: GameTilePalette, seed: Int) {
    val w = size.width
    val h = size.height
    val tiles = listOf(
        Triple(w * 0.30f, h * 0.36f, -16f),
        Triple(w * 0.62f, h * 0.30f, 14f),
        Triple(w * 0.42f, h * 0.64f, 8f)
    )
    // Connecting arc
    val path = Path().apply {
        moveTo(tiles[0].first, tiles[0].second)
        quadraticTo(w * 0.50f, h * 0.14f, tiles[1].first, tiles[1].second)
        quadraticTo(w * 0.64f, h * 0.52f, tiles[2].first, tiles[2].second)
    }
    drawPath(path, color = palette.highlight.copy(alpha = 0.72f), style = Stroke(width = w * 0.045f, cap = StrokeCap.Round))
    val tileSz = w * 0.25f
    tiles.forEachIndexed { idx, (cx, cy, ang) ->
        val rAngle = if (seed % 2 == 0) ang else -ang
        rotate(rAngle, pivot = Offset(cx, cy)) {
            drawRoundRect(
                color = if (idx == 1) Color(0xFFFBBF24) else Color.White,
                topLeft = Offset(cx - tileSz / 2f, cy - tileSz / 2f),
                size = Size(tileSz, tileSz),
                cornerRadius = CornerRadius(tileSz * 0.24f, tileSz * 0.24f)
            )
            drawRoundRect(
                color = palette.bottom.copy(alpha = 0.3f),
                topLeft = Offset(cx - tileSz / 2f, cy - tileSz / 2f),
                size = Size(tileSz, tileSz),
                cornerRadius = CornerRadius(tileSz * 0.24f, tileSz * 0.24f),
                style = Stroke(width = 1.6f)
            )
        }
    }
}

private fun DrawScope.drawWordSearchMotif(palette: GameTilePalette, seed: Int) {
    val w = size.width
    val pad = w * 0.16f
    val step = (w - pad * 2f) / 3f
    for (r in 0..3) {
        for (c in 0..3) {
            drawCircle(
                color = Color.White.copy(alpha = 0.50f),
                radius = w * 0.036f,
                center = Offset(pad + c * step, pad + r * step)
            )
        }
    }
    // Two vibrant highlighter capsules crossing diagonally/horizontally
    val cap1Start = Offset(pad, pad + (if (seed % 2 == 0) 0f else step))
    val cap1End = Offset(pad + step * 3f, pad + (if (seed % 2 == 0) step * 2f else step))
    drawLine(
        color = Color(0xFFFBBF24).copy(alpha = 0.85f),
        start = cap1Start,
        end = cap1End,
        strokeWidth = w * 0.14f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF34D399).copy(alpha = 0.85f),
        start = Offset(pad, pad + step * 3f),
        end = Offset(pad + step * 2f, pad + step * 3f),
        strokeWidth = w * 0.13f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawHangmanMotif(palette: GameTilePalette) {
    val w = size.width
    val h = size.height
    val stroke = w * 0.06f
    // Subtle glowing arch frame
    drawLine(Color.White.copy(alpha = 0.78f), Offset(w * 0.22f, h * 0.22f), Offset(w * 0.62f, h * 0.22f), stroke, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.78f), Offset(w * 0.26f, h * 0.22f), Offset(w * 0.26f, h * 0.60f), stroke, StrokeCap.Round)
    drawCircle(Color(0xFFFBBF24), radius = w * 0.10f, center = Offset(w * 0.58f, h * 0.38f), style = Stroke(width = stroke * 0.85f))
    // Blank word slots below
    val slotW = w * 0.12f
    val gap = w * 0.05f
    val startX = (w - (slotW * 4 + gap * 3)) / 2f
    for (i in 0..3) {
        val x = startX + i * (slotW + gap)
        drawLine(
            color = if (i % 2 == 0) Color.White else palette.accent,
            start = Offset(x, h * 0.70f),
            end = Offset(x + slotW, h * 0.70f),
            strokeWidth = w * 0.065f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawWheelMotif(palette: GameTilePalette, seed: Int) {
    val cx = size.width / 2f
    val cy = size.height * 0.46f
    val r = size.width * 0.30f
    drawCircle(Color.White.copy(alpha = 0.20f), radius = r * 1.18f, center = Offset(cx, cy))
    drawCircle(Color.White.copy(alpha = 0.72f), radius = r, center = Offset(cx, cy), style = Stroke(width = size.width * 0.045f))
    val pts = (0 until 5).map { i ->
        val ang = -PI / 2.0 + seed * 0.3 + i * (2.0 * PI / 5.0)
        Offset(cx + (r * cos(ang)).toFloat(), cy + (r * sin(ang)).toFloat())
    }
    // Glowing connecting word line across wheel
    for (i in 0..2) {
        drawLine(Color(0xFFFBBF24), pts[i], pts[(i + 2) % 5], strokeWidth = size.width * 0.06f, cap = StrokeCap.Round)
    }
    pts.forEachIndexed { idx, p ->
        drawCircle(
            color = if (idx <= 3) Color.White else Color.White.copy(alpha = 0.75f),
            radius = size.width * 0.085f,
            center = p
        )
    }
}

private fun DrawScope.drawCrosswordMotif(palette: GameTilePalette, seed: Int) {
    val w = size.width
    val cell = w * 0.20f
    val gap = w * 0.035f
    val startX = (w - (cell * 3 + gap * 2)) / 2f
    val startY = w * 0.16f
    for (r in 0..2) {
        for (c in 0..2) {
            val isBlack = (r == 1 && c == 1 && seed % 2 == 0) || (r == 0 && c == 2 && seed % 2 == 1) || (r == 2 && c == 0)
            drawRoundRect(
                color = if (isBlack) palette.bottom.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.92f),
                topLeft = Offset(startX + c * (cell + gap), startY + r * (cell + gap)),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(cell * 0.2f, cell * 0.2f)
            )
            if (!isBlack && (r == 1 || c == 1)) {
                drawCircle(
                    color = palette.mid,
                    radius = cell * 0.16f,
                    center = Offset(startX + c * (cell + gap) + cell / 2f, startY + r * (cell + gap) + cell / 2f)
                )
            }
        }
    }
}

private fun DrawScope.drawQuizMotif(palette: GameTilePalette, seed: Int) {
    val w = size.width
    val barW = w * 0.64f
    val barH = w * 0.13f
    val left = w * 0.18f
    val correctIdx = seed % 3
    for (i in 0..2) {
        val y = w * 0.20f + i * (barH + w * 0.07f)
        val isCorrect = i == correctIdx
        drawRoundRect(
            color = if (isCorrect) Color(0xFF10B981) else Color.White.copy(alpha = 0.85f),
            topLeft = Offset(left, y),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(barH / 2f, barH / 2f)
        )
        drawCircle(
            color = if (isCorrect) Color.White else palette.mid.copy(alpha = 0.55f),
            radius = barH * 0.30f,
            center = Offset(left + barH * 0.55f, y + barH / 2f)
        )
    }
}

private fun DrawScope.drawMatchMotif(palette: GameTilePalette) {
    val w = size.width
    val lx = w * 0.26f
    val rx = w * 0.74f
    val ys = listOf(w * 0.25f, w * 0.48f, w * 0.71f)
    val curveColors = listOf(Color(0xFFFBBF24), Color(0xFF34D399), Color(0xFF60A5FA))
    val pairs = listOf(0 to 2, 1 to 0, 2 to 1)
    pairs.forEachIndexed { idx, (l, r) ->
        val path = Path().apply {
            moveTo(lx, ys[l])
            cubicTo(w * 0.50f, ys[l], w * 0.50f, ys[r], rx, ys[r])
        }
        drawPath(path, color = curveColors[idx], style = Stroke(width = w * 0.055f, cap = StrokeCap.Round))
    }
    ys.forEach { y ->
        drawCircle(Color.White, radius = w * 0.075f, center = Offset(lx, y))
        drawCircle(Color.White, radius = w * 0.075f, center = Offset(rx, y))
    }
}

private fun DrawScope.drawConnectionsMotif(palette: GameTilePalette, seed: Int) {
    val w = size.width
    val colors = listOf(Color(0xFFFBBF24), Color(0xFF10B981), Color(0xFF60A5FA), Color(0xFFA78BFA))
    val pad = w * 0.17f
    val gap = w * 0.06f
    val box = (w - pad * 2f - gap) / 2f
    for (r in 0..1) {
        for (c in 0..1) {
            val col = colors[(r * 2 + c + seed) % colors.size]
            drawRoundRect(
                color = col,
                topLeft = Offset(pad + c * (box + gap), pad + r * (box + gap)),
                size = Size(box, box),
                cornerRadius = CornerRadius(box * 0.24f, box * 0.24f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(pad + c * (box + gap), pad + r * (box + gap)),
                size = Size(box, box),
                cornerRadius = CornerRadius(box * 0.24f, box * 0.24f),
                style = Stroke(width = 1.6f)
            )
        }
    }
}

private fun DrawScope.drawSpeedMotif(palette: GameTilePalette) {
    val w = size.width
    val h = size.height
    // Dynamic angled speed streaks
    listOf(0.24f, 0.42f, 0.60f).forEachIndexed { idx, fy ->
        drawLine(
            color = Color.White.copy(alpha = 0.45f + idx * 0.14f),
            start = Offset(w * 0.10f, h * fy),
            end = Offset(w * (0.48f - idx * 0.06f), h * fy),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )
    }
    // Crisp golden lightning bolt
    val bolt = Path().apply {
        moveTo(w * 0.58f, h * 0.14f)
        lineTo(w * 0.38f, h * 0.52f)
        lineTo(w * 0.54f, h * 0.52f)
        lineTo(w * 0.44f, h * 0.84f)
        lineTo(w * 0.72f, h * 0.42f)
        lineTo(w * 0.55f, h * 0.42f)
        close()
    }
    drawPath(bolt, color = Color(0xFFFDE047))
    drawPath(bolt, color = Color.White, style = Stroke(width = 1.8f))
}

private fun DrawScope.drawLadderMotif(palette: GameTilePalette) {
    val w = size.width
    val h = size.height
    val lx = w * 0.30f
    val rx = w * 0.70f
    drawLine(Color.White.copy(alpha = 0.85f), Offset(lx, h * 0.16f), Offset(lx, h * 0.78f), w * 0.06f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.85f), Offset(rx, h * 0.16f), Offset(rx, h * 0.78f), w * 0.06f, StrokeCap.Round)
    listOf(0.28f, 0.46f, 0.64f).forEachIndexed { idx, fy ->
        drawLine(
            color = if (idx == 0) Color(0xFF34D399) else if (idx == 1) Color(0xFFFBBF24) else Color.White,
            start = Offset(lx, h * fy),
            end = Offset(rx, h * fy),
            strokeWidth = w * 0.075f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCipherMotif(palette: GameTilePalette) {
    val c = Offset(size.width / 2f, size.height * 0.46f)
    val w = size.width
    drawCircle(Color.White.copy(alpha = 0.28f), radius = w * 0.34f, center = c, style = Stroke(width = w * 0.055f))
    drawCircle(Color(0xFFFBBF24), radius = w * 0.23f, center = c, style = Stroke(width = w * 0.045f))
    for (i in 0 until 8) {
        val ang = i * (PI / 4.0)
        val p1 = Offset(c.x + (w * 0.28f * cos(ang)).toFloat(), c.y + (w * 0.28f * sin(ang)).toFloat())
        val p2 = Offset(c.x + (w * 0.38f * cos(ang)).toFloat(), c.y + (w * 0.38f * sin(ang)).toFloat())
        drawLine(Color.White, p1, p2, strokeWidth = w * 0.032f, cap = StrokeCap.Round)
    }
    // Golden keyhole
    drawCircle(Color.White, radius = w * 0.07f, center = Offset(c.x, c.y - w * 0.03f))
    drawLine(Color.White, Offset(c.x, c.y), Offset(c.x, c.y + w * 0.11f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
}

private fun DrawScope.drawStoryMotif(palette: GameTilePalette) {
    val w = size.width
    val h = size.height
    // Open storybook pages
    val leftPage = Path().apply {
        moveTo(w * 0.50f, h * 0.28f)
        quadraticTo(w * 0.30f, h * 0.18f, w * 0.15f, h * 0.26f)
        lineTo(w * 0.15f, h * 0.68f)
        quadraticTo(w * 0.30f, h * 0.60f, w * 0.50f, h * 0.72f)
        close()
    }
    val rightPage = Path().apply {
        moveTo(w * 0.50f, h * 0.28f)
        quadraticTo(w * 0.70f, h * 0.18f, w * 0.85f, h * 0.26f)
        lineTo(w * 0.85f, h * 0.68f)
        quadraticTo(w * 0.70f, h * 0.60f, w * 0.50f, h * 0.72f)
        close()
    }
    drawPath(leftPage, color = Color.White.copy(alpha = 0.92f))
    drawPath(rightPage, color = Color(0xFFFEF3C7))
    // Tiny text lines
    for (i in 0..2) {
        val y = h * (0.37f + i * 0.09f)
        drawLine(palette.mid.copy(alpha = 0.45f), Offset(w * 0.22f, y), Offset(w * 0.43f, y - h * 0.02f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
        drawLine(palette.mid.copy(alpha = 0.45f), Offset(w * 0.57f, y - h * 0.02f), Offset(w * 0.78f, y), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawAiConstellationMotif(palette: GameTilePalette) {
    val c = Offset(size.width / 2f, size.height * 0.45f)
    val w = size.width
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF67E8F9).copy(alpha = 0.55f), Color.Transparent),
            center = c,
            radius = w * 0.42f
        ),
        center = c,
        radius = w * 0.42f
    )
    drawCircle(Color.White.copy(alpha = 0.45f), radius = w * 0.30f, center = c, style = Stroke(width = w * 0.03f))
    // Glowing 4-point neural star
    val r = w * 0.22f
    val star = Path().apply {
        moveTo(c.x, c.y - r)
        quadraticTo(c.x, c.y, c.x + r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y + r)
        quadraticTo(c.x, c.y, c.x - r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y - r)
        close()
    }
    drawPath(star, color = Color.White)
}
