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
class HomeViewModel @Inject constructor(
    private val apiRepository: ApiRepository
) : ViewModel() {
    private val _homeData = MutableStateFlow<Result<MyData>?>(null)
    val homeData: StateFlow<Result<MyData>?> = _homeData

    fun fetchHomeData() {
        viewModelScope.launch {
            _homeData.value = apiRepository.fetchData()
        }
    }
}

