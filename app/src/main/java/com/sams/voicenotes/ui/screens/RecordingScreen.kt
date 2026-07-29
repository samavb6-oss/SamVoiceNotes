package com.sams.voicenotes.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.sams.voicenotes.ui.recording.RecordingStatus
import com.sams.voicenotes.ui.recording.RecordingViewModel

@Composable
fun RecordingScreen(viewModel: RecordingViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val requestMicrophonePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startRecording()
    }
    val startRecording = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            viewModel.startRecording()
        } else {
            requestMicrophonePermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF080D1C), Color(0xFF101B39), Color(0xFF080D1C))))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onBack),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.10f),
                    contentColor = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("‹", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = if (state.status == RecordingStatus.Paused) "Recording paused" else "Recording",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White.copy(alpha = 0.72f),
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = formatDuration(state.elapsedMillis),
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(30.dp))
            Surface(
                modifier = Modifier
                    .size(132.dp)
                    .clickable {
                        when (state.status) {
                            RecordingStatus.Idle -> startRecording()
                            RecordingStatus.Recording -> viewModel.pauseRecording()
                            RecordingStatus.Paused -> viewModel.resumeRecording()
                        }
                    },
                shape = CircleShape,
                color = if (state.status == RecordingStatus.Recording) Color(0xFFEF5D71) else Color(0xFF356BFF),
                contentColor = Color.White,
                shadowElevation = 14.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = when (state.status) {
                            RecordingStatus.Idle -> "●"
                            RecordingStatus.Recording -> "Ⅱ"
                            RecordingStatus.Paused -> "▶"
                        },
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = when (state.status) {
                    RecordingStatus.Idle -> "Tap to start recording"
                    RecordingStatus.Recording -> "Tap to pause"
                    RecordingStatus.Paused -> "Tap to resume"
                },
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            if (state.status != RecordingStatus.Idle) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = viewModel::stopRecording),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    contentColor = Color.White
                ) {
                    Box(modifier = Modifier.padding(horizontal = 22.dp), contentAlignment = Alignment.Center) {
                        Text("Stop & save", fontWeight = FontWeight.Bold)
                    }
                }
            }
            state.savedFileName?.let { fileName ->
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Saved $fileName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF8BE4D6),
                    textAlign = TextAlign.Center
                )
            }
            state.error?.let { error ->
                Spacer(modifier = Modifier.height(24.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF5A2030))) {
                    Text(error, modifier = Modifier.padding(14.dp), color = Color.White)
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Audio stays on this device until you choose to use it.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.48f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

private fun formatDuration(milliseconds: Long): String {
    val totalSeconds = milliseconds / 1_000
    return "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}
