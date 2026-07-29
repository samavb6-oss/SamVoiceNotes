package com.sams.voicenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.sams.voicenotes.ui.screens.HomeScreen
import com.sams.voicenotes.ui.screens.PlaceholderScreen
import com.sams.voicenotes.ui.screens.RecordingScreen
import com.sams.voicenotes.ui.recording.RecordingViewModel
import com.sams.voicenotes.ui.theme.SamVoiceNotesTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    private val recordingViewModel: RecordingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SamVoiceNotesTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = Routes.Home,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(Routes.Home) {
                        HomeScreen(
                            onRecordClick = { navController.navigate(Routes.Recording) },
                            onTranscribeClick = { navController.navigate(Routes.Transcription) },
                            onSummarizeClick = { navController.navigate(Routes.Summary) },
                            onSessionClick = { navController.navigate(Routes.SessionDetails) },
                            onSettingsClick = { navController.navigate(Routes.Settings) }
                        )
                    }
                    composable(Routes.Recording) {
                        RecordingScreen(
                            viewModel = recordingViewModel,
                            onBack = navController::popBackStack
                        )
                    }
                    composable(Routes.Transcription) { PlaceholderScreen("Transcription", "Coming in Sprint 5", navController::popBackStack) }
                    composable(Routes.Summary) { PlaceholderScreen("Summary", "Coming in Sprint 6", navController::popBackStack) }
                    composable(Routes.SessionDetails) { PlaceholderScreen("Session Details", "Coming in Sprint 4", navController::popBackStack) }
                    composable(Routes.Settings) { PlaceholderScreen("Settings", "Coming in Sprint 5", navController::popBackStack) }
                }
            }
        }
    }
}

private object Routes {
    const val Home = "home"
    const val Recording = "recording"
    const val Transcription = "transcription"
    const val Summary = "summary"
    const val SessionDetails = "session_details"
    const val Settings = "settings"
}
