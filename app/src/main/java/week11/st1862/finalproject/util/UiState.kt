package week11.st1862.finalproject.util

sealed class UiState {
    object Loading : UiState()
    object AuthRequired : UiState()
    data class Authenticated(val email: String) : UiState()
}
