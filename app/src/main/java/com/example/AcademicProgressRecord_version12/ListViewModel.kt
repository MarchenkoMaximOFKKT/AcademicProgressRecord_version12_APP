package com.example.AcademicProgressRecord_version12

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.AcademicProgressRecord_version12.domain.DataResult
import com.example.AcademicProgressRecord_version12.domain.SubjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ListUiState(
    val subjects: List<Subject> = emptyList(),
    val query: String = "",
    val isRefreshing: Boolean = false,
    val message: String? = null
) {
    val visibleSubjects: List<Subject>
        get() = subjects.filter { it.name.contains(query, ignoreCase = true) }
}

class ListViewModel(
    private val repository: SubjectRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ListUiState())
    val uiState: StateFlow<ListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeSubjects().collect { list ->
                _uiState.update { it.copy(subjects = list) }
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val result = repository.refresh()
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    message = if (result is DataResult.Error)
                        "Помилка синхронізації: ${result.message}" else it.message
                )
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
    }

    fun saveSubject(subject: Subject) = perform { repository.saveSubject(subject) }

    fun deleteSubject(id: Int) = perform { repository.deleteSubject(id) }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    private fun perform(action: suspend () -> DataResult) {
        viewModelScope.launch {
            val result = action()
            if (result is DataResult.Error) {
                _uiState.update { it.copy(message = "Не вдалося зберегти: ${result.message}") }
            }
        }
    }
}