package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.games.AppIconOption
import com.example.games.AppThemeOption
import com.example.games.AvatarOption
import com.example.games.ShopBundle
import com.example.games.StickerItem
import com.example.games.TileSkinOption
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tactile 3D beveled button inspired by flagship mobile game storefronts.
 * Reserves a minimum 48.dp interactive touch target with a colored bottom lip.
 */
@Composable
fun BeveledShopButton(
    text: String? = null,
    costCoins: Int? = null,
    isEquipped: Boolean = false,
    isOwned: Boolean = false,
    enabled: Boolean = true,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val faceColor = when {
        isEquipped -> EmeraldTertiary
        isOwned -> MaterialTheme.colorScheme.primary
        enabled -> accentColor
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val lipColor = when {
        isEquipped -> Color(0xFF0A6B4A)
        isOwned -> androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primary, Color.Black, 0.28f)
        enabled -> Color(
            red = (accentColor.red * 0.66f).coerceIn(0f, 1f),
            green = (accentColor.green * 0.66f).coerceIn(0f, 1f),
            blue = (accentColor.blue * 0.66f).coerceIn(0f, 1f),
            alpha = 1f
        )
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val contentColor = if (enabled || isEquipped || isOwned) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(lipColor)
            .clickable(
                enabled = enabled && !isEquipped,
                role = Role.Button,
                onClick = onClick
            )
            .testTag(testTag)
            .padding(bottom = if (isEquipped) 2.dp else 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            faceColor.copy(alpha = if (enabled || isEquipped || isOwned) 1f else 0.7f),
                            faceColor
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                when {
                    isEquipped -> {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Equipped",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = text ?: "USING",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    isOwned -> {
                        Text(
                            text = text ?: "EQUIP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    costCoins != null && costCoins > 0 -> {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = if (enabled) MarigoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = text ?: "%,d".format(costCoins),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = contentColor,
                            maxLines = 1
                        )
                    }
                    else -> {
                        Text(
                            text = text ?: "FREE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            color = contentColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreRibbonBadge(
    label: String,
    bgColor: Color,
    textColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        shadowElevation = 2.dp
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
            color = textColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

/**
 * Hero Featured Deal card with subtle rotating golden sunburst rays & bespoke 3D treasure artwork.
 */
@Composable
fun ShopSpotlightHeroCard(
    bundle: ShopBundle,
    ownedCount: Int,
    coins: Int,
    onBuy: () -> Unit
) {
    val canAfford = coins >= bundle.costCoins
    val artPreview = if (LocalInspectionMode.current) painterResource(bundle.artRes) else null
    val infiniteTransition = rememberInfiniteTransition(label = "shop_sunburst")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sunburst_rotation"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = LevelUpPurpleStart,
        border = BorderStroke(2.2.dp, GoldTrim),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primary, Color(0xFF1E1B4B), 0.45f),
                            MaterialTheme.colorScheme.primary,
                            androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primary, Color.White, 0.18f)
                        )
                    )
                )
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(26.dp))
            ) {
                val center = Offset(size.width * 0.19f, size.height * 0.50f)
                val rayCount = 12
                val radius = size.width * 0.65f
                rotate(degrees = angle, pivot = center) {
                    for (i in 0 until rayCount) {
                        val a1 = Math.toRadians((i * 360.0 / rayCount))
                        val a2 = Math.toRadians((i * 360.0 / rayCount) + 12.0)
                        val p = Path().apply {
                            moveTo(center.x, center.y)
                            lineTo(center.x + (radius * cos(a1)).toFloat(), center.y + (radius * sin(a1)).toFloat())
                            lineTo(center.x + (radius * cos(a2)).toFloat(), center.y + (radius * sin(a2)).toFloat())
                            close()
                        }
                        drawPath(p, color = MarigoldBright.copy(alpha = 0.09f))
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StoreRibbonBadge(
                        label = "FEATURED DEAL • SAVE 40c",
                        bgColor = MarigoldBright,
                        textColor = InkOnLight
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "Owned: $ownedCount",
                            fontSize = 10.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        border = BorderStroke(2.2.dp, MarigoldBright),
                        shadowElevation = 6.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = bundle.artRes,
                                contentDescription = bundle.title,
                                placeholder = artPreview,
                                error = artPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp),
                                shape = RoundedCornerShape(7.dp),
                                color = Color(0xFF0E9F6E)
                            ) {
                                Text(
                                    text = "×${bundle.quantity}",
                                    fontSize = 10.sp,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = bundle.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = bundle.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                BeveledShopButton(
                    costCoins = bundle.costCoins,
                    enabled = canAfford,
                    accentColor = Color(0xFF0E9F6E),
                    onClick = onBuy,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "buy_${bundle.id}_hero"
                )
            }
        }
    }
}

