package cr.una.example.pai.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.una.example.pai.BuildConfig
import cr.una.example.pai.SessionManager
import cr.una.example.pai.data.remote.SubjectDto
import cr.una.example.pai.domain.model.Task
import cr.una.example.pai.domain.repository.TaskRepository
import cr.una.example.pai.domain.repository.SubjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val subjectRepository: SubjectRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _tasks = MutableStateFlow<Result<List<Task>>?>(null)
    val tasks: StateFlow<Result<List<Task>>?> = _tasks

    private val _selectedTask = MutableStateFlow<Result<Task>?>(null)
    val selectedTask: StateFlow<Result<Task>?> = _selectedTask

    private var lastRequestedTaskId: String? = null
    private var lastRequestedUserId: String? = null

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _subjects = MutableStateFlow<List<SubjectDto>>(emptyList())
    val subjects: StateFlow<List<SubjectDto>> = _subjects

    val currentUserId: StateFlow<String?> = sessionManager.sessionState
        .map { session -> session.user?.id?.takeIf { it.isNotBlank() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // ============================================================
    // 🔹 Cargar tareas por usuario
    // ============================================================
    fun fetchTasks(userIdOverride: String? = null) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val sanitizedOverride = userIdOverride?.takeIf { it.isNotBlank() }

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val userId = sanitizedOverride
                    ?: session.user?.id?.takeIf { it.isNotBlank() }
                    ?: BuildConfig.DEFAULT_TASKS_USER_ID
                lastRequestedUserId = userId

                val authorization = session.token?.takeIf { it.isNotBlank() }?.let { token ->
                    buildAuthorizationHeader(session.tokenType, token)
                }

                taskRepository.getTasksByUser(userId, authorization)
            }

            _tasks.value = result
            if (result.isFailure) {
                _error.value = resolveErrorMessage(result.exceptionOrNull(), "Error al obtener las tareas")
            }

            _loading.value = false
        }
    }

    // ============================================================
    // 🔹 Cargar una tarea específica
    // ============================================================
    fun fetchTask(taskId: String) {
        if (taskId.isBlank()) {
            val failure = IllegalArgumentException("Identificador de tarea inválido")
            _selectedTask.value = Result.failure(failure)
            _error.value = failure.message
            return
        }

        if (lastRequestedTaskId != taskId) {
            lastRequestedTaskId = taskId
            _selectedTask.value = null
        }

        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val authorization = session.token?.takeIf { it.isNotBlank() }?.let { token ->
                    buildAuthorizationHeader(session.tokenType, token)
                }
                taskRepository.getTaskById(taskId, authorization)
            }

            _selectedTask.value = result
            if (result.isFailure) {
                _error.value = resolveErrorMessage(result.exceptionOrNull(), "Error al obtener la tarea")
            }

            _loading.value = false
        }
    }

    // ============================================================
    // 🔹 Crear una nueva tarea (con fecha formateada e IDs correctos)
    // ============================================================
    fun addTask(task: Task) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val token = session.token?.takeIf { it.isNotBlank() }?.let {
                    buildAuthorizationHeader(session.tokenType, it)
                }

                // ✅ Asegurar que tenga el userId del login
                val userId = session.user?.id ?: ""
                val taskWithUser = task.copy(userId = userId)

                // ✅ Convertir fecha "dd/MM/yyyy" → "yyyy-MM-dd" (lo que espera el backend)
                val isoDate = task.dueDate?.let { ddMMyyyy ->
                    try {
                        val inFmt = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        val outFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        outFmt.format(inFmt.parse(ddMMyyyy)!!)
                    } catch (_: Exception) {
                        null
                    }
                }

                val taskFinal = taskWithUser.copy(dueDate = isoDate)
                taskRepository.createTask(taskFinal, token)
            }

            if (result.isSuccess) {
                val createdTask = result.getOrNull()
                val currentList = _tasks.value?.getOrNull().orEmpty()
                _tasks.value = Result.success(currentList + listOfNotNull(createdTask))
            } else {
                _error.value = resolveErrorMessage(result.exceptionOrNull(), "Error al crear la tarea")
            }

            _loading.value = false
        }
    }

    // ============================================================
    // 🔹 Cargar materias por usuario (para dropdown de materias)
    // ============================================================
    fun loadSubjects(userIdOverride: String? = null) {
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

            _subjects.value = result.getOrElse {
                _error.value = "Error al cargar materias"
                emptyList()
            }

            _loading.value = false
        }
    }

    // ============================================================
    // 🔹 Utilidades internas
    // ============================================================
    fun retry() = fetchTasks(lastRequestedUserId)
    fun retryTask(taskId: String) = fetchTask(taskId)

    private fun buildAuthorizationHeader(tokenType: String?, accessToken: String): String {
        return "Bearer ${accessToken.trim()}"
    }

    private fun resolveErrorMessage(throwable: Throwable?, fallback: String): String {
        val explicit = throwable?.message?.takeIf { it.isNotBlank() }
            ?: throwable?.localizedMessage?.takeIf { it.isNotBlank() }
        return explicit ?: fallback
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val token = session.token?.takeIf { it.isNotBlank() }?.let {
                    buildAuthorizationHeader(session.tokenType, it)
                }
                taskRepository.deleteTask(taskId, token)
                // Actualizamos la lista local
                val updatedList = _tasks.value?.getOrNull()?.filterNot { it.id == taskId }
                _tasks.value = Result.success(updatedList ?: emptyList())
            }

            if (result.isFailure) {
                _error.value = resolveErrorMessage(result.exceptionOrNull(), "Error al eliminar la tarea")
            }

            _loading.value = false
        }
    }

    fun toggleTaskStatus(task: Task) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = runCatching {
                val session = sessionManager.sessionState.first()
                val token = session.token?.takeIf { it.isNotBlank() }?.let {
                    buildAuthorizationHeader(session.tokenType, it)
                }

                val newStatus = if (task.status.equals("COMPLETED", true)) "PENDING" else "COMPLETED"
                val updated = taskRepository.updateTaskStatus(task.id ?: "", newStatus, token)

                // Actualiza la lista local
                val currentList = _tasks.value?.getOrNull().orEmpty().map {
                    if (it.id == task.id) updated else it
                }
                _tasks.value = Result.success(currentList)
            }

            if (result.isFailure) {
                _error.value = resolveErrorMessage(result.exceptionOrNull(), "Error al actualizar el estado")
            }

            _loading.value = false
        }
    }

}