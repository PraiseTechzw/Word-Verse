package com.example.ui.games

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.games.GameCategory
import com.example.games.GameMechanic
import com.example.ui.components.LocalAnimationsEnabled
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class GameBackdropPalette(
    @param:DrawableRes val artRes: Int,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val tertiaryGlow: Color,
    val darkTopTint: Color,
    val darkBottomTint: Color,
    val lightTopTint: Color,
    val lightBottomTint: Color,
    val motifKind: Int // 0 = constellation rings, 1 = sunlit bokeh, 2 = drifting diamonds, 3 = organic arcs
)

private fun backdropFor(category: GameCategory, mechanic: GameMechanic): GameBackdropPalette {
    return when {
        mechanic == GameMechanic.AI_MASTER || category == GameCategory.ADVANCED -> GameBackdropPalette(
            artRes = R.drawable.img_ai_master,
            primaryGlow = Color(0xFF06B6D4),
            secondaryGlow = Color(0xFF7C3AED),
            tertiaryGlow = Color(0xFF38BDF8),
            darkTopTint = Color(0xFF0B1426),
            darkBottomTint = Color(0xFF141132),
            lightTopTint = Color(0xFFEAF7FF),
            lightBottomTint = Color(0xFFEDE9FE),
            motifKind = 0
        )
        mechanic == GameMechanic.WORD_SEARCH -> GameBackdropPalette(
            artRes = R.drawable.img_stage_roadmap_bg_1798368379174,
            primaryGlow = Color(0xFF2563EB),
            secondaryGlow = Color(0xFF10B981),
            tertiaryGlow = Color(0xFFF59E0B),
            darkTopTint = Color(0xFF0E1B2B),
            darkBottomTint = Color(0xFF112622),
            lightTopTint = Color(0xFFEAF3FF),
            lightBottomTint = Color(0xFFECFDF5),
            motifKind = 3
        )
        mechanic == GameMechanic.WORD_HUNT_WHEEL -> GameBackdropPalette(
            artRes = R.drawable.img_kingdom_banner,
            primaryGlow = Color(0xFF8B5CF6),
            secondaryGlow = Color(0xFFF59E0B),
            tertiaryGlow = Color(0xFF10B981),
            darkTopTint = Color(0xFF1A1432),
            darkBottomTint = Color(0xFF0F222C),
            lightTopTint = Color(0xFFF5F0FF),
            lightBottomTint = Color(0xFFFFF8E8),
            motifKind = 1
        )
        mechanic == GameMechanic.WORDLE || mechanic == GameMechanic.SCRAMBLE -> GameBackdropPalette(
            artRes = R.drawable.img_word_hero,
            primaryGlow = Color(0xFF3B82F6),
            secondaryGlow = Color(0xFFF59E0B),
            tertiaryGlow = Color(0xFF10B981),
            darkTopTint = Color(0xFF10192E),
            darkBottomTint = Color(0xFF1B1B30),
            lightTopTint = Color(0xFFEEF5FF),
            lightBottomTint = Color(0xFFFFF7E6),
            motifKind = 2
        )
        category == GameCategory.CLASSIC -> GameBackdropPalette(
            artRes = R.drawable.img_library_hero_thumb_1798365997494,
            primaryGlow = Color(0xFF2563EB),
            secondaryGlow = Color(0xFF60A5FA),
            tertiaryGlow = Color(0xFFF59E0B),
            darkTopTint = Color(0xFF0F1A2E),
            darkBottomTint = Color(0xFF17223B),
            lightTopTint = Color(0xFFEDF4FF),
            lightBottomTint = Color(0xFFFAF6EE),
            motifKind = 2
        )
        category == GameCategory.BRAIN -> GameBackdropPalette(
            artRes = R.drawable.img_onboard_chimes_1798364910766,
            primaryGlow = Color(0xFF7C3AED),
            secondaryGlow = Color(0xFF06B6D4),
            tertiaryGlow = Color(0xFFEC4899),
            darkTopTint = Color(0xFF16112C),
            darkBottomTint = Color(0xFF0E1D33),
            lightTopTint = Color(0xFFF3EEFF),
            lightBottomTint = Color(0xFFECFAFF),
            motifKind = 0
        )
        category == GameCategory.SPEED -> GameBackdropPalette(
            artRes = R.drawable.img_arena_hero_thumb_1798365997552,
            primaryGlow = Color(0xFFF43F5E),
            secondaryGlow = Color(0xFFF59E0B),
            tertiaryGlow = Color(0xFFFB7185),
            darkTopTint = Color(0xFF26111B),
            darkBottomTint = Color(0xFF241A12),
            lightTopTint = Color(0xFFFFF1F2),
            lightBottomTint = Color(0xFFFFFBEB),
            motifKind = 2
        )
        category == GameCategory.VOCAB -> GameBackdropPalette(
            artRes = R.drawable.img_stage_roadmap_bg_1798368379174,
            primaryGlow = Color(0xFF059669),
            secondaryGlow = Color(0xFF34D399),
            tertiaryGlow = Color(0xFFFBBF24),
            darkTopTint = Color(0xFF0C211B),
            darkBottomTint = Color(0xFF10252C),
            lightTopTint = Color(0xFFECFDF5),
            lightBottomTint = Color(0xFFFEFCE8),
            motifKind = 3
        )
        category == GameCategory.CREATIVE -> GameBackdropPalette(
            artRes = R.drawable.img_daily_challenge_hero_1798365106573,
            primaryGlow = Color(0xFFD97706),
            secondaryGlow = Color(0xFFF59E0B),
            tertiaryGlow = Color(0xFFEC4899),
            darkTopTint = Color(0xFF24180E),
            darkBottomTint = Color(0xFF231326),
            lightTopTint = Color(0xFFFFFBEB),
            lightBottomTint = Color(0xFFFDF2F8),
            motifKind = 1
        )
        category == GameCategory.MULTIPLAYER -> GameBackdropPalette(
            artRes = R.drawable.img_tourney_live_thumb_1798365997300,
            primaryGlow = Color(0xFFEA580C),
            secondaryGlow = Color(0xFFF59E0B),
            tertiaryGlow = Color(0xFF7C3AED),
            darkTopTint = Color(0xFF241410),
            darkBottomTint = Color(0xFF1B1230),
            lightTopTint = Color(0xFFFFF4ED),
            lightBottomTint = Color(0xFFF5F3FF),
            motifKind = 0
        )
        else -> GameBackdropPalette(
            artRes = R.drawable.img_onboard_world_1798364910459,
            primaryGlow = Color(0xFF0D9488),
            secondaryGlow = Color(0xFF38BDF8),
            tertiaryGlow = Color(0xFF8B5CF6),
            darkTopTint = Color(0xFF0B2024),
            darkBottomTint = Color(0xFF121A30),
            lightTopTint = Color(0xFFF0FDFA),
            lightBottomTint = Color(0xFFEFF6FF),
            motifKind = 3
        )
    }
}

