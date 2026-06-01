package cr.una.example.pai.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.una.example.pai.AuthSession
import cr.una.example.pai.SessionManager
import cr.una.example.pai.domain.model.auth.LogoutRequest
import cr.una.example.pai.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ConfiguracionViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConfiguracionUiState())
    val uiState: StateFlow<ConfiguracionUiState> = _uiState.asStateFlow()

    val sessionState: StateFlow<AuthSession> = sessionManager.sessionState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AuthSession()
    )

    fun logout() {
        if (_uiState.value.isLoggingOut) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true, logoutCompleted = false, errorMessage = null) }

            val session = sessionState.value
            val logoutResult = when {
                session.refreshToken.isNullOrBlank() -> Result.failure<Unit>(
                    IllegalStateException("No se encontró un refresh token para cerrar sesión")
                )
                else -> authRepository.logout(
                    LogoutRequest(
                        accessToken = session.token,
                        tokenType = session.tokenType,
                        refreshToken = session.refreshToken,
                        refreshTokenHeader = session.refreshTokenHeader
                    )
                )
            }

            logoutResult.onSuccess {
                try {
                    sessionManager.clearSession()
                } catch (throwable: Throwable) {
                    _uiState.update {
                        it.copy(
                            isLoggingOut = false,
                            logoutCompleted = false,
                            errorMessage = throwable.message ?: "No se pudo limpiar la sesión local"
                        )
                    }
                    return@onSuccess
                }

                _uiState.update {
                    it.copy(
                        isLoggingOut = false,
                        logoutCompleted = true,
                        errorMessage = null
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoggingOut = false,
                        logoutCompleted = false,
                        errorMessage = throwable.message ?: "No se pudo cerrar la sesión"
                    )
                }
            }
        }
    }

    fun consumeLogoutCompleted() {
        _uiState.update { it.copy(logoutCompleted = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

data class ConfiguracionUiState(
    val isLoggingOut: Boolean = false,
    val logoutCompleted: Boolean = false,
    val errorMessage: String? = null
)
