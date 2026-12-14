package week11.st1862.finalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import week11.st1862.finalproject.data.AuthRepository
import week11.st1862.finalproject.util.UiState

class MainViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val authStateListener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        if (user != null) {
            _uiState.value = UiState.Authenticated(user.email ?: "")
        } else {
            _uiState.value = UiState.AuthRequired
        }
    }

    init {
        FirebaseAuth.getInstance().addAuthStateListener(authStateListener)
    }

    override fun onCleared() {
        super.onCleared()
        FirebaseAuth.getInstance().removeAuthStateListener(authStateListener)
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _message.value = "Please fill in all fields"
            return
        }
        if (!isValidEmail(email)) {
            _message.value = "Please enter a valid email address"
            return
        }

        _isLoading.value = true
        _message.value = null
        viewModelScope.launch {
            val result = authRepository.signIn(email, password)
            result.onFailure { exception ->
                _message.value = exception.localizedMessage ?: "Login failed"
            }
            _isLoading.value = false
        }
    }

    fun signUp(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _message.value = "Please fill in all fields"
            return
        }
        if (!isValidEmail(email)) {
            _message.value = "Please enter a valid email address"
            return
        }
        if (password.length < 6) {
            _message.value = "Password must be at least 6 characters long"
            return
        }

        _isLoading.value = true
        _message.value = null
        viewModelScope.launch {
            val result = authRepository.signUp(email, password)
            result.onFailure { exception ->
                _message.value = exception.localizedMessage ?: "Sign up failed"
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
