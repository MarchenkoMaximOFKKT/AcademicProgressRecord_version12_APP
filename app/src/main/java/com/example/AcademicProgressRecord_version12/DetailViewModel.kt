package com.example.AcademicProgressRecord_version12

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.AcademicProgressRecord_version12.domain.DataResult
import com.example.AcademicProgressRecord_version12.domain.SubjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val subject: Subject? = null,
    val components: List<GradeComponent> = emptyList(),
    val isLoaded: Boolean = false,
    val message: String? = null
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: SubjectRepository
) : ViewModel() {
    private val subjectId: Int = checkNotNull(savedStateHandle["itemId"])
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DetailUiState> = combine(
        repository.observeSubject(subjectId),
        repository.observeComponents(subjectId),
        message
    ) { subject, components, msg ->
        DetailUiState(subject, components, isLoaded = true, message = msg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    fun saveComponent(component: GradeComponent) = perform { repository.saveComponent(component) }

    fun deleteComponent(component: GradeComponent) = perform { repository.deleteComponent(component) }

    fun onMessageShown() {
        message.value = null
    }

    private fun perform(action: suspend () -> DataResult) {
        viewModelScope.launch {
            val result = action()
            if (result is DataResult.Error) {
                message.value = "Не вдалося зберегти: ${result.message}"
            }
        }
    }
}