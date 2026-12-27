package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.sin

private data class WelcomeSlide3D(
    val badge: String,
    val title: String,
    val subtitle: String,
    @param:DrawableRes val artRes: Int,
    val artDescription: String,
    val highlights: List<String>,
    val accent: Color,
    val accentDeep: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val isAudioPreviewSlide: Boolean = false
)

private val welcomeSlides3D = listOf(
    WelcomeSlide3D(
        badge = "WELCOME TO WORDVERSE",
        title = "90 Word Games.\n9,000 Stages.",
        subtitle = "Every game climbs through 100 auto-scaling stages — from Warm-Up to Legend — getting smarter and richer as you play.",
        artRes = R.drawable.img_onboard_world_1798364910459,
        artDescription = "3D floating island made of colorful letter puzzle blocks climbing toward a golden crown tower",
        highlights = listOf("90 Games", "100 Stages Each", "Auto-Scaling"),
        accent = Color(0xFF2953E5),
        accentDeep = Color(0xFF1A37A8),
        bgTop = Color(0xFFDEE9FF),
        bgBottom = Color(0xFFFBF5E7)
    ),
    WelcomeSlide3D(
        badge = "WARM AUDIO & FEEL",
        title = "Every Word Sings\nWith Your Streak.",
        subtitle = "Low-latency musical chimes rise smoothly in pitch with every combo hit, paired with crisp spring animations and haptics.",
        artRes = R.drawable.img_onboard_chimes_1798364910766,
        artDescription = "3D glossy wooden letter tiles floating above glowing emerald and golden musical chime bars",
        highlights = listOf("Musical Chimes", "Combo Pitch", "Haptic Bounce"),
        accent = Color(0xFF059669),
        accentDeep = Color(0xFF046848),
        bgTop = Color(0xFFD5F5EE),
        bgBottom = Color(0xFFF2FBF9),
        isAudioPreviewSlide = true
    ),
    WelcomeSlide3D(
        badge = "COINS, SKINS & LOOT",
        title = "Unlock a Shop Full\nof Style & Power.",
        subtitle = "Spend earned coins on boosters, colorful themes, shimmering 3D tile skins, rare stickers, and Lucky Wheel spins.",
        artRes = R.drawable.img_onboard_vault_1798364910517,
        artDescription = "3D open treasure chest overflowing with coins and gems beside a colorful spin wheel and glossy letter tiles",
        highlights = listOf("Tile Skins", "Lucky Wheel", "3D Stickers"),
        accent = Color(0xFFD97706),
        accentDeep = Color(0xFF9A4D04),
        bgTop = Color(0xFFFFECCD),
        bgBottom = Color(0xFFFDF8EE)
    ),
    WelcomeSlide3D(
        badge = "PLAY SMARTER DAILY",
        title = "Chase Daily Loot\n& Mastery Glory.",
        subtitle = "Conquer the Daily Featured Challenge for bonus coins and XP, protect your streak, and watch your mastery grow every day.",
        artRes = R.drawable.img_onboard_trophy_1798364911489,
        artDescription = "3D championship golden trophy on a royal violet-and-gold podium with floating diamond stars and flame",
        highlights = listOf("+75c Daily", "Streak Flame", "Live Stats"),
        accent = Color(0xFF6D28D9),
        accentDeep = Color(0xFF47169A),
        bgTop = Color(0xFFE9E0FF),
        bgBottom = Color(0xFFF7F4FE)
    )
)

