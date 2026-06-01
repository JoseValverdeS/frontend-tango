package cr.una.example.pai.presentation.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.una.example.pai.SessionManager
import cr.una.example.pai.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { current ->
            val emailError = validateEmail(value)
            val passwordError = validatePassword(current.password)
            current.copy(
                email = value,
                emailError = emailError,
                passwordError = passwordError,
                isFormValid = isFormValid(emailError, passwordError),
                backendError = null
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { current ->
            val emailError = validateEmail(current.email)
            val passwordError = validatePassword(value)
            current.copy(
                password = value,
                emailError = emailError,
                passwordError = passwordError,
                isFormValid = isFormValid(emailError, passwordError),
                backendError = null
            )
        }
    }

    fun onSubmit() {
        val current = _uiState.value
        val emailError = validateEmail(current.email)
        val passwordError = validatePassword(current.password)

        val formValid = isFormValid(emailError, passwordError)
        if (!formValid) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    showEmailError = true,
                    showPasswordError = true,
                    isFormValid = formValid
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    backendError = null,
                    showEmailError = true,
                    showPasswordError = true
                )
            }

            val result = authRepository.login(current.email, current.password)
            result.onSuccess { loginResult ->
                val response = loginResult.response
                runCatching { sessionManager.saveSession(response, loginResult.refreshTokenHeader, loginResult.roles) }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                backendError = throwable.message ?: "No se pudo guardar la sesión",
                                loginSuccess = false
                            )
                        }
                        return@onSuccess
                    }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loginSuccess = true,
                        backendError = null
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        backendError = throwable.message ?: "Error desconocido",
                        loginSuccess = false
                    )
                }
            }
        }
    }

    fun onNavigated() {
        _uiState.update {
            it.copy(loginSuccess = false)
        }
    }

    private fun validateEmail(value: String): String? {
        if (value.isBlank()) return "El correo es obligatorio"
        return if (Patterns.EMAIL_ADDRESS.matcher(value).matches()) null else "Correo electrónico inválido"
    }

    private fun validatePassword(value: String): String? =
        if (value.isBlank()) "La contraseña es obligatoria" else null

    private fun isFormValid(emailError: String?, passwordError: String?) =
        emailError == null && passwordError == null
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val backendError: String? = null,
    val isLoading: Boolean = false,
    val isFormValid: Boolean = false,
    val loginSuccess: Boolean = false,
    val showEmailError: Boolean = false,
    val showPasswordError: Boolean = false
)

