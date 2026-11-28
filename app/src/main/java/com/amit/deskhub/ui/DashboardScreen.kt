package com.amit.deskhub.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit.deskhub.data.DeskHubRepository
import com.amit.deskhub.data.GeminiStats
import com.amit.deskhub.ui.components.AmitWordmark
import com.amit.deskhub.ui.theme.DeskHubPalette
import com.amit.deskhub.ui.theme.EveningDuskPalette
import com.amit.deskhub.ui.theme.StandByNightPalette
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DashboardScreen(
    repo: DeskHubRepository,
    onNightModeChanged: (Boolean) -> Unit
) {
    var nowTime by remember { mutableStateOf(LocalTime.now()) }
    var today by remember { mutableStateOf(LocalDate.now()) }
    var manualOverride by remember { mutableStateOf<Boolean?>(null) }
    var stats by remember { mutableStateOf(repo.loadLocalStats()) }
    var notes by remember { mutableStateOf(repo.loadNotes()) }
    var noteDraft by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Prevent auto-focus & keyboard popup on launch
    LaunchedEffect(Unit) {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    // 1-second clock ticker + auto StandBy Night at 10:00 PM (22:00 - 06:00)
    LaunchedEffect(Unit) {
        while (true) {
            nowTime = LocalTime.now()
            today = LocalDate.now()
            delay(1000L)
        }
    }

    // Poll tablet UsageStats + optional laptop companion every 10 seconds
    LaunchedEffect(Unit) {
        while (true) {
            stats = repo.fetchCombinedStats()
            delay(10_000L)
        }
    }

    val autoNight = nowTime.hour >= 22 || nowTime.hour < 6
    val isNight = manualOverride ?: autoNight
    val palette = if (isNight) StandByNightPalette else EveningDuskPalette

    LaunchedEffect(isNight) {
        onNightModeChanged(isNight)
    }

    val timeStr = remember(nowTime) {
        nowTime.format(DateTimeFormatter.ofPattern("h:mm", Locale.getDefault()))
    }
    val amPmStr = remember(nowTime) {
        nowTime.format(DateTimeFormatter.ofPattern("a", Locale.getDefault()))
    }
    val dateStr = remember(today) {
        today.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
            }
    ) {
        val isFullScreen = maxWidth >= 820.dp
        val isCompact = maxWidth < 520.dp

        // Ambient glowing orbs behind glass cards
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbPrimary, Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.1f),
                    radius = size.width * 0.35f
                ),
                radius = size.width * 0.35f,
                center = Offset(size.width * 0.12f, size.height * 0.1f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbSecondary, Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.88f),
                    radius = size.width * 0.35f
                ),
                radius = size.width * 0.35f,
                center = Offset(size.width * 0.85f, size.height * 0.88f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isCompact) 12.dp else 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // TOP HERO BAR: Clock + Date (Left) | AMIT Logo (Center) | Status Pills (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = timeStr,
                            fontSize = if (isCompact) 26.sp else 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = amPmStr,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    if (!isCompact) {
                        Text(
                            text = dateStr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier.weight(0.55f),
                    contentAlignment = Alignment.Center
                ) {
                    AmitWordmark(color = palette.textPrimary.copy(alpha = 0.9f))
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isFullScreen) {
                        StatusPill(
                            label = if (stats.isLaptopLive) "Laptop On" else "Laptop Off",
                            dotColor = if (stats.isLaptopLive) palette.statusBlue else palette.textSecondary,
                            palette = palette,
                            onClick = {}
                        )
                    }
                    GlassPillButton(
                        text = if (isNight) "StandBy Night" else "Auto • Dusk",
                        palette = palette,
                        onClick = {
                            manualOverride = if (manualOverride == null) !autoNight else null
                        }
                    )
                }
            }

            // ADAPTIVE BENTO GRID (3-Col in Full-Screen, 2-Col in Split-Screen)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isFullScreen) {
                    // LEFT COLUMN (Full-Screen Only): Fire TV Hub Card
                    FireTvHubCard(
                        palette = palette,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onOpenRemote = { repo.openFireTvRemote() }
                    )
                }

                // CENTER/LEFT COLUMN: Month Calendar + Gemini Tablet Usage
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MonthCalendarCard(
                        today = today,
                        palette = palette,
                        modifier = Modifier.fillMaxWidth()
                    )
                    GeminiStatsCard(
                        stats = stats,
                        palette = palette,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        onGrantPermission = { repo.openUsageAccessSettings() },
                        onOpenGemini = { repo.openGemini() }
                    )
                }

                // RIGHT COLUMN: Quick Apps Grid (with Fire TV) + Samsung Notes
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAppsCard(
                        palette = palette,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.05f),
                        onLaunch = { pkg, label, fallback ->
                            repo.launchApp(pkg, label, fallback)
                        }
                    )
                    SamsungNotesCard(
                        notes = notes,
                        noteDraft = noteDraft,
                        palette = palette,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.95f),
                        onDraftChange = { noteDraft = it },
                        onAddNote = {
                            val trimmed = noteDraft.trim()
                            if (trimmed.isNotEmpty()) {
                                val updated = listOf(trimmed) + notes
                                notes = updated
                                repo.saveNotes(updated)
                                noteDraft = ""
                            }
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                        },
                        onOpenSamsungNotes = { repo.openSamsungNotes() }
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassCard(
    palette: DeskHubPalette,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorder, RoundedCornerShape(22.dp))
            .padding(14.dp),
        content = content
    )
}

