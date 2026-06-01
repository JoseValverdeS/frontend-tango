package cr.una.example.pai.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.una.example.pai.BuildConfig
import cr.una.example.pai.SessionManager
import cr.una.example.pai.data.remote.AIAdviceResponse
import cr.una.example.pai.domain.repository.AIRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AIViewModel @Inject constructor(
    private val aiRepository: AIRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _advice = MutableStateFlow<Result<AIAdviceResponse>?>(null)
    val advice: StateFlow<Result<AIAdviceResponse>?> = _advice

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Generar nuevo consejo de IA (POST)
    fun generateAdvice(customMessage: String? = null, userIdOverride: String? = null) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val userId = userIdOverride?.takeIf { it.isNotBlank() }
                    ?: session.user?.id?.takeIf { it.isNotBlank() }
                    ?: BuildConfig.DEFAULT_TASKS_USER_ID

                val authorization = session.token?.takeIf { it.isNotBlank() }?.let { token ->
                    "Bearer ${token.trim()}"
                }

                aiRepository.generateAdvice(userId, customMessage, authorization)
            }

            _advice.value = result
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.message ?: "Error al generar consejos de estudio"
            }

            _loading.value = false
        }
    }

    // Obtener el último consejo generado (GET)
    fun fetchAdvice(userIdOverride: String? = null) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val userId = userIdOverride?.takeIf { it.isNotBlank() }
                    ?: session.user?.id?.takeIf { it.isNotBlank() }
                    ?: BuildConfig.DEFAULT_TASKS_USER_ID

                val authorization = session.token?.takeIf { it.isNotBlank() }?.let { token ->
                    "Bearer ${token.trim()}"
                }

                aiRepository.getAdviceByUser(userId, authorization)
            }

            _advice.value = result
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.message ?: "Error al obtener consejos de estudio"
            }

            _loading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}
