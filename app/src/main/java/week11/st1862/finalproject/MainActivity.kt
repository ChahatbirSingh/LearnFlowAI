package week11.st1862.finalproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import week11.st1862.finalproject.ui.HomeScreen
import week11.st1862.finalproject.ui.LoginScreen
import week11.st1862.finalproject.ui.theme.LearnFlowAITheme
import week11.st1862.finalproject.util.UiState
import week11.st1862.finalproject.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LearnFlowAITheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val vm: MainViewModel = viewModel()
                    val uiState by vm.uiState.collectAsState()

                    when (val state = uiState) {
                        is UiState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is UiState.AuthRequired -> {
                            LoginScreen(vm = vm)
                        }
                        is UiState.Authenticated -> {
                            HomeScreen(vm = vm, email = state.email)
                        }
                    }
                }
            }
        }
    }
}