/**
 * Glossy 2-column Booster storefront card with rich 3D artwork medallions.
 */
@Composable
fun ShopBoosterGridCard(
    bundle: ShopBundle,
    ownedCount: Int,
    coins: Int,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canAfford = coins >= bundle.costCoins
    val artPreview = if (LocalInspectionMode.current) painterResource(bundle.artRes) else null
    val quantityLabel = when {
        bundle.id.contains("time") -> "+${bundle.quantity * 20}s"
        else -> "×${bundle.quantity}"
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (bundle.badge != null) 2.dp else 1.2.dp,
            color = if (bundle.badge != null) GoldTrim else bundle.accent.copy(alpha = 0.3f)
        ),
        shadowElevation = if (bundle.badge != null) 4.dp else 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(bundle.container, bundle.accent.copy(alpha = 0.2f))
                        )
                    )
            ) {
                Surface(
                    modifier = Modifier
                        .size(76.dp)
                        .align(Alignment.Center),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, bundle.accent.copy(alpha = 0.45f)),
                    shadowElevation = 5.dp
                ) {
                    AsyncImage(
                        model = bundle.artRes,
                        contentDescription = bundle.title,
                        placeholder = artPreview,
                        error = artPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = bundle.accent,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = quantityLabel,
                        fontSize = 10.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                bundle.badge?.let { tag ->
                    StoreRibbonBadge(
                        label = tag,
                        bgColor = if (tag.contains("BEST")) MarigoldBright else AccentRose,
                        textColor = if (tag.contains("BEST")) InkOnLight else Color.White,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = bundle.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = bundle.description,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    lineHeight = 14.sp,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Owned: $ownedCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = bundle.accent
                )
                BeveledShopButton(
                    costCoins = bundle.costCoins,
                    enabled = canAfford,
                    accentColor = bundle.accent,
                    onClick = onBuy,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "buy_${bundle.id}"
                )
            }
        }
    }
}

/**
 * Glossy 2-column App Theme card with a live miniature app UI mockup painted in the theme's exact palette.
 */
@Composable
fun ThemeShopCard(
    theme: AppThemeOption,
    owned: Boolean,
    active: Boolean,
    coins: Int,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canAfford = coins >= theme.costCoins || owned
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (active) 2.4.dp else 1.2.dp,
            color = if (active) EmeraldTertiary else theme.primaryLight.copy(alpha = 0.35f)
        ),
        shadowElevation = if (active) 5.dp else 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Live miniature app screen preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(theme.primaryLight.copy(alpha = 0.22f), theme.backgroundLight)
                        )
                    )
                    .padding(10.dp)
            ) {
                // Miniature Phone Mockup
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .align(Alignment.BottomCenter),
                    shape = RoundedCornerShape(14.dp),
                    color = theme.backgroundLight,
                    border = BorderStroke(1.2.dp, theme.primaryLight.copy(alpha = 0.32f)),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // Mini top bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(theme.primaryLight)
                            )
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(theme.secondaryLight)
                            )
                        }
                        // Mini hero card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(theme.surfaceLight)
                                .border(0.8.dp, theme.containerLight, RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(theme.containerLight)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                        .background(theme.onContainerLight.copy(alpha = 0.4f))
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.45f)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(theme.tertiaryLight.copy(alpha = 0.7f))
                                )
                            }
                        }
                        // Mini bottom CTA pill
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(theme.primaryLight, theme.tertiaryLight)
                                    )
                                )
                        )
                    }
                }

                StoreRibbonBadge(
                    label = when {
                        active -> "EQUIPPED"
                        owned -> "OWNED"
                        theme.costCoins == 0 -> "FREE"
                        else -> "THEME"
                    },
                    bgColor = when {
                        active -> EmeraldTertiary
                        owned -> MaterialTheme.colorScheme.primary
                        else -> theme.primaryLight
                    },
                    modifier = Modifier.align(Alignment.TopStart)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = theme.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = theme.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    lineHeight = 14.sp,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                BeveledShopButton(
                    isEquipped = active,
                    isOwned = owned && !active,
                    costCoins = if (!owned) theme.costCoins else null,
                    enabled = active || canAfford,
                    accentColor = theme.primaryLight,
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "shop_theme_${theme.id}"
                )
            }
        }
    }
}

/**
 * Glossy 2-column Animated Tile Skin card with live interactive 3D beveled key trio & full-board preview trigger.
 */
