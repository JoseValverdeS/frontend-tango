package cr.una.example.pai.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.una.example.pai.BuildConfig
import cr.una.example.pai.SessionManager
import cr.una.example.pai.data.remote.SubjectDto
import cr.una.example.pai.data.remote.PeriodDto
import cr.una.example.pai.data.remote.PeriodService
import cr.una.example.pai.domain.model.Subject
import cr.una.example.pai.domain.repository.SubjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class SubjectViewModel @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val periodService: PeriodService,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _subjects = MutableStateFlow<Result<List<SubjectDto>>?>(null)
    val subjects: StateFlow<Result<List<SubjectDto>>?> = _subjects

    private val _periods = MutableStateFlow<List<PeriodDto>>(emptyList())
    val periods: StateFlow<List<PeriodDto>> = _periods

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    val currentUserId: StateFlow<String?> = sessionManager.sessionState
        .map { session -> session.user?.id?.takeIf { it.isNotBlank() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Cargar períodos disponibles
    fun fetchPeriods() {
        viewModelScope.launch {
            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val authorization = session.token?.takeIf { it.isNotBlank() }?.let { token ->
                    buildAuthorizationHeader(session.tokenType, token)
                }
                periodService.getPeriods(authorization)
            }

            _periods.value = result.getOrElse { emptyList() }
        }
    }

    // Cargar materias por usuario
    fun fetchSubjects(userIdOverride: String? = null) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val userId = userIdOverride?.takeIf { it.isNotBlank() }
                    ?: session.user?.id?.takeIf { it.isNotBlank() }
                    ?: BuildConfig.DEFAULT_TASKS_USER_ID

                val authorization = session.token?.takeIf { it.isNotBlank() }?.let { token ->
                    buildAuthorizationHeader(session.tokenType, token)
                }

                subjectRepository.getSubjectsByUser(userId, authorization)
            }

            _subjects.value = result
            if (result.isFailure) {
                _error.value = resolveErrorMessage(result.exceptionOrNull(), "Error al obtener las materias")
            }

            _loading.value = false
        }
    }

    // Crear nueva materia
    fun createSubject(subject: Subject) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val token = session.token?.takeIf { it.isNotBlank() }?.let {
                    buildAuthorizationHeader(session.tokenType, it)
                }

                // Asegurar que tenga el userId del login
                val userId = session.user?.id ?: ""
                val subjectWithUser = subject.copy(userId = userId)

                subjectRepository.createSubject(subjectWithUser, token)
            }

            if (result.isSuccess) {
                // Recargar la lista de materias
                fetchSubjects()
            } else {
                _error.value = resolveErrorMessage(result.exceptionOrNull(), "Error al crear la materia")
            }

            _loading.value = false
        }
    }

    private fun buildAuthorizationHeader(tokenType: String?, accessToken: String): String {
        return "Bearer ${accessToken.trim()}"
    }

    private fun resolveErrorMessage(throwable: Throwable?, fallback: String): String {
        val explicit = throwable?.message?.takeIf { it.isNotBlank() }
            ?: throwable?.localizedMessage?.takeIf { it.isNotBlank() }
        return explicit ?: fallback
    }

    fun clearError() {
        _error.value = null
    }
}
