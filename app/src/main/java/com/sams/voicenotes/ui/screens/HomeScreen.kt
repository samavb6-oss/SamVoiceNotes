package com.sams.voicenotes.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val Midnight = Color(0xFF080D1C)
private val DeepNavy = Color(0xFF101B39)
private val ElectricBlue = Color(0xFF356BFF)
private val Violet = Color(0xFF8757FF)

@Composable
fun HomeScreen(
    onRecordClick: () -> Unit = {},
    onTranscribeClick: () -> Unit = {},
    onSummarizeClick: () -> Unit = {},
    onSessionClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Midnight, DeepNavy, Midnight)))
    ) {
        DecorativeBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 112.dp)
        ) {
            Spacer(modifier = Modifier.height(30.dp))
            DashboardHeader()
            Spacer(modifier = Modifier.height(34.dp))
            RecordingCenterpiece(onRecordClick)
            Spacer(modifier = Modifier.height(42.dp))
            QuickActions(onRecordClick, onTranscribeClick, onSummarizeClick)
            Spacer(modifier = Modifier.height(40.dp))
            RecentSessions(onSessionClick)
            Spacer(modifier = Modifier.height(30.dp))
        }
        FloatingNavigation(
            modifier = Modifier.align(Alignment.BottomCenter),
            onSettingsClick = onSettingsClick
        )
    }
}

@Composable
private fun DecorativeBackdrop() {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 100.dp, y = (-74).dp)
                .size(250.dp)
                .background(ElectricBlue.copy(alpha = 0.12f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-158).dp, y = 86.dp)
                .size(280.dp)
                .background(Violet.copy(alpha = 0.10f), CircleShape)
        )
    }
}

@Composable
private fun DashboardHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Good Morning, Sam",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = "Tuesday, July 28",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.62f)
            )
        }
        Surface(
            modifier = Modifier.size(52.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.12f),
            contentColor = Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.20f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("S", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun RecordingCenterpiece(onRecordClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(162.dp)
                .background(Brush.radialGradient(listOf(ElectricBlue.copy(alpha = 0.38f), Color.Transparent)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ElectricBlue, Violet)))
                    .clickable(onClick = onRecordClick),
                contentAlignment = Alignment.Center
            ) {
                MicGlyph(size = 46.dp, color = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Start Recording",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Capture meetings, ideas and conversations.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.66f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun QuickActions(
    onRecordClick: () -> Unit,
    onTranscribeClick: () -> Unit,
    onSummarizeClick: () -> Unit
) {
    SectionHeader("Quick Actions")
    Spacer(modifier = Modifier.height(16.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ActionCard(Modifier.weight(1f), "mic", "Record", ElectricBlue, onRecordClick)
        ActionCard(Modifier.weight(1f), "wave", "Transcribe", Color(0xFF20B8A3), onTranscribeClick)
        ActionCard(Modifier.weight(1f), "sparkle", "Summarize", Violet, onSummarizeClick)
    }
}

@Composable
private fun ActionCard(
    modifier: Modifier,
    icon: String,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(142.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.085f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(15.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier.size(50.dp),
                shape = RoundedCornerShape(18.dp),
                color = accent.copy(alpha = 0.22f),
                contentColor = accent
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Glyph(icon, 25.dp, accent)
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentSessions(onSessionClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionHeader("Recent Sessions")
        Text(
            text = "View all",
            modifier = Modifier.clickable { },
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF9FB9FF),
            fontWeight = FontWeight.SemiBold
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
    SessionCard("Weekly planning", "18 min", "Today, 10:42 AM", "Transcribed", ElectricBlue, onSessionClick)
    Spacer(modifier = Modifier.height(13.dp))
    SessionCard("Product ideas", "06 min", "Yesterday, 8:16 AM", "Ready", Color(0xFF20B8A3), onSessionClick)
    Spacer(modifier = Modifier.height(13.dp))
    SessionCard("Client meeting", "25 min", "Jul 24, 3:30 PM", "Summarized", Violet, onSessionClick)
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = Color.White
    )
}

@Composable
private fun SessionCard(
    title: String,
    duration: String,
    date: String,
    status: String,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.085f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(19.dp),
                color = accent.copy(alpha = 0.22f),
                contentColor = accent
            ) {
                Box(contentAlignment = Alignment.Center) { Glyph("wave", 26.dp, accent) }
            }
            Spacer(modifier = Modifier.width(15.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "$date  ·  $duration",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.60f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                StatusChip(status, accent)
            }
        }
    }
}

@Composable
private fun StatusChip(label: String, color: Color) {
    Surface(
        shape = CircleShape,
        color = color.copy(alpha = 0.20f),
        contentColor = color
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun FloatingNavigation(
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .padding(horizontal = 24.dp, vertical = 18.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF192342),
        contentColor = Color.White,
        shadowElevation = 16.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NavigationItem("home", "Home", true)
            NavigationItem("notes", "Notes", false)
            NavigationItem("search", "Search", false)
            NavigationItem("settings", "Settings", false, onSettingsClick)
        }
    }
}

@Composable
private fun NavigationItem(
    icon: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit = {}
) {
    val background = animateColorAsState(
        targetValue = if (selected) ElectricBlue else Color.Transparent,
        label = "navigation background"
    )
    val content = animateColorAsState(
        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.58f),
        label = "navigation content"
    )
    val width = animateDpAsState(
        targetValue = if (selected) 50.dp else 40.dp,
        label = "navigation indicator width"
    )
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .width(width.value)
                .height(38.dp),
            shape = RoundedCornerShape(16.dp),
            color = background.value,
            contentColor = content.value
        ) {
            Box(contentAlignment = Alignment.Center) { Glyph(icon, 23.dp, content.value) }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = content.value
        )
    }
}

