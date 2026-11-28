package com.amit.deskhub.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
    var stats by remember { mutableStateOf(repo.loadCachedStats()) }
    var notes by remember { mutableStateOf(repo.loadNotes()) }
    var noteDraft by remember { mutableStateOf("") }

    // 1-second clock ticker + auto StandBy Night at 10:00 PM (22:00 - 06:00)
    LaunchedEffect(Unit) {
        while (true) {
            nowTime = LocalTime.now()
            today = LocalDate.now()
            delay(1000L)
        }
    }

    // Poll optional laptop companion every 15 seconds
    LaunchedEffect(Unit) {
        while (true) {
            stats = repo.fetchLaptopStats()
            delay(15_000L)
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
        today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
            )
    ) {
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
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // TOP HERO BAR: Clock + Date (Left) | AMIT Logo (Center) | Status Pills (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = timeStr,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = amPmStr,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Text(
                        text = dateStr,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                Box(
                    modifier = Modifier.weight(0.6f),
                    contentAlignment = Alignment.Center
                ) {
                    AmitWordmark(color = palette.textPrimary.copy(alpha = 0.9f))
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = "Fire TV",
                        dotColor = palette.statusGreen,
                        palette = palette,
                        onClick = { repo.openFireTvRemote() }
                    )
                    StatusPill(
                        label = if (stats.isLaptopLive) "Laptop On" else "Laptop Off",
                        dotColor = if (stats.isLaptopLive) palette.statusBlue else palette.textSecondary,
                        palette = palette,
                        onClick = {}
                    )
                    GlassPillButton(
                        text = if (isNight) "StandBy Night" else "Auto • Dusk",
                        palette = palette,
                        onClick = {
                            manualOverride = if (manualOverride == null) !autoNight else null
                        }
                    )
                }
            }

            // MAIN 3-COLUMN BENTO GRID
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // LEFT COLUMN: Full-Height Fire TV Hub Card (Option A)
                FireTvHubCard(
                    palette = palette,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onOpenRemote = { repo.openFireTvRemote() },
                    onOpenSearch = {
                        repo.openFireTvRemote()
                    }
                )

                // CENTER COLUMN: Month Calendar + Gemini & Antigravity Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        onOpenGemini = { repo.openGemini() }
                    )
                }

                // RIGHT COLUMN: Quick Apps Grid + Samsung Notes
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    QuickAppsCard(
                        palette = palette,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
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
                            .weight(0.9f),
                        onDraftChange = { noteDraft = it },
                        onAddNote = {
                            val trimmed = noteDraft.trim()
                            if (trimmed.isNotEmpty()) {
                                val updated = listOf(trimmed) + notes
                                notes = updated
                                repo.saveNotes(updated)
                                noteDraft = ""
                            }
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
            .clip(RoundedCornerShape(24.dp))
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorder, RoundedCornerShape(24.dp))
            .padding(16.dp),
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
            .padding(horizontal = 12.dp, vertical = 6.dp),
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
            fontSize = 12.sp,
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
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
        )
    }
}

@Composable
private fun FireTvHubCard(
    palette: DeskHubPalette,
    modifier: Modifier = Modifier,
    onOpenRemote: () -> Unit,
    onOpenSearch: () -> Unit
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
                    fontSize = 15.sp,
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

        // Apple TV-style Touch Ring launching the official Fire TV Remote
        Box(
            modifier = Modifier
                .size(164.dp)
                .align(Alignment.CenterHorizontally)
                .clip(CircleShape)
                .background(palette.pillSurface)
                .border(1.dp, palette.glassBorder, CircleShape)
                .clickable(onClick = onOpenRemote),
            contentAlignment = Alignment.Center
        ) {
            Text("⌃", color = palette.textSecondary, fontSize = 18.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp))
            Text("⌄", color = palette.textSecondary, fontSize = 18.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp))
            Text("‹", color = palette.textSecondary, fontSize = 20.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 16.dp))
            Text("›", color = palette.textSecondary, fontSize = 20.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp))

            Box(
                modifier = Modifier
                    .size(62.dp)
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

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RemoteActionTile("Open Remote", palette, Modifier.weight(1f), onOpenRemote)
                RemoteActionTile("TV Search", palette, Modifier.weight(1f), onOpenSearch)
            }
            Text(
                text = "Tip: Use Samsung Split-Screen to keep Fire TV Remote open beside AMIT DeskHub.",
                fontSize = 11.sp,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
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
            .padding(vertical = 10.dp),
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
    val firstDayOffset = remember(ym) { ym.atDay(1).dayOfWeek.value % 7 } // Sun=0..Sat=6
    val daysInMonth = remember(ym) { ym.lengthOfMonth() }
    val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
    val headers = listOf("S", "M", "T", "W", "T", "F", "S")

    GlassCard(palette = palette, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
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

        Spacer(Modifier.height(4.dp))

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
                                    .size(22.dp)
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
    onOpenGemini: () -> Unit
) {
    GlassCard(palette = palette, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Gemini & Antigravity",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
                Text(
                    text = stats.statusLabel,
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }
            GlassPillButton(
                text = if (stats.isLaptopLive) "Live" else "Cached",
                palette = palette,
                onClick = onOpenGemini
            )
        }

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Activity Ring
            Box(
                modifier = Modifier.size(74.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 7.dp.toPx()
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
                        sweepAngle = 360f * (stats.quotaPercent / 100f),
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${stats.quotaPercent}%",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Quota",
                        fontSize = 10.sp,
                        color = palette.textSecondary
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Requests", fontSize = 12.sp, color = palette.textSecondary)
                    Text("${stats.requestsToday}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tokens", fontSize = 12.sp, color = palette.textSecondary)
                    Text(stats.tokensDisplay, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                }
                // Mini Sparkline
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                ) {
                    val pts = listOf(0.8f, 0.65f, 0.72f, 0.4f, 0.48f, 0.2f, 0.3f, 0.12f)
                    val p = Path()
                    pts.forEachIndexed { i, v ->
                        val x = size.width * (i.toFloat() / (pts.size - 1))
                        val y = size.height * v
                        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                    }
                    drawPath(
                        path = p,
                        color = palette.accent,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        RemoteActionTile(
            label = "Open Gemini Workspace",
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
            QuickAppItem("Search", "⌕", Color(0xFF475569), "com.amazon.storm.lightning.client.aosp")
        )
    }

    GlassCard(palette = palette, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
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
                text = "Instant",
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
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.pillSurface)
                                .border(1.dp, palette.pillBorder, RoundedCornerShape(16.dp))
                                .clickable { onLaunch(app.packageName, app.title, app.fallbackUrl) }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (palette.isNight) palette.accentSoft else app.badgeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.badge,
                                    fontSize = if (app.badge.length > 2) 9.sp else 13.sp,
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
                    .padding(horizontal = 12.dp, vertical = 8.dp)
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
                    .size(34.dp)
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
