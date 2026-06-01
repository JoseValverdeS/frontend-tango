package cr.una.example.pai.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.una.example.pai.data.ApiRepository
import cr.una.example.pai.data.MyData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MateriasViewModel @Inject constructor(
    private val apiRepository: ApiRepository
) : ViewModel() {
    private val _materias = MutableStateFlow<Result<MyData>?>(null)
    val materias: StateFlow<Result<MyData>?> = _materias

    fun fetchMaterias() {
        viewModelScope.launch {
            _materias.value = apiRepository.fetchData()
        }
    }
}

