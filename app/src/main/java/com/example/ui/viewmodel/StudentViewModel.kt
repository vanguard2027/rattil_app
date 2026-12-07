package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.StudentDashboardDto
import com.example.data.model.StudentNotificationsDto
import com.example.data.model.StudentProfileUpdateRequest
import com.example.data.remote.ApiResult
import com.example.data.remote.RattilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudentUiState(
  val isLoading: Boolean = false,
  val dashboard: StudentDashboardDto? = null,
  val notifications: StudentNotificationsDto? = null,
  val isSavingProfile: Boolean = false,
  val errorMessage: String? = null,
  val successMessage: String? = null,
)

class StudentViewModel(
  private val repository: RattilRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(StudentUiState())
  val uiState: StateFlow<StudentUiState> = _uiState.asStateFlow()

  fun loadDashboard() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      when (val result = repository.getStudentDashboard()) {
        is ApiResult.Success -> _uiState.update {
          it.copy(isLoading = false, dashboard = result.data)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isLoading = false, errorMessage = result.message)
        }
      }
    }
  }

  fun loadNotifications() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      when (val result = repository.getStudentNotifications()) {
        is ApiResult.Success -> _uiState.update {
          it.copy(isLoading = false, notifications = result.data)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isLoading = false, errorMessage = result.message)
        }
      }
    }
  }

  fun markNotificationRead(id: Long) {
    viewModelScope.launch {
      when (val result = repository.markNotificationRead(id)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(successMessage = result.data.message) }
          loadNotifications()
          loadDashboard()
        }
        is ApiResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
      }
    }
  }

  fun updateProfile(
    name: String,
    birthDate: String,
    address: String,
    school: String,
    grade: String,
    phone: String,
    guardianPhone: String,
    guardianCountryCode: String,
  ) {
    if (name.isBlank() || birthDate.isBlank() || address.isBlank() || school.isBlank() || grade.isBlank() || guardianPhone.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى تعبئة جميع الحقول الإلزامية (*).") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSavingProfile = true, errorMessage = null, successMessage = null) }
      val request = StudentProfileUpdateRequest(
        name = name.trim(),
        birthDate = birthDate.trim(),
        address = address.trim(),
        school = school.trim(),
        grade = grade.trim(),
        phone = phone.trim().ifEmpty { null },
        guardianPhone = guardianPhone.trim(),
        guardianPhoneCountryCode = guardianCountryCode,
      )
      when (val result = repository.updateStudentProfile(request)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSavingProfile = false, successMessage = result.data.message) }
          loadDashboard()
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isSavingProfile = false, errorMessage = result.message)
        }
      }
    }
  }

  fun clearMessages() {
    _uiState.update { it.copy(errorMessage = null, successMessage = null) }
  }

  class Factory(private val repository: RattilRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      StudentViewModel(repository) as T
  }
}
