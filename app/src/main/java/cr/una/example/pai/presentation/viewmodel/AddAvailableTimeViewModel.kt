package cr.una.example.pai.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.una.example.pai.BuildConfig
import cr.una.example.pai.SessionManager
import cr.una.example.pai.data.remote.StudyBlockCreateDto
import cr.una.example.pai.data.remote.StudyBlockDto
import cr.una.example.pai.data.remote.SubjectDto
import cr.una.example.pai.domain.repository.StudyBlockRepository
import cr.una.example.pai.domain.repository.SubjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddAvailableTimeViewModel @Inject constructor(
    private val studyBlockRepository: StudyBlockRepository,
    private val subjectRepository: SubjectRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _subjects = MutableStateFlow<List<SubjectDto>>(emptyList())
    val subjects: StateFlow<List<SubjectDto>> = _subjects

    val currentUserId: StateFlow<String?> = sessionManager.sessionState
        .map { it.user?.id?.takeIf { id -> id.isNotBlank() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadSubjects(userIdOverride: String? = null) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val userId = userIdOverride?.takeIf { it.isNotBlank() }
                    ?: session.user?.id?.takeIf { it.isNotBlank() }
                    ?: BuildConfig.DEFAULT_TASKS_USER_ID

                val token = session.token?.takeIf { it.isNotBlank() }?.let {
                    "Bearer ${it.trim()}"
                }

                subjectRepository.getSubjectsByUser(userId, token)
            }

            _subjects.value = result.getOrElse {
                _error.value = "Error al cargar materias"
                emptyList()
            }

            _loading.value = false
        }
    }

    fun createStudyBlock(
        subjectId: String,
        startTime: String,
        endTime: String,
        priority: Int,
        onSuccess: (StudyBlockDto?) -> Unit
    ) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val userId = session.user?.id ?: ""
                val token = session.token?.takeIf { it.isNotBlank() }?.let { "Bearer ${it.trim()}" }

                val dto = StudyBlockCreateDto(
                    startTime = startTime,
                    endTime = endTime,
                    priority = priority,
                    status = "PLANNED",
                    userId = userId,
                    subjectId = subjectId
                )

                studyBlockRepository.createStudyBlock(dto)
            }

            if (result.isSuccess) {
                onSuccess(result.getOrNull()?.getOrNull())
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Error al crear el tiempo de estudio"
                onSuccess(null)
            }

            _loading.value = false
        }
    }
}