@Composable
fun TileSkinShopCard(
    skin: TileSkinOption,
    owned: Boolean,
    active: Boolean,
    coins: Int,
    onAction: () -> Unit,
    onPreview: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val canAfford = coins >= skin.costCoins || owned
    var tappedIdx by remember { mutableIntStateOf(-1) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (active) 2.4.dp else 1.2.dp,
            color = if (active) EmeraldTertiary else skin.borderColor.copy(alpha = 0.65f)
        ),
        shadowElevation = if (active) 5.dp else 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (skin.darkFace) Color(0xFF1E293B) else skin.lipTint.copy(alpha = 0.25f),
                                if (skin.darkFace) Color(0xFF0F172A) else skin.faceTint.copy(alpha = 0.72f)
                            )
                        )
                    )
                    .clickable(onClick = onPreview)
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf("W", "O", "R").forEachIndexed { idx, letter ->
                        val bounce by animateFloatAsState(
                            targetValue = if (tappedIdx == idx) 0.88f else 1f,
                            animationSpec = spring(dampingRatio = 0.4f, stiffness = 500f),
                            finishedListener = { if (tappedIdx == idx) tappedIdx = -1 },
                            label = "tile_bounce_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .graphicsLayer { scaleX = bounce; scaleY = bounce }
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(skin.lipTint)
                                .clickable { tappedIdx = idx }
                                .padding(bottom = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        if (skin.shimmer) {
                                            Brush.linearGradient(
                                                listOf(
                                                    skin.faceTint,
                                                    Color.White.copy(alpha = if (skin.darkFace) 0.16f else 0.8f),
                                                    skin.faceTint
                                                )
                                            )
                                        } else {
                                            Brush.linearGradient(listOf(skin.faceTint, skin.faceTint))
                                        }
                                    )
                                    .border(1.4.dp, skin.borderColor, RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = if (skin.darkFace) Color.White else InkOnLight
                                )
                            }
                        }
                    }
                }
                StoreRibbonBadge(
                    label = when {
                        active -> "EQUIPPED"
                        owned -> "OWNED"
                        skin.shimmer -> "SHIMMER"
                        else -> "CLASSIC"
                    },
                    bgColor = when {
                        active -> EmeraldTertiary
                        owned -> MaterialTheme.colorScheme.primary
                        skin.shimmer -> AccentViolet
                        else -> Color.Black.copy(alpha = 0.35f)
                    },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp),
                    shape = CircleShape,
                    color = if (skin.darkFace) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.08f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = "Preview tile skin",
                            tint = if (skin.darkFace) Color.White else InkOnLight.copy(alpha = 0.72f),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "Tap to preview",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (skin.darkFace) Color.White else InkOnLight.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = skin.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = skin.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    lineHeight = 14.sp,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                BeveledShopButton(
                    isEquipped = active,
                    isOwned = owned && !active,
                    costCoins = if (!owned) skin.costCoins else null,
                    enabled = active || canAfford,
                    accentColor = if (skin.darkFace) AccentViolet else skin.lipTint,
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "shop_skin_${skin.id}"
                )
            }
        }
    }
}

/**
 * Glossy 2-column collectible App Icon storefront card with rounded squircle launcher mockup.
 */
@Composable
fun AppIconShopCard(
    icon: AppIconOption,
    owned: Boolean,
    active: Boolean,
    coins: Int,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canAfford = coins >= icon.costCoins || owned
    val preview = if (LocalInspectionMode.current) painterResource(icon.drawableRes) else null

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (active) 2.4.dp else 1.2.dp,
            color = if (active) EmeraldTertiary else icon.frameColor.copy(alpha = 0.4f)
        ),
        shadowElevation = if (active) 5.dp else 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Mini phone wallpaper preview bay with squircle launcher icon + label
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(icon.frameColor.copy(alpha = 0.22f), icon.frameColor.copy(alpha = 0.08f))
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(68.dp),
                        shape = RoundedCornerShape(19.dp),
                        color = Color.White,
                        border = BorderStroke(2.2.dp, if (active) EmeraldBright else GoldTrim),
                        shadowElevation = 7.dp
                    ) {
                        AsyncImage(
                            model = icon.drawableRes,
                            contentDescription = "${icon.name} app icon",
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = "WordVerse",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                    )
                }

                StoreRibbonBadge(
                    label = when {
                        active -> "ACTIVE"
                        owned -> "OWNED"
                        else -> icon.badgeLabel
                    },
                    bgColor = when {
                        active -> EmeraldTertiary
                        owned -> MaterialTheme.colorScheme.primary
                        else -> icon.frameColor
                    },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = icon.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = icon.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                BeveledShopButton(
                    isEquipped = active,
                    isOwned = owned && !active,
                    costCoins = if (!owned) icon.costCoins else null,
                    enabled = active || canAfford,
                    accentColor = icon.frameColor,
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "shop_app_icon_${icon.id}"
                )
            }
        }
    }
}

