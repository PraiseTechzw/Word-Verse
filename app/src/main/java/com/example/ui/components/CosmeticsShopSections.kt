package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.games.AppThemeOption
import com.example.games.AvatarOption
import com.example.games.TileSkinOption
import com.example.ui.theme.*

@Composable
fun ThemeShopCard(
    theme: AppThemeOption,
    owned: Boolean,
    active: Boolean,
    coins: Int,
    onAction: () -> Unit
) {
    val canAfford = coins >= theme.costCoins || owned
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (active) 2.2.dp else 1.2.dp,
            color = if (active) theme.primaryLight else GoldTrimSoft
        ),
        shadowElevation = if (active) 4.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                theme.swatchColors.forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .border(2.dp, Color.White, CircleShape)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CosmeticActionButton(
                owned = owned,
                active = active,
                costCoins = theme.costCoins,
                enabled = active || canAfford,
                onClick = onAction,
                testTag = "shop_theme_${theme.id}"
            )
        }
    }
}

@Composable
fun TileSkinShopCard(
    skin: TileSkinOption,
    owned: Boolean,
    active: Boolean,
    coins: Int,
    onAction: () -> Unit
) {
    val canAfford = coins >= skin.costCoins || owned
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (active) 2.2.dp else 1.2.dp,
            color = if (active) skin.borderColor else GoldTrimSoft
        ),
        shadowElevation = if (active) 4.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Miniature 3D beveled tile preview ("W", "V")
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("W", "V").forEach { letter ->
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(skin.lipTint)
                            .padding(bottom = 2.5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (skin.shimmer) {
                                        Brush.linearGradient(
                                            listOf(
                                                skin.faceTint,
                                                Color.White.copy(alpha = if (skin.darkFace) 0.14f else 0.72f),
                                                skin.faceTint
                                            )
                                        )
                                    } else {
                                        Brush.linearGradient(listOf(skin.faceTint, skin.faceTint))
                                    }
                                )
                                .border(1.2.dp, skin.borderColor, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = if (skin.darkFace) Color.White else InkOnLight
                            )
                        }
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CosmeticActionButton(
                owned = owned,
                active = active,
                costCoins = skin.costCoins,
                enabled = active || canAfford,
                onClick = onAction,
                testTag = "shop_skin_${skin.id}"
            )
        }
    }
}

@Composable
fun AvatarShopCard(
    avatar: AvatarOption,
    owned: Boolean,
    active: Boolean,
    coins: Int,
    onAction: () -> Unit
) {
    val canAfford = coins >= avatar.costCoins || owned
    val preview = if (LocalInspectionMode.current && avatar.drawableRes != null) {
        painterResource(avatar.drawableRes)
    } else null

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (active) 2.2.dp else 1.2.dp,
            color = if (active) avatar.ringColor else GoldTrimSoft
        ),
        shadowElevation = if (active) 4.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(avatar.bgStart, avatar.bgEnd)))
                    .border(2.5.dp, avatar.ringColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (avatar.drawableRes != null) {
                    AsyncImage(
                        model = avatar.drawableRes,
                        contentDescription = avatar.name,
                        placeholder = preview,
                        error = preview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = avatar.name,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = avatar.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = avatar.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CosmeticActionButton(
                owned = owned,
                active = active,
                costCoins = avatar.costCoins,
                enabled = active || canAfford,
                onClick = onAction,
                testTag = "shop_avatar_${avatar.id}"
            )
        }
    }
}

@Composable
private fun CosmeticActionButton(
    owned: Boolean,
    active: Boolean,
    costCoins: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                active -> EmeraldTertiary
                owned -> MaterialTheme.colorScheme.primaryContainer
                enabled -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.surfaceVariant
            },
            contentColor = when {
                active -> Color.White
                owned -> MaterialTheme.colorScheme.onPrimaryContainer
                enabled -> Color.White
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 78.dp)
            .testTag(testTag)
    ) {
        when {
            active -> {
                Icon(Icons.Rounded.Check, contentDescription = "Active", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Used", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
            owned -> Text("Use", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            else -> {
                Icon(
                    Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    tint = if (enabled) MarigoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text("$costCoins", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }
    }
}
