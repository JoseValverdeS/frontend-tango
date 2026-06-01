package cr.una.example.pai.presentation.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.una.example.pai.domain.model.auth.RoleDefaults
import cr.una.example.pai.domain.model.auth.SignupRequest
import cr.una.example.pai.domain.model.auth.SignupResponse
import cr.una.example.pai.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // Ajustable si el backend exige roles explícitos; el environment de Postman usa "roleIdsArray".
    private val defaultRoleIds = listOf(RoleDefaults.DEFAULT_USER_ROLE_ID)

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFullNameChanged(value: String) = updateForm { it.copy(fullName = value) }

    fun onEmailChanged(value: String) = updateForm { it.copy(email = value) }

    fun onDegreeChanged(value: String) = updateForm { it.copy(degree = value) }

    fun onYearOfStudyChanged(value: String) = updateForm { it.copy(yearOfStudy = value) }

    fun onUniversityChanged(value: String) = updateForm { it.copy(university = value) }

    fun onPasswordChanged(value: String) = updateForm { it.copy(password = value) }

    fun onConfirmPasswordChanged(value: String) = updateForm { it.copy(confirmPassword = value) }

    fun onAcceptedTermsChanged(value: Boolean) = updateForm { it.copy(acceptedTerms = value) }

    fun onSubmit() {
        val validated = validate(
            _uiState.value.copy(showValidationErrors = true)
        )

        _uiState.value = validated

        if (!validated.isFormValid || validated.isSubmitting) {
            return
        }

        val request = SignupRequest(
            fullName = validated.fullName.trim(),
            email = validated.email.trim(),
            password = validated.password,
            degree = validated.degree.trim(),
            yearOfStudy = validated.yearOfStudy.trim().toInt(),
            university = validated.university.trim(),
            roleIds = defaultRoleIds
        )

        _uiState.update {
            it.copy(
                isSubmitting = true,
                backendError = null,
                response = null
            )
        }

        viewModelScope.launch {
            val result = authRepository.signup(request)
            result.onSuccess { response ->
                _uiState.update {
                    RegisterUiState(
                        signupSuccess = true,
                        response = response
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        signupSuccess = false,
                        backendError = throwable.message ?: "Error desconocido",
                        response = null
                    )
                }
            }
        }
    }

    fun consumeSuccess() {
        _uiState.update { it.copy(signupSuccess = false, response = null) }
    }

    fun clearBackendError() {
        _uiState.update { it.copy(backendError = null) }
    }

    private fun updateForm(transform: (RegisterUiState) -> RegisterUiState) {
        _uiState.update { current ->
            val mutated = transform(current).copy(backendError = null)
            validate(mutated)
        }
    }

    private fun validate(state: RegisterUiState): RegisterUiState {
        val fullNameError = if (state.fullName.trim().isNotEmpty()) null else "El nombre es obligatorio"

        val emailTrimmed = state.email.trim()
        val emailError = when {
            emailTrimmed.isEmpty() -> "El correo es obligatorio"
            !Patterns.EMAIL_ADDRESS.matcher(emailTrimmed).matches() -> "Correo electrónico inválido"
            else -> null
        }

        val degreeError = if (state.degree.trim().isNotEmpty()) null else "La carrera es obligatoria"

        val yearTrimmed = state.yearOfStudy.trim()
        val yearError = when {
            yearTrimmed.isEmpty() -> "El año de estudio es obligatorio"
            yearTrimmed.toIntOrNull() == null -> "El año de estudio debe ser numérico"
            yearTrimmed.toInt() <= 0 -> "El año de estudio debe ser mayor a 0"
            else -> null
        }

        val universityError = if (state.university.trim().isNotEmpty()) null else "La universidad es obligatoria"

        val passwordError = validatePassword(state.password)

        val confirmPasswordError = when {
            state.confirmPassword.isBlank() -> "Debes confirmar la contraseña"
            state.confirmPassword != state.password -> "Las contraseñas no coinciden"
            else -> null
        }

        val termsError = if (state.acceptedTerms) null else "Debes aceptar los términos y condiciones"

        val isFormValid = listOf(
            fullNameError,
            emailError,
            degreeError,
            yearError,
            universityError,
            passwordError,
            confirmPasswordError,
            termsError
        ).all { it == null }

        return state.copy(
            fullNameError = fullNameError,
            emailError = emailError,
            degreeError = degreeError,
            yearOfStudyError = yearError,
            universityError = universityError,
            passwordError = passwordError,
            confirmPasswordError = confirmPasswordError,
            acceptedTermsError = termsError,
            isFormValid = isFormValid
        )
    }

    private fun validatePassword(value: String): String? = when {
        value.isBlank() -> "La contraseña es obligatoria"
        value.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
        value.none(Char::isDigit) -> "La contraseña debe incluir un número"
        value.none { it.isUpperCase() } -> "La contraseña debe incluir una mayúscula"
        else -> null
    }
}

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val degree: String = "",
    val yearOfStudy: String = "",
    val university: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val acceptedTerms: Boolean = false,
    val isSubmitting: Boolean = false,
    val isFormValid: Boolean = false,
    val signupSuccess: Boolean = false,
    val backendError: String? = null,
    val response: SignupResponse? = null,
    val showValidationErrors: Boolean = false,
    val fullNameError: String? = null,
    val emailError: String? = null,
    val degreeError: String? = null,
    val yearOfStudyError: String? = null,
    val universityError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val acceptedTermsError: String? = null
)
