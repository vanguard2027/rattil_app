package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CircleDetailDto
import com.example.data.model.CircleDto
import com.example.data.model.TeacherStudentDetailDto
import com.example.data.remote.ApiResult
import com.example.data.remote.RattilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeacherUiState(
  val isLoading: Boolean = false,
  val circles: List<CircleDto> = emptyList(),
  val selectedCircleDetail: CircleDetailDto? = null,
  val selectedStudentDetail: TeacherStudentDetailDto? = null,
  val isLoadingDetail: Boolean = false,
  val errorMessage: String? = null,
)

class TeacherViewModel(
  private val repository: RattilRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(TeacherUiState())
  val uiState: StateFlow<TeacherUiState> = _uiState.asStateFlow()

  fun loadDashboard() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      when (val result = repository.getTeacherDashboard()) {
        is ApiResult.Success -> _uiState.update {
          it.copy(isLoading = false, circles = result.data.circles)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isLoading = false, errorMessage = result.message)
        }
      }
    }
  }

  fun openCircle(circleId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingDetail = true, errorMessage = null) }
      when (val result = repository.getTeacherCircleDetail(circleId)) {
        is ApiResult.Success -> _uiState.update {
          it.copy(isLoadingDetail = false, selectedCircleDetail = result.data)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isLoadingDetail = false, errorMessage = result.message)
        }
      }
    }
  }

  fun closeCircle() {
    _uiState.update { it.copy(selectedCircleDetail = null, selectedStudentDetail = null) }
  }

  fun openStudent(studentId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingDetail = true, errorMessage = null) }
      when (val result = repository.getTeacherStudentDetail(studentId)) {
        is ApiResult.Success -> _uiState.update {
          it.copy(isLoadingDetail = false, selectedStudentDetail = result.data)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isLoadingDetail = false, errorMessage = result.message)
        }
      }
    }
  }

  fun closeStudent() {
    _uiState.update { it.copy(selectedStudentDetail = null) }
  }

  fun clearError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  class Factory(private val repository: RattilRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      TeacherViewModel(repository) as T
  }
}
