package cr.una.example.pai.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.una.example.pai.SessionManager
import cr.una.example.pai.domain.model.CreateUserRequest
import cr.una.example.pai.domain.model.User
import cr.una.example.pai.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

@HiltViewModel
class UsersViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _users = MutableStateFlow<Result<List<User>>?>(null)
    val users: StateFlow<Result<List<User>>?> = _users

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private var lastAuthSignature: String? = null

    init {
        // Refrescar automáticamente cuando haya un token disponible o cambie
        viewModelScope.launch {
            sessionManager.sessionState.collectLatest { session ->
                val token = session.token?.takeIf { it.isNotBlank() }
                val signature = token?.take(16)
                if (signature != null && signature != lastAuthSignature) {
                    lastAuthSignature = signature
                    refresh()
                }
            }
        }
    }

    private suspend fun requireAuthorization(): String {
        val sessionWithToken = sessionManager.sessionState
            .filter { it.token?.isNotBlank() == true }
            .first()
        val token = sessionWithToken.token!!.trim()
        return "Bearer $token"
    }

    fun refresh() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            val result = runCatching {
                val authorization = requireAuthorization()
                userRepository.listUsers(authorization)
            }.mapCatching { it }.onFailure { ex ->
                if (ex is HttpException && ex.code() == 401) {
                    _error.value = "No autorizado. Inicia sesión nuevamente."
                } else {
                    _error.value = resolveErrorMessage(ex, "Error al obtener usuarios")
                }
            }
            _users.value = result
            _loading.value = false
        }
    }

    fun searchByEmail(email: String) {
        if (email.isBlank()) return
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            val result = runCatching {
                val authorization = requireAuthorization()
                val user = userRepository.getUserByEmail(email, authorization)
                listOf(user)
            }.onFailure { ex ->
                if (ex is HttpException && ex.code() == 401) {
                    _error.value = "No autorizado. Inicia sesión nuevamente."
                } else {
                    _error.value = resolveErrorMessage(ex, "Error al buscar por email")
                }
            }
            _users.value = result
            _loading.value = false
        }
    }

    fun getById(userId: String) {
        if (userId.isBlank()) return
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            val result = runCatching {
                val authorization = requireAuthorization()
                val user = userRepository.getUserById(userId, authorization)
                listOf(user)
            }.onFailure { ex ->
                if (ex is HttpException && ex.code() == 401) {
                    _error.value = "No autorizado. Inicia sesión nuevamente."
                } else {
                    _error.value = resolveErrorMessage(ex, "Error al obtener usuario")
                }
            }
            _users.value = result
            _loading.value = false
        }
    }

    fun createUser(request: CreateUserRequest) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            val result = runCatching {
                val authorization = requireAuthorization()
                userRepository.createUser(request, authorization)
            }.onFailure { ex ->
                if (ex is HttpException && ex.code() == 401) {
                    _error.value = "No autorizado. Inicia sesión nuevamente."
                } else {
                    _error.value = resolveErrorMessage(ex, "Error al crear usuario")
                }
            }
            if (result.isSuccess) {
                val current = _users.value?.getOrNull().orEmpty().toMutableList()
                result.getOrNull()?.let { current.add(0, it) }
                _users.value = Result.success(current)
            }
            _loading.value = false
        }
    }

    fun updateUser(user: User) {
        if (user.id.isBlank()) {
            _error.value = "Usuario inválido"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            val result = runCatching {
                val authorization = requireAuthorization()
                userRepository.updateUser(user.id, user, authorization)
            }.onFailure { ex ->
                if (ex is HttpException && ex.code() == 401) {
                    _error.value = "No autorizado. Inicia sesión nuevamente."
                } else {
                    _error.value = resolveErrorMessage(ex, "Error al actualizar usuario")
                }
            }
            if (result.isSuccess) {
                val updated = result.getOrNull()!!
                val list = _users.value?.getOrNull().orEmpty().map { if (it.id == updated.id) updated else it }
                _users.value = Result.success(list)
            }
            _loading.value = false
        }
    }

    fun toggleActive(user: User) {
        val newActive = !(user.active ?: true)
        updateUser(user.copy(active = newActive))
    }

    fun deleteUser(userId: String) {
        if (userId.isBlank()) return
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            val result = runCatching {
                val authorization = requireAuthorization()
                userRepository.deleteUser(userId, authorization)
            }.onFailure { ex ->
                if (ex is HttpException && ex.code() == 401) {
                    _error.value = "No autorizado. Inicia sesión nuevamente."
                } else {
                    _error.value = resolveErrorMessage(ex, "Error al eliminar usuario")
                }
            }
            if (result.isSuccess) {
                val list = _users.value?.getOrNull().orEmpty().filter { it.id != userId }
                _users.value = Result.success(list)
            }
            _loading.value = false
        }
    }

    private fun resolveErrorMessage(throwable: Throwable?, fallback: String): String {
        val explicit = throwable?.message?.takeIf { it.isNotBlank() }
            ?: throwable?.localizedMessage?.takeIf { it.isNotBlank() }
        return explicit ?: fallback
    }
}