@Composable
private fun StatusPill(
    label: String,
    dotColor: Color,
    palette: DeskHubPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorder, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary
        )
    }
}

@Composable
private fun GlassPillButton(
    text: String,
    palette: DeskHubPalette,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(palette.pillSurface)
            .border(1.dp, palette.pillBorder, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
        )
    }
}

@Composable
private fun FireTvHubCard(
    palette: DeskHubPalette,
    modifier: Modifier = Modifier,
    onOpenRemote: () -> Unit
) {
    GlassCard(palette = palette, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Fire TV Stick",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
                Text(
                    text = "Vega OS • Official Remote",
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }
            GlassPillButton(text = "Open App", palette = palette, onClick = onOpenRemote)
        }

        Spacer(Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.CenterHorizontally)
                .clip(CircleShape)
                .background(palette.pillSurface)
                .border(1.dp, palette.glassBorder, CircleShape)
                .clickable(onClick = onOpenRemote),
            contentAlignment = Alignment.Center
        ) {
            Text("⌃", color = palette.textSecondary, fontSize = 18.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp))
            Text("⌄", color = palette.textSecondary, fontSize = 18.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
            Text("‹", color = palette.textSecondary, fontSize = 20.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp))
            Text("›", color = palette.textSecondary, fontSize = 20.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 14.dp))

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(palette.okButtonBg)
                    .clickable(onClick = onOpenRemote),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Remote",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.okButtonText
                )
            }
        }

        Spacer(Modifier.weight(1f))

        RemoteActionTile("Open Fire TV Remote", palette, Modifier.fillMaxWidth(), onOpenRemote)
    }
}

@Composable
private fun RemoteActionTile(
    label: String,
    palette: DeskHubPalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.pillSurface)
            .border(1.dp, palette.pillBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
        )
    }
}