@Composable
private fun MicGlyph(size: Dp, color: Color) = Glyph("mic", size, color)

@Composable
private fun Glyph(name: String, size: Dp, color: Color) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = 2.3.dp.toPx()
        val w = this.size.width
        val h = this.size.height
        when (name) {
            "mic" -> {
                drawRoundRect(color, Offset(w * .35f, h * .10f), Size(w * .30f, h * .48f), CornerRadius(w * .15f))
                drawArc(color, 0f, 180f, false, Offset(w * .23f, h * .30f), Size(w * .54f, h * .45f), style = Stroke(stroke))
                drawLine(color, Offset(w * .50f, h * .75f), Offset(w * .50f, h * .92f), stroke)
                drawLine(color, Offset(w * .34f, h * .92f), Offset(w * .66f, h * .92f), stroke)
            }
            "wave" -> listOf(.22f to .42f, .43f to .72f, .64f to .52f).forEach { (x, bar) ->
                drawRoundRect(color, Offset(w * x, h * (1 - bar) / 2), Size(w * .13f, h * bar), CornerRadius(w))
            }
            "sparkle" -> {
                val path = Path().apply {
                    moveTo(w * .50f, h * .06f); lineTo(w * .62f, h * .38f); lineTo(w * .94f, h * .50f)
                    lineTo(w * .62f, h * .62f); lineTo(w * .50f, h * .94f); lineTo(w * .38f, h * .62f)
                    lineTo(w * .06f, h * .50f); lineTo(w * .38f, h * .38f); close()
                }
                drawPath(path, color)
            }
            "home" -> {
                val path = Path().apply {
                    moveTo(w * .12f, h * .47f); lineTo(w * .50f, h * .14f); lineTo(w * .88f, h * .47f)
                    lineTo(w * .80f, h * .47f); lineTo(w * .80f, h * .86f); lineTo(w * .20f, h * .86f); lineTo(w * .20f, h * .47f); close()
                }
                drawPath(path, color, style = Stroke(stroke))
            }
            "notes" -> {
                drawRoundRect(color, Offset(w * .18f, h * .10f), Size(w * .64f, h * .80f), CornerRadius(w * .10f), style = Stroke(stroke))
                drawLine(color, Offset(w * .32f, h * .38f), Offset(w * .68f, h * .38f), stroke)
                drawLine(color, Offset(w * .32f, h * .58f), Offset(w * .68f, h * .58f), stroke)
            }
            "search" -> {
                drawCircle(color, w * .26f, Offset(w * .42f, h * .42f), style = Stroke(stroke))
                drawLine(color, Offset(w * .61f, h * .61f), Offset(w * .85f, h * .85f), stroke)
            }
            "settings" -> {
                drawCircle(color, w * .14f, Offset(w * .50f, h * .50f), style = Stroke(stroke))
                drawCircle(color, w * .34f, Offset(w * .50f, h * .50f), style = Stroke(stroke))
                drawLine(color, Offset(w * .50f, h * .06f), Offset(w * .50f, h * .22f), stroke)
                drawLine(color, Offset(w * .50f, h * .78f), Offset(w * .50f, h * .94f), stroke)
                drawLine(color, Offset(w * .06f, h * .50f), Offset(w * .22f, h * .50f), stroke)
                drawLine(color, Offset(w * .78f, h * .50f), Offset(w * .94f, h * .50f), stroke)
            }
        }
    }
}
