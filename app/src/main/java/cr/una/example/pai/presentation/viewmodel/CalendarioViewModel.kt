package cr.una.example.pai.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.una.example.pai.SessionManager
import cr.una.example.pai.data.remote.StudyBlockDto
import cr.una.example.pai.domain.repository.StudyBlockRepository
import cr.una.example.pai.domain.repository.SubjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalendarioViewModel @Inject constructor(
    private val studyBlockRepo: StudyBlockRepository,
    private val sessionManager: SessionManager,
    private val subjectRepository: SubjectRepository
) : ViewModel() {

    private val _studyBlocks = MutableStateFlow<List<StudyBlockDto>>(emptyList())
    val studyBlocks = _studyBlocks.asStateFlow()

    private val _materiaNombres = MutableStateFlow<Map<String, String>>(emptyMap())
    val materiaNombres = _materiaNombres.asStateFlow()

    fun loadStudyBlocks() {
        viewModelScope.launch {
            val session = sessionManager.sessionState.firstOrNull() ?: return@launch
            val userId = session.user?.id ?: return@launch
            val token = session.token?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }

            // 🔹 Cargar bloques de estudio
            val result = studyBlockRepo.getStudyBlocksByUser(userId)
            _studyBlocks.value = result.getOrElse { emptyList() }

            // 🔹 Cargar materias
            val subjectResult = runCatching { subjectRepository.getSubjectsByUser(userId, token) }
            _materiaNombres.value = subjectResult.getOrElse { emptyList() }
                .associate { it.id to (it.name ?: "Materia desconocida") }
        }
    }

}