@Composable
fun OnboardingTourDialog(
    onFinish: () -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    val pagerState = rememberPagerState(pageCount = { welcomeSlides3D.size })
    val activeSlide = welcomeSlides3D[pagerState.currentPage]
    val isLastPage = pagerState.currentPage == welcomeSlides3D.lastIndex
    var previewCombo by remember { mutableIntStateOf(0) }

    BackHandler {
        if (pagerState.currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        } else {
            onFinish()
        }
    }

    val animatedBgTop by animateColorAsState(
        targetValue = activeSlide.bgTop,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "onboard_bg_top"
    )
    val animatedBgBottom by animateColorAsState(
        targetValue = activeSlide.bgBottom,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "onboard_bg_bottom"
    )
    val animatedAccent by animateColorAsState(
        targetValue = activeSlide.accent,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "onboard_accent"
    )
    val animatedAccentDeep by animateColorAsState(
        targetValue = activeSlide.accentDeep,
        animationSpec = tween(360, easing = FastOutSlowInEasing),
        label = "onboard_accent_deep"
    )
    val progressFraction by animateFloatAsState(
        targetValue = (pagerState.currentPage + 1f) / welcomeSlides3D.size.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "onboard_progress"
    )

    // Continuous ambient animation clock driving floating motes, glow aura, sheen & gentle levitation
    val infiniteTransition = rememberInfiniteTransition(label = "onboard_ambient")
    val ambientPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )
    val sheenProgress by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen_progress"
    )

    Dialog(
        onDismissRequest = onFinish,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(animatedBgTop, animatedBgBottom)))
        ) {
            // Subtle floating ambient sparkles & glowing bokeh backdrop
            AmbientSparkleField(
                phase = ambientPhase,
                tint = animatedAccent,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Progress Bar + Skip Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, animatedAccent.copy(alpha = 0.18f))
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${welcomeSlides3D.size}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = animatedAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.65f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressFraction)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(animatedAccent, MarigoldBright)
                                    )
                                )
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                SoundFeedback.tap(view)
                                onFinish()
                            }
                            .testTag("onboarding_skip_button"),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, InkOnLight.copy(alpha = 0.08f))
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Skip",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkOnLight.copy(alpha = 0.72f)
                            )
                        }
                    }
                }

                // 3D Animated Horizontal Pager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) { page ->
                    val slide = welcomeSlides3D[page]
                    val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                    val artPreview = if (LocalInspectionMode.current) painterResource(slide.artRes) else null

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // 3D Parallax Floating Diorama Stage
                        Box(
                            modifier = Modifier
                                .size(296.dp)
                                .graphicsLayer {
                                    // True 3D perspective card tilt while swiping
                                    cameraDistance = 14f * density
                                    rotationY = (pageOffset * -18f).coerceIn(-22f, 22f)
                                    rotationZ = (pageOffset * -2.2f).coerceIn(-4f, 4f)
                                    val s = lerp(0.82f, 1f, 1f - absOffset)
                                    scaleX = s
                                    scaleY = s
                                    alpha = lerp(0.45f, 1f, 1f - absOffset)
                                    // Gentle continuous levitation bobbing
                                    translationY = sin(ambientPhase + page * 1.1f) * 9f
                                    translationX = pageOffset * -34f
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            // Soft glowing radial pedestal halo behind the 3D render
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            slide.accent.copy(alpha = 0.28f),
                                            MarigoldBright.copy(alpha = 0.14f),
                                            Color.Transparent
                                        )
                                    ),
                                    radius = size.minDimension * 0.52f
                                )
                            }

                            // Floating 3D soft shadow disc underneath
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .offset(y = (-8).dp)
                                    .width((178 - (sin(ambientPhase + page * 1.1f) * 14f)).dp)
                                    .height(18.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                slide.accentDeep.copy(alpha = 0.22f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )

                            // Framed Glossy 3D Artwork Card
                            Surface(
                                modifier = Modifier
                                    .size(258.dp)
                                    .padding(bottom = 6.dp),
                                shape = RoundedCornerShape(36.dp),
                                color = Color.White,
                                border = BorderStroke(
                                    width = 3.2.dp,
                                    brush = Brush.linearGradient(
                                        listOf(GoldTrim, Color.White, GoldTrim.copy(alpha = 0.85f))
                                    )
                                ),
                                shadowElevation = 18.dp
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    AsyncImage(
                                        model = slide.artRes,
                                        contentDescription = slide.artDescription,
                                        placeholder = artPreview,
                                        error = artPreview,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    // Periodic diagonal specular glass sheen
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val xPos = size.width * sheenProgress
                                        val bandW = size.width * 0.30f
                                        drawRect(
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color.White.copy(alpha = 0.28f),
                                                    Color.Transparent
                                                ),
                                                start = Offset(xPos - bandW, 0f),
                                                end = Offset(xPos + bandW, size.height)
                                            )
                                        )
                                    }
                                }
                            }

                            // Orbiting 3D sparkle stars around the frame
                            OrbitingSparkleStars(
                                phase = ambientPhase + page * 0.8f,
                                accent = slide.accent,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Content block with staggered parallax fade/slide
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    alpha = lerp(0.25f, 1f, 1f - absOffset)
                                    translationY = absOffset * 38f
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = slide.accent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, slide.accent.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = slide.badge,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.1.sp,
                                    color = slide.accent,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 35.sp,
                                textAlign = TextAlign.Center,
                                color = InkOnLight
                            )

                            Text(
                                text = slide.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 21.sp,
                                textAlign = TextAlign.Center,
                                color = InkOnLight.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .widthIn(max = 350.dp)
                                    .padding(horizontal = 6.dp)
                            )

                            // Compact Feature Highlight Chips
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                slide.highlights.forEach { label ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.88f),
                                        border = BorderStroke(1.dp, slide.accent.copy(alpha = 0.22f)),
                                        shadowElevation = 2.dp
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = slide.accentDeep,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            // Interactive Musical Chime Demo Pill on Slide 2
                            if (slide.isAudioPreviewSlide) {
                                var chimePulse by remember { mutableStateOf(false) }
                                val pulseScale by animateFloatAsState(
                                    targetValue = if (chimePulse) 1.07f else 1f,
                                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 480f),
                                    finishedListener = { chimePulse = false },
                                    label = "chime_pulse"
                                )
                                Surface(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .heightIn(min = 48.dp)
                                        .graphicsLayer {
                                            scaleX = pulseScale
                                            scaleY = pulseScale
                                        }
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button) {
                                            previewCombo = (previewCombo % 6) + 1
                                            chimePulse = true
                                            SoundFeedback.correct(view, combo = previewCombo)
                                        }
                                        .testTag("onboarding_audio_preview_button"),
                                    shape = CircleShape,
                                    color = slide.accent,
                                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.65f)),
                                    shadowElevation = 4.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.GraphicEq,
                                            contentDescription = "Play combo chime sample",
                                            tint = MarigoldBright,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (previewCombo == 0) "Tap to hear combo chime"
                                            else "Combo ×$previewCombo chime! Tap again",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Animated Page Indicators + Tactile 3D CTA Row
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Morphing pill dot indicators
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(welcomeSlides3D.size) { idx ->
                            val selected = idx == pagerState.currentPage
                            val dotWidth by animateDpAsState(
                                targetValue = if (selected) 30.dp else 9.dp,
                                animationSpec = spring(dampingRatio = 0.58f, stiffness = 400f),
                                label = "onboard_dot_w_$idx"
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (selected) animatedAccent else InkOnLight.copy(alpha = 0.16f),
                                label = "onboard_dot_c_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        SoundFeedback.tap(view)
                                        scope.launch { pagerState.animateScrollToPage(idx) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(9.dp)
                                        .width(dotWidth)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                            }
                        }
                    }

                    // Tactile Back + Primary 3D Beveled CTA
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 440.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (pagerState.currentPage > 0) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFFD1D5DB))
                                    .clickable(role = Role.Button) {
                                        SoundFeedback.tap(view)
                                        scope.launch {
                                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                        }
                                    }
                                    .padding(bottom = 4.dp)
                                    .testTag("onboarding_back_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Previous slide",
                                        tint = InkOnLight,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        // 3D Beveled Primary Action Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(animatedAccentDeep)
                                .clickable(role = Role.Button) {
                                    if (isLastPage) {
                                        SoundFeedback.victory(view)
                                        onFinish()
                                    } else {
                                        SoundFeedback.tap(view)
                                        scope.launch {
                                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                        }
                                    }
                                }
                                .padding(bottom = 5.dp)
                                .testTag("onboarding_next_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 51.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                animatedAccent,
                                                animatedAccent.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isLastPage) "Start Playing" else "Next",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = if (isLastPage) Icons.Rounded.PlayArrow else Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = MarigoldBright,
                                        modifier = Modifier.size(22.dp)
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

@Composable
private fun AmbientSparkleField(
    phase: Float,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val orbs = listOf(
            Triple(0.14f, 0.16f, 44f),
            Triple(0.86f, 0.22f, 52f),
            Triple(0.12f, 0.68f, 38f),
            Triple(0.90f, 0.72f, 48f),
            Triple(0.50f, 0.08f, 34f)
        )
        orbs.forEachIndexed { i, (fx, fy, radius) ->
            val driftY = sin(phase + i * 1.4f) * 18f
            val driftX = cos(phase * 0.8f + i * 0.9f) * 12f
            drawCircle(
                color = if (i % 2 == 0) Color.White.copy(alpha = 0.36f) else tint.copy(alpha = 0.09f),
                radius = radius,
                center = Offset(w * fx + driftX, h * fy + driftY)
            )
        }
    }
}

@Composable
private fun OrbitingSparkleStars(
    phase: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val orbitRadius = size.minDimension * 0.485f
        val starConfigs = listOf(
            Triple(0.2f, 11f, MarigoldBright),
            Triple(2.3f, 8.5f, accent),
            Triple(4.1f, 10f, Color.White),
            Triple(5.4f, 7.5f, MarigoldBright)
        )
        starConfigs.forEachIndexed { i, (baseAngle, r, color) ->
            val angle = baseAngle + sin(phase + i) * 0.14f
            val twinkle = 0.75f + 0.25f * sin(phase * 2f + i * 1.7f)
            val starX = cx + (cos(angle.toDouble()) * orbitRadius).toFloat()
            val starY = cy + (sin(angle.toDouble()) * orbitRadius).toFloat()
            drawFourPointStar(
                center = Offset(starX, starY),
                radius = r * twinkle,
                color = color.copy(alpha = 0.92f)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.32f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.4f, center.y - inner * 0.4f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.4f, center.y + inner * 0.4f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.4f, center.y + inner * 0.4f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.4f, center.y - inner * 0.4f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}
