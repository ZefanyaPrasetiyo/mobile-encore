package com.example.mobile_encore.screens.auth.login

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_encore.data.model.AuthResponse
import com.example.mobile_encore.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val authResult: AuthResponse? = null
)

class LoginViewModel (
    private val authRepository: AuthRepository = AuthRepository()
): ViewModel(){

   private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String){
        _uiState.update {
            it.copy(email = value, errorMessage = null)
        }
    }

    fun onPasswordChange(value: String){
        _uiState.update {
            it.copy(password = value, errorMessage = null)
        }
    }

    fun Login() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "email dan password wajib di isi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.loginRepository(state.email, state.password)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            isLoading = true,
                            isSuccess = true,
                            authResult = res
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = true,
                            errorMessage = err.message ?: "gagal login"
                        )
                    }
                }
        }
    }
}