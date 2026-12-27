package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.data.ExtraSettingsState
import com.example.ui.theme.*
import com.example.util.AppUpdateHelper
import com.example.util.UpdateChannel
import com.example.util.UpdateCheckResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------- 1. Futuristic Update Hub & What's New Dialog ----------

@Composable
fun UpdatesHubDialog(
    extraSettings: ExtraSettingsState,
    updateState: UpdateCheckResult,
    onToggleAutoCheck: (Boolean) -> Unit,
    onSelectChannel: (UpdateChannel) -> Unit,
    onSaveRepoSlug: (String) -> Unit,
    onCheckNow: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val context = LocalContext.current
    var repoDraft by remember(extraSettings.updateRepoSlug) { mutableStateOf(extraSettings.updateRepoSlug) }
    var showFeedConfig by remember { mutableStateOf(false) }

    val pulseScale = if (LocalAnimationsEnabled.current && updateState is UpdateCheckResult.Checking) {
        val inf = rememberInfiniteTransition(label = "radarPulse")
        inf.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
            label = "radarScale"
        ).value
    } else 1f

    val lastCheckedLabel = remember(extraSettings.lastUpdateCheckMs) {
        if (extraSettings.lastUpdateCheckMs <= 0L) "Not checked yet"
        else "Last checked ${SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(extraSettings.lastUpdateCheckMs))}"
    }

    Dialog(
        onDismissRequest = onDismiss,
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
            ) {
                ModalSheetHeader(
                    title = "Updates & What's New",
                    subtitle = AppUpdateHelper.currentVersionLabel(),
                    onClose = onDismiss,
                    testTag = "updates_close_button"
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Futuristic Update Status Radar Card
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.primary,
                            border = BorderStroke(1.6.dp, GoldTrim),
                            shadowElevation = 4.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, AccentViolet))
                                    )
                                    .padding(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .graphicsLayer {
                                                scaleX = pulseScale
                                                scaleY = pulseScale
                                            },
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.2f),
                                        border = BorderStroke(2.dp, MarigoldBright)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = when (updateState) {
                                                    is UpdateCheckResult.UpdateAvailable -> Icons.Rounded.SystemUpdate
                                                    is UpdateCheckResult.Error -> Icons.Rounded.CloudOff
                                                    else -> Icons.Rounded.RocketLaunch
                                                },
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = when (updateState) {
                                            is UpdateCheckResult.Checking -> "Scanning Release Feed..."
                                            is UpdateCheckResult.UpdateAvailable -> "New Update ${updateState.latestVersion}!"
                                            is UpdateCheckResult.UpToDate -> "You're Up to Date"
                                            is UpdateCheckResult.Error -> "Check Paused"
                                            UpdateCheckResult.Idle -> "Smart Update Hub"
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )

                                    Text(
                                        text = when (updateState) {
                                            is UpdateCheckResult.Checking -> "Checking ${extraSettings.updateChannel.label} releases securely over HTTPS..."
                                            is UpdateCheckResult.UpdateAvailable -> updateState.releaseNotes.take(180)
                                            is UpdateCheckResult.UpToDate -> updateState.message
                                            is UpdateCheckResult.Error -> updateState.message
                                            UpdateCheckResult.Idle -> "$lastCheckedLabel • Channel: ${extraSettings.updateChannel.label}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        textAlign = TextAlign.Center
                                    )

                                    if (updateState is UpdateCheckResult.UpdateAvailable) {
                                        Button(
                                            onClick = { AppUpdateHelper.openSafeUpdatePage(context, updateState.downloadUrl) },
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MarigoldBright,
                                                contentColor = InkOnLight
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("download_update_button")
                                        ) {
                                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Download ${updateState.latestVersion} Safely", fontWeight = FontWeight.ExtraBold)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = onCheckNow,
                                            enabled = updateState !is UpdateCheckResult.Checking,
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color.White,
                                                contentColor = MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("updates_check_now_button")
                                        ) {
                                            if (updateState is UpdateCheckResult.Checking) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            } else {
                                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Check Now", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { AppUpdateHelper.openPlayStoreListing(context) },
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.7f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Shop, contentDescription = null, modifier = Modifier.size(17.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Store", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Update preferences card
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.3.dp, GoldTrimSoft)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleAutoCheck(!extraSettings.autoCheckUpdates) },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Autorenew, contentDescription = null, tint = EmeraldTertiary)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Auto-Check for Updates", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("Silently checks once daily when online", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(
                                        checked = extraSettings.autoCheckUpdates,
                                        onCheckedChange = onToggleAutoCheck,
                                        modifier = Modifier.testTag("updates_auto_check_switch")
                                    )
                                }

                                HorizontalDivider(color = GoldTrimSoft.copy(alpha = 0.6f))

                                Text("Release Channel", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    UpdateChannel.entries.forEach { ch ->
                                        val selected = extraSettings.updateChannel == ch
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onSelectChannel(ch) }
                                                .testTag("update_channel_${ch.name.lowercase()}"),
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                            border = BorderStroke(1.3.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(ch.label, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                                Text(ch.tagline, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = GoldTrimSoft.copy(alpha = 0.6f))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { showFeedConfig = !showFeedConfig }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("GitHub Release Feed (Optional)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = extraSettings.updateRepoSlug.ifBlank { "Tap to connect owner/repo for live APK release alerts" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = if (showFeedConfig) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null
                                    )
                                }

                                if (showFeedConfig) {
                                    OutlinedTextField(
                                        value = repoDraft,
                                        onValueChange = { repoDraft = it },
                                        label = { Text("GitHub repo (owner/repo)") },
                                        placeholder = { Text("e.g. PraiseTechZW/WordVerse") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("updates_repo_input")
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onSaveRepoSlug(repoDraft) },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Save Feed")
                                        }
                                        TextButton(
                                            onClick = {
                                                repoDraft = ""
                                                onSaveRepoSlug("")
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Clear")
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldContainer.copy(alpha = 0.65f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldTertiary, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "Safe Updates: WordVerse opens official verified HTTPS release pages or the Play Store — never unsafe hidden downloads.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnEmeraldContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // What's New Changelog Timeline
                    item {
                        Text("What's New Timeline", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    }

                    items(AppUpdateHelper.bundledChangelog, key = { it.version }) { entry ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, GoldTrimSoft)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "v${entry.version}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MarigoldContainer
                                        ) {
                                            Text(
                                                text = entry.tag,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MarigoldSecondary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = entry.date,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                entry.highlights.forEach { bullet ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("•", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = bullet,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

// ---------- 2. Rate WordVerse Dialog ----------

@Composable
fun RateAppDialog(
    initialStars: Int,
    onSubmitRating: (Int) -> Unit,
    onOpenFeedback: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedStars by remember { mutableIntStateOf(if (initialStars > 0) initialStars else 5) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Rounded.Star,
                contentDescription = null,
                tint = MarigoldBright,
                modifier = Modifier.size(36.dp)
            )
        },
        title = { Text("Rate WordVerse", fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "How much are you enjoying the 90 word games?",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (star in 1..5) {
                        IconButton(
                            onClick = { selectedStars = star },
                            modifier = Modifier.testTag("rate_star_$star")
                        ) {
                            Icon(
                                imageVector = if (star <= selectedStars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "$star stars",
                                tint = if (star <= selectedStars) MarigoldBright else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
                Text(
                    text = when (selectedStars) {
                        5 -> "Amazing! Thanks for the love!"
                        4 -> "Awesome! Glad you're enjoying it."
                        3 -> "Pretty good — tell us how to make it great!"
                        else -> "Sorry it fell short. Send feedback so Praise can improve it!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmitRating(selectedStars)
                    onDismiss()
                    if (selectedStars >= 4) {
                        AppUpdateHelper.openPlayStoreListing(context)
                    } else {
                        onOpenFeedback(selectedStars)
                    }
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("rate_submit_button")
            ) {
                Text(if (selectedStars >= 4) "Rate on Store" else "Send Feedback")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Later") }
        }
    )
}

// ---------- 3. Send Feedback / Bug Report Dialog ----------

@Composable
fun FeedbackDialog(
    playerName: String,
    gamesPlayed: Int,
    initialStars: Int = 5,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val categories = listOf("Idea", "Bug", "Word Error", "Praise")
    var category by remember { mutableStateOf("Idea") }
    var message by remember { mutableStateOf("") }
    var includeDiagnostics by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .widthIn(max = 440.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, GoldTrim),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Send Feedback", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close feedback")
                    }
                }
                Text(
                    text = "Share ideas, report a tricky bug, or suggest new word categories directly to Praise Masunga.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 11.sp, maxLines = 1) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it.take(800) },
                    label = { Text("Your message") },
                    placeholder = { Text("Tell us what you liked or what should be fixed...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("feedback_message_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { includeDiagnostics = !includeDiagnostics },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = includeDiagnostics,
                        onCheckedChange = { includeDiagnostics = it }
                    )
                    Text(
                        text = "Include app version & Android info (no personal data)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val body = buildFeedbackBody(category, message, initialStars, playerName, gamesPlayed, includeDiagnostics)
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("WordVerse Feedback", body))
                            Toast.makeText(context, "Feedback copied! Email: ${DeveloperInfo.EMAIL}", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy")
                    }
                    Button(
                        onClick = {
                            val body = buildFeedbackBody(category, message, initialStars, playerName, gamesPlayed, includeDiagnostics)
                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:${DeveloperInfo.EMAIL}")
                                putExtra(Intent.EXTRA_EMAIL, arrayOf(DeveloperInfo.EMAIL))
                                putExtra(Intent.EXTRA_SUBJECT, "WordVerse [$category] Feedback")
                                putExtra(Intent.EXTRA_TEXT, body)
                            }
                            try {
                                context.startActivity(Intent.createChooser(emailIntent, "Send feedback via Gmail"))
                                onDismiss()
                            } catch (_: Exception) {
                                Toast.makeText(context, "No email app found — copied feedback instead.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = message.isNotBlank(),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("feedback_send_button")
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_gmail),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send via Gmail", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun buildFeedbackBody(
    category: String,
    message: String,
    stars: Int,
    playerName: String,
    gamesPlayed: Int,
    includeDiagnostics: Boolean
): String = buildString {
    appendLine("Hi Praise Masunga,")
    appendLine()
    appendLine("Category: $category")
    appendLine("Rating: $stars / 5")
    appendLine()
    appendLine(message.trim())
    if (includeDiagnostics) {
        appendLine()
        appendLine("---")
        appendLine("App: WordVerse v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
        appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
        appendLine("Player: $playerName • Games played: $gamesPlayed")
    }
}

// ---------- 4. Privacy Policy Dialog ----------

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    SimpleLegalDialog(
        title = "Privacy Policy",
        subtitle = "Effective Dec 2026 • Zero Ad Tracking",
        icon = Icons.Rounded.PrivacyTip,
        accent = EmeraldTertiary,
        sections = listOf(
            "Offline-First Storage" to "Your game progress, coins, stars, stickers, and preferences are saved locally on your device using Android Room & SharedPreferences. You can play offline as a Guest anytime.",
            "Optional Google Sign-In & Sync" to "Only when you choose Sign in with Google, WordVerse stores your display name, total points, streak, badges, and leaderboard ranking in Firebase Cloud Firestore so you can sync across devices.",
            "AI Smart Hints" to "When signed in and tapping an AI Hint or playing AI Word Master, only the active puzzle context is sent to Gemini via Firebase AI Logic to generate clues. No personal files or contacts are accessed.",
            "Notifications" to "Daily Streak Reminders are strictly opt-in and scheduled locally on your device. You can disable them anytime in Settings.",
            "No Third-Party Ad Tracking" to "WordVerse does not sell your data or embed invasive ad trackers. You can export your progress summary or reset all local progress anytime inside Settings.",
            "Contact" to "Questions about privacy? Reach developer ${DeveloperInfo.NAME} (${DeveloperInfo.BRAND}) at ${DeveloperInfo.EMAIL}."
        ),
        onDismiss = onDismiss
    )
}

// ---------- 5. Terms & Open Source Licenses Dialog ----------

@Composable
fun TermsAndLicensesDialog(onDismiss: () -> Unit) {
    SimpleLegalDialog(
        title = "Terms & Licenses",
        subtitle = "WordVerse v${BuildConfig.VERSION_NAME}",
        icon = Icons.Rounded.Gavel,
        accent = MaterialTheme.colorScheme.primary,
        sections = listOf(
            "Fair Play & Enjoyment" to "WordVerse is designed for fun, learning, and friendly competition. Please avoid modifying scores, automating inputs, or tampering with device clocks to manipulate global leaderboards.",
            "Virtual Coins & Boosters" to "Coins, Smart Hints, Time Boosts, Streak Freezes, and 3D Stickers are virtual in-game items earned by playing and have no real-world monetary value.",
            "Updates" to "Optional app updates are provided via official verified HTTPS release links or the Google Play Store. You always control when to update.",
            "Open Source Credits" to "Built with Kotlin, Jetpack Compose, Material Design 3, AndroidX Room, Coil, Coroutines, Firebase (Auth, Firestore, App Check, AI Logic), and bundled Google Fonts (Fraunces, Plus Jakarta Sans, JetBrains Mono).",
            "Publisher" to "Created & maintained by ${DeveloperInfo.NAME} (${DeveloperInfo.BRAND}) — ${DeveloperInfo.EMAIL}."
        ),
        onDismiss = onDismiss
    )
}

// ---------- 6. Fair Play & Anti-Cheat Shield Dialog ----------

@Composable
fun FairPlayInfoDialog(onDismiss: () -> Unit) {
    SimpleLegalDialog(
        title = "Fair Play & Anti-Cheat Shield",
        subtitle = "Active • Friendly Protection",
        icon = Icons.Rounded.Shield,
        accent = AccentViolet,
        sections = listOf(
            "Score Integrity Checks" to "Each game mode uses generous, realistic score bounds before saving to the leaderboard so accidental glitches or tampered values never ruin rankings for honest players.",
            "Duplicate Reward Guard" to "Rapid accidental double-taps when finishing a stage are safely ignored so coins, stars, and XP stay accurately counted.",
            "Clock Tamper Protection" to "Daily Gifts and Streak Freezes use monotonic calendar tracking so moving the device clock backward cannot spam free rewards.",
            "Honest & Friendly" to "WordVerse never locks out or punishes genuine players. If a glitch ever triggers a check, rewards are simply adjusted smoothly with a helpful message."
        ),
        onDismiss = onDismiss
    )
}

@Composable
private fun SimpleLegalDialog(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    sections: List<Pair<String, String>>,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    Dialog(
        onDismissRequest = onDismiss,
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
            ) {
                ModalSheetHeader(title = title, subtitle = subtitle, onClose = onDismiss, testTag = "legal_close_button")
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = accent.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                                Text(subtitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
                            }
                        }
                    }
                    items(sections) { (heading, body) ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GoldTrimSoft)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(heading, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ModalSheetHeader(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(onClick = onClose, modifier = Modifier.testTag(testTag)) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, GoldTrimSoft),
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
