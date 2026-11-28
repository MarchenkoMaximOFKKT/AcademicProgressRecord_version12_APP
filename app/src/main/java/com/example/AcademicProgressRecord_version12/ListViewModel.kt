package com.example.AcademicProgressRecord_version12

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.AcademicProgressRecord_version12.domain.SubjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ListUiState(
    val subjects: List<Subject> = emptyList(),
    val query: String = ""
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
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
    }

    fun saveSubject(subject: Subject) {
        viewModelScope.launch { repository.saveSubject(subject) }
    }

    fun deleteSubject(id: Int) {
        viewModelScope.launch { repository.deleteSubject(id) }
    }
}