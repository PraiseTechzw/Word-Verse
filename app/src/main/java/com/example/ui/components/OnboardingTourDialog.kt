package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*
import com.example.util.SoundFeedback
import kotlinx.coroutines.launch

private data class WelcomeSlide(
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val gradientStart: Color,
    val gradientEnd: Color
)

private val welcomeSlides = listOf(
    WelcomeSlide(
        badge = "WELCOME TO WORDVERSE",
        title = "90 Word Games.\n900 Stages to Master.",
        subtitle = "Play Word Search, Word Hunt, Wordle, Crosswords, Chains & AI duels — all offline or synced in the cloud.",
        icon = Icons.Rounded.AutoAwesome,
        gradientStart = CobaltPrimary,
        gradientEnd = AccentViolet
    ),
    WelcomeSlide(
        badge = "WARM AUDIO & FEEL",
        title = "Every Word Sings\nWith Your Streak.",
        subtitle = "Enjoy low-latency musical chimes that rise in pitch with every combo hit, paired with crisp tactile feedback.",
        icon = Icons.Rounded.MusicNote,
        gradientStart = EmeraldTertiary,
        gradientEnd = AccentCyan
    ),
    WelcomeSlide(
        badge = "COINS, THEMES & SKINS",
        title = "Make WordVerse\nUniquely Yours.",
        subtitle = "Earn coins from daily challenges, spin the Lucky Wheel, and unlock Themes, Tile Skins, Avatars & 3D Stickers.",
        icon = Icons.Rounded.Palette,
        gradientStart = MarigoldSecondary,
        gradientEnd = WheelCtaOrange
    ),
    WelcomeSlide(
        badge = "PLAY SMARTER DAILY",
        title = "Daily Challenges &\nLive Mastery Stats.",
        subtitle = "Clear the Daily Featured Challenge for bonus coins & XP, and track your 28-day streak calendar in Profile.",
        icon = Icons.Rounded.EmojiEvents,
        gradientStart = AccentViolet,
        gradientEnd = AccentRose
    )
)

@Composable
fun OnboardingTourDialog(
    onFinish: () -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { welcomeSlides.size })
    val isLastPage = pagerState.currentPage == welcomeSlides.lastIndex

    Dialog(
        onDismissRequest = onFinish,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Skip Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${welcomeSlides.size}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = {
                            SoundFeedback.tap(view)
                            onFinish()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = "Skip",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Pager Slides
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    val slide = welcomeSlides[page]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(164.dp),
                            shape = RoundedCornerShape(42.dp),
                            border = BorderStroke(3.dp, GoldTrim.copy(alpha = 0.75f)),
                            shadowElevation = 10.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(slide.gradientStart, slide.gradientEnd)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    modifier = Modifier.size(92.dp),
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.18f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = slide.icon,
                                            contentDescription = slide.title,
                                            tint = Color.White,
                                            modifier = Modifier.size(54.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        Surface(
                            shape = CircleShape,
                            color = slide.gradientStart.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = slide.badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                color = slide.gradientStart,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = slide.subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.widthIn(max = 360.dp)
                        )
                    }
                }

                // Bottom Indicator + CTA
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(welcomeSlides.size) { idx ->
                            val selected = idx == pagerState.currentPage
                            val dotWidth by animateDpAsState(
                                targetValue = if (selected) 26.dp else 8.dp,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
                                label = "dotW_$idx"
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                label = "dotC_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(dotWidth)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isLastPage) {
                                SoundFeedback.victory(view)
                                onFinish()
                            } else {
                                SoundFeedback.tap(view)
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .heightIn(min = 54.dp)
                            .testTag("onboarding_next_button")
                    ) {
                        Text(
                            text = if (isLastPage) "Start Playing" else "Next",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = if (isLastPage) Icons.Rounded.PlayArrow else Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