@Composable
private fun MonthCalendarCard(
    today: LocalDate,
    palette: DeskHubPalette,
    modifier: Modifier = Modifier
) {
    val ym = remember(today) { YearMonth.from(today) }
    val monthTitle = remember(ym) {
        ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    }
    val firstDayOffset = remember(ym) { ym.atDay(1).dayOfWeek.value % 7 }
    val daysInMonth = remember(ym) { ym.lengthOfMonth() }
    val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
    val headers = listOf("S", "M", "T", "W", "T", "F", "S")

    GlassCard(palette = palette, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = monthTitle.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "Today • ${today.dayOfMonth}",
                fontSize = 11.sp,
                color = palette.textSecondary
            )
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            headers.forEach { h ->
                Text(
                    text = h,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
            }
        }

        Spacer(Modifier.height(3.dp))

        val rows = totalCells / 7
        for (r in 0 until rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 1.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c
                    val dayNum = idx - firstDayOffset + 1
                    val isValid = dayNum in 1..daysInMonth
                    val isToday = isValid && dayNum == today.dayOfMonth

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isValid) {
                            Box(
                                modifier = Modifier
                                    .size(21.dp)
                                    .clip(CircleShape)
                                    .background(if (isToday) palette.calendarHighlight else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNum.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isToday) palette.okButtonText else palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GeminiStatsCard(
    stats: GeminiStats,
    palette: DeskHubPalette,
    modifier: Modifier = Modifier,
    onGrantPermission: () -> Unit,
    onOpenGemini: () -> Unit
) {
    GlassCard(palette = palette, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Gemini & Antigravity",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stats.statusLabel,
                    fontSize = 11.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!stats.hasUsagePermission) {
                GlassPillButton(text = "Enable", palette = palette, onClick = onGrantPermission)
            } else {
                GlassPillButton(
                    text = if (stats.isLaptopLive) "Live" else "Tab",
                    palette = palette,
                    onClick = onOpenGemini
                )
            }
        }

        Spacer(Modifier.weight(1f))

        val ringRatio = if (stats.hasUsagePermission) {
            (stats.tabMinutesToday / 60f).coerceIn(0.05f, 1f)
        } else {
            0.05f
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 6.dp.toPx()
                    val pad = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = palette.pillSurface,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = palette.accent,
                        startAngle = -90f,
                        sweepAngle = 360f * ringRatio,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (stats.hasUsagePermission) "${stats.tabMinutesToday}m" else "--",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Today",
                        fontSize = 10.sp,
                        color = palette.textSecondary
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tab Time", fontSize = 12.sp, color = palette.textSecondary)
                    Text(
                        text = if (stats.hasUsagePermission) "${stats.tabMinutesToday} min" else "Locked",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Opens Today", fontSize = 12.sp, color = palette.textSecondary)
                    Text(
                        text = if (stats.hasUsagePermission) "${stats.tabOpensToday}x" else "--",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                }
                if (stats.isLaptopLive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Laptop", fontSize = 12.sp, color = palette.textSecondary)
                        Text(
                            text = "${stats.requestsToday} req • ${stats.tokensDisplay}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        RemoteActionTile(
            label = "Open Gemini",
            palette = palette,
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenGemini
        )
    }
}

private data class QuickAppItem(
    val title: String,
    val badge: String,
    val badgeColor: Color,
    val packageName: String,
    val fallbackUrl: String? = null
)

@Composable
private fun QuickAppsCard(
    palette: DeskHubPalette,
    modifier: Modifier = Modifier,
    onLaunch: (String, String, String?) -> Unit
) {
    val apps = remember {
        listOf(
            QuickAppItem("JioTV+", "Jio+", Color(0xFF2563EB), "com.jio.jioplay.tv"),
            QuickAppItem("YouTube", "▶", Color(0xFFFF0000), "com.google.android.youtube", "https://www.youtube.com"),
            QuickAppItem("Prime", "prime", Color(0xFF00A8E1), "com.amazon.avod.thirdpartyclient", "https://www.primevideo.com"),
            QuickAppItem("Hotstar", "✦", Color(0xFF1D4ED8), "in.startv.hotstar", "https://www.hotstar.com"),
            QuickAppItem("Airtel Xstream", "X", Color(0xFFE40000), "tv.accedo.airtel.wynk", "https://www.airtelxstream.in"),
            QuickAppItem("Fire TV", "tv", Color(0xFFEA580C), "com.amazon.storm.lightning.client.aosp")
        )
    }

    GlassCard(palette = palette, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Apps",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary
            )
            Text(
                text = "Tab Apps",
                fontSize = 11.sp,
                color = palette.textSecondary
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            apps.chunked(2).forEach { rowApps ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowApps.forEach { app ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(15.dp))
                                .background(palette.pillSurface)
                                .border(1.dp, palette.pillBorder, RoundedCornerShape(15.dp))
                                .clickable { onLaunch(app.packageName, app.title, app.fallbackUrl) }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (palette.isNight) palette.accentSoft else app.badgeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.badge,
                                    fontSize = if (app.badge.length > 2) 8.sp else 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (palette.isNight) palette.textPrimary else Color.White
                                )
                            }
                            Text(
                                text = app.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SamsungNotesCard(
    notes: List<String>,
    noteDraft: String,
    palette: DeskHubPalette,
    modifier: Modifier = Modifier,
    onDraftChange: (String) -> Unit,
    onAddNote: () -> Unit,
    onOpenSamsungNotes: () -> Unit
) {
    GlassCard(palette = palette, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Samsung Notes",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary
            )
            GlassPillButton(text = "Open App", palette = palette, onClick = onOpenSamsungNotes)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.pillSurface)
                    .border(1.dp, palette.pillBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                if (noteDraft.isEmpty()) {
                    Text(
                        text = "Jot a quick note...",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
                BasicTextField(
                    value = noteDraft,
                    onValueChange = onDraftChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onAddNote() }),
                    textStyle = TextStyle(
                        color = palette.textPrimary,
                        fontSize = 12.sp
                    ),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.pillSurface)
                    .border(1.dp, palette.pillBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onAddNote),
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(notes.take(4)) { note ->
                Text(
                    text = "• $note",
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