/**
 * Glossy 2-column Player Avatar storefront card with rich 3D portraits & radial spotlight.
 */
@Composable
fun AvatarShopCard(
    avatar: AvatarOption,
    owned: Boolean,
    active: Boolean,
    coins: Int,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canAfford = coins >= avatar.costCoins || owned
    val preview = if (LocalInspectionMode.current && avatar.drawableRes != null) {
        painterResource(avatar.drawableRes)
    } else null

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (active) 2.4.dp else 1.2.dp,
            color = if (active) EmeraldTertiary else avatar.ringColor.copy(alpha = 0.45f)
        ),
        shadowElevation = if (active) 5.dp else 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(avatar.bgStart.copy(alpha = 0.35f), avatar.bgEnd.copy(alpha = 0.16f))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(avatar.ringColor.copy(alpha = 0.25f), Color.Transparent)
                        ),
                        radius = size.minDimension * 0.48f
                    )
                }
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(avatar.bgStart, avatar.bgEnd)))
                        .border(3.2.dp, if (active) EmeraldBright else avatar.ringColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (avatar.drawableRes != null) {
                        AsyncImage(
                            model = avatar.drawableRes,
                            contentDescription = avatar.name,
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = avatar.name,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                StoreRibbonBadge(
                    label = when {
                        active -> "EQUIPPED"
                        owned -> "OWNED"
                        avatar.costCoins >= 280 -> "EPIC"
                        avatar.costCoins >= 180 -> "RARE"
                        else -> "AVATAR"
                    },
                    bgColor = when {
                        active -> EmeraldTertiary
                        owned -> MaterialTheme.colorScheme.primary
                        avatar.costCoins >= 280 -> AccentViolet
                        else -> avatar.ringColor
                    },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = avatar.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = avatar.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                BeveledShopButton(
                    isEquipped = active,
                    isOwned = owned && !active,
                    costCoins = if (!owned) avatar.costCoins else null,
                    enabled = active || canAfford,
                    accentColor = if (avatar.id == "initial") avatar.bgStart else avatar.ringColor,
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "shop_avatar_${avatar.id}"
                )
            }
        }
    }
}

/**
 * Glossy 2-column 3D Sticker storefront card with luminous rarity glow.
 */
@Composable
fun ShopStickerGridCard(
    sticker: StickerItem,
    price: Int,
    owned: Boolean,
    coins: Int,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canAfford = coins >= price
    val preview = if (LocalInspectionMode.current && sticker.drawableRes != null) {
        painterResource(sticker.drawableRes)
    } else null
    val rarityColor = when (sticker.rarity.uppercase()) {
        "LEGENDARY" -> MarigoldSecondary
        "EPIC" -> AccentViolet
        "RARE" -> MaterialTheme.colorScheme.primary
        else -> EmeraldTertiary
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.8.dp, if (owned) EmeraldTertiary else rarityColor.copy(alpha = 0.55f)),
        shadowElevation = if (sticker.rarity.uppercase() == "LEGENDARY") 5.dp else 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(sticker.container, rarityColor.copy(alpha = 0.18f))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.72f), Color.Transparent)
                        ),
                        radius = size.minDimension * 0.5f
                    )
                }
                Surface(
                    modifier = Modifier
                        .size(82.dp)
                        .align(Alignment.Center),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, rarityColor.copy(alpha = 0.35f)),
                    shadowElevation = 5.dp
                ) {
                    if (sticker.drawableRes != null) {
                        AsyncImage(
                            model = sticker.drawableRes,
                            contentDescription = sticker.title,
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                sticker.fallbackIcon,
                                contentDescription = sticker.title,
                                tint = sticker.accent,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }
                StoreRibbonBadge(
                    label = if (owned) "COLLECTED" else sticker.rarity.uppercase(),
                    bgColor = if (owned) EmeraldTertiary else rarityColor,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = sticker.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = sticker.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                BeveledShopButton(
                    isEquipped = owned,
                    text = if (owned) "OWNED" else null,
                    costCoins = if (!owned) price else null,
                    enabled = !owned && canAfford,
                    accentColor = rarityColor,
                    onClick = onBuy,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "buy_sticker_${sticker.id}"
                )
            }
        }
    }
}