/**
 * Full-bleed atmospheric backdrop rendered behind every gameplay screen.
 * Combines softly veiled illustrated artwork, category-aware luminous gradients,
 * and gentle ambient floating motifs while keeping game boards crisp and readable.
 */
@Composable
fun GameSceneBackdrop(
    category: GameCategory,
    mechanic: GameMechanic,
    modifier: Modifier = Modifier,
    accentOverride: Color? = null
) {
    val palette = backdropFor(category, mechanic)
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.4f
    val animationsOn = LocalAnimationsEnabled.current

    val primaryGlow by animateColorAsState(
        targetValue = accentOverride ?: palette.primaryGlow,
        animationSpec = tween(520),
        label = "backdropPrimaryGlow"
    )
    val secondaryGlow = palette.secondaryGlow
    val tertiaryGlow = palette.tertiaryGlow

    val topBase = if (isDark) palette.darkTopTint else palette.lightTopTint
    val bottomBase = if (isDark) palette.darkBottomTint else palette.lightBottomTint

    val driftPhase = if (animationsOn) {
        val inf = rememberInfiniteTransition(label = "sceneDrift")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "driftAngle"
        ).value
    } else 0.7f

    val breathe = if (animationsOn) {
        val inf = rememberInfiniteTransition(label = "sceneBreathe")
        inf.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breatheScale"
        ).value
    } else 1f

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Base vertical atmospheric sky/parchment wash
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            topBase,
                            lerp(topBase, bottomBase, 0.52f),
                            bottomBase
                        )
                    )
                )
        )

        // 2. Softly veiled illustrated world artwork so every game has real artistic depth
        Image(
            painter = painterResource(id = palette.artRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isDark) 0.22f else 0.20f)
        )

        // 3. Soft translucent readability veil so tiles and letters stay razor-sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to topBase.copy(alpha = if (isDark) 0.56f else 0.60f),
                            0.42f to lerp(topBase, bottomBase, 0.45f).copy(alpha = if (isDark) 0.68f else 0.72f),
                            1.0f to bottomBase.copy(alpha = if (isDark) 0.78f else 0.80f)
                        )
                    )
                )
        )

        // 4. Luminous ambient radial glows & delicate geometric/botanical motifs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val dx = cos(driftPhase) * w * 0.05f
            val dy = sin(driftPhase) * h * 0.03f

            // Top-left hero aurora glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = if (isDark) 0.30f else 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.16f + dx, h * 0.14f + dy),
                    radius = w * 0.72f * breathe
                ),
                center = Offset(w * 0.16f + dx, h * 0.14f + dy),
                radius = w * 0.72f * breathe
            )

            // Mid-right warm accent glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryGlow.copy(alpha = if (isDark) 0.22f else 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.88f - dx, h * 0.52f + dy * 1.4f),
                    radius = w * 0.65f
                ),
                center = Offset(w * 0.88f - dx, h * 0.52f + dy * 1.4f),
                radius = w * 0.65f
            )

            // Bottom radiant glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tertiaryGlow.copy(alpha = if (isDark) 0.22f else 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.48f + dx * 0.7f, h * 0.92f - dy),
                    radius = w * 0.70f * (2f - breathe * 0.92f)
                ),
                center = Offset(w * 0.48f + dx * 0.7f, h * 0.92f - dy),
                radius = w * 0.70f
            )

            val strokeCol = if (isDark) Color.White.copy(alpha = 0.08f) else primaryGlow.copy(alpha = 0.11f)
            when (palette.motifKind) {
                0 -> {
                    // Celestial orbital rings
                    drawCircle(
                        color = strokeCol,
                        radius = w * 0.48f,
                        center = Offset(w * 0.84f, h * 0.16f),
                        style = Stroke(width = 1.6f)
                    )
                    drawCircle(
                        color = strokeCol,
                        radius = w * 0.32f,
                        center = Offset(w * 0.84f, h * 0.16f),
                        style = Stroke(width = 1.2f)
                    )
                    drawCircle(
                        color = strokeCol,
                        radius = w * 0.42f,
                        center = Offset(w * 0.12f, h * 0.84f),
                        style = Stroke(width = 1.4f)
                    )
                }
                1 -> {
                    // Golden halo rings
                    drawCircle(
                        color = secondaryGlow.copy(alpha = if (isDark) 0.10f else 0.14f),
                        radius = w * 0.56f,
                        center = Offset(w * 0.5f, h * 0.62f),
                        style = Stroke(width = 2.2f)
                    )
                    drawCircle(
                        color = primaryGlow.copy(alpha = if (isDark) 0.10f else 0.12f),
                        radius = w * 0.40f,
                        center = Offset(w * 0.5f, h * 0.62f),
                        style = Stroke(width = 1.4f)
                    )
                }
                2 -> {
                    // Crisp floating diamond accents
                    val centers = listOf(
                        Offset(w * 0.12f + dx * 0.4f, h * 0.24f),
                        Offset(w * 0.90f - dx * 0.5f, h * 0.34f),
                        Offset(w * 0.16f - dx * 0.3f, h * 0.72f),
                        Offset(w * 0.86f + dx * 0.4f, h * 0.82f)
                    )
                    centers.forEachIndexed { idx, c ->
                        val r = (18f + idx * 7f)
                        val p = androidx.compose.ui.graphics.Path().apply {
                            moveTo(c.x, c.y - r)
                            lineTo(c.x + r, c.y)
                            lineTo(c.x, c.y + r)
                            lineTo(c.x - r, c.y)
                            close()
                        }
                        drawPath(p, color = strokeCol, style = Stroke(width = 1.6f))
                    }
                }
                else -> {
                    // Soft flowing storybook horizon arcs
                    drawCircle(
                        color = strokeCol,
                        radius = w * 0.88f,
                        center = Offset(w * 0.22f, h * 1.18f),
                        style = Stroke(width = 2.2f)
                    )
                    drawCircle(
                        color = secondaryGlow.copy(alpha = if (isDark) 0.09f else 0.11f),
                        radius = w * 0.76f,
                        center = Offset(w * 0.82f, h * 1.12f),
                        style = Stroke(width = 1.8f)
                    )
                }
            }

            // Gentle drifting luminous bokeh motes (lightweight, calm ambient magic)
            val moteSpecs = listOf(
                Triple(0.14f, 0.20f, 10f),
                Triple(0.82f, 0.22f, 14f),
                Triple(0.28f, 0.46f, 8f),
                Triple(0.76f, 0.58f, 12f),
                Triple(0.18f, 0.78f, 15f),
                Triple(0.66f, 0.84f, 9f),
                Triple(0.48f, 0.14f, 7f),
                Triple(0.90f, 0.72f, 11f),
                Triple(0.36f, 0.88f, 13f)
            )
            moteSpecs.forEachIndexed { idx, (fx, fy, radius) ->
                val phase = driftPhase + idx * 0.85f
                val mx = w * fx + cos(phase) * (14f + idx * 2f)
                val my = h * fy + sin(phase * 0.9f) * (18f + idx * 1.5f)
                val col = when (idx % 3) {
                    0 -> primaryGlow
                    1 -> secondaryGlow
                    else -> tertiaryGlow
                }
                drawCircle(
                    color = col.copy(alpha = if (isDark) 0.20f else 0.16f),
                    radius = radius,
                    center = Offset(mx, my)
                )
                drawCircle(
                    color = Color.White.copy(alpha = if (isDark) 0.26f else 0.52f),
                    radius = radius * 0.36f,
                    center = Offset(mx, my)
                )
            }
        }
    }
}
