package week11.st1862.finalproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.initialize
import week11.st1862.finalproject.ui.HomeScreen
import week11.st1862.finalproject.ui.LoginScreen
import week11.st1862.finalproject.ui.QuizScreen
import week11.st1862.finalproject.ui.StudyPlanScreen
import week11.st1862.finalproject.ui.theme.LearnFlowAITheme
import week11.st1862.finalproject.util.UiState
import week11.st1862.finalproject.viewmodel.LearningViewModel
import week11.st1862.finalproject.viewmodel.MainViewModel
import week11.st1862.finalproject.viewmodel.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Firebase.initialize(context = this)
        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )

        enableEdgeToEdge()
        setContent {
            LearnFlowAITheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val mainVm: MainViewModel = viewModel()
                    val learningVm: LearningViewModel = viewModel()

                    val uiState by mainVm.uiState.collectAsStateWithLifecycle()
                    val currentScreen by learningVm.currentScreen.collectAsStateWithLifecycle()

                    when (val state = uiState) {
                        is UiState.Loading -> {
                            // Show a splash-like loading screen while checking auth state initially
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF8FAFC)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFF2563EB))
                            }
                        }

                        is UiState.AuthRequired -> {
                            LoginScreen(vm = mainVm)
                        }

                        is UiState.Authenticated -> {
                            LaunchedEffect(state.email) {
                                learningVm.loadUserData()
                            }

                            when (val screen = currentScreen) {
                                is Screen.Dashboard -> {
                                    HomeScreen(
                                        mainVm = mainVm,
                                        learningVm = learningVm,
                                        email = state.email
                                    )
                                }

                                is Screen.Quiz -> {
                                    QuizScreen(
                                        topicId = screen.topicId,
                                        topicName = screen.topicName,
                                        learningVm = learningVm
                                    )
                                }

                                is Screen.StudyPlanScreen -> {
                                    StudyPlanScreen(
                                        learningVm = learningVm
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
