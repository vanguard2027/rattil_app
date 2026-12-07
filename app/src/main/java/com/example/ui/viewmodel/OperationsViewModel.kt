package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ClassSessionDetailDto
import com.example.data.model.ClassSessionDto
import com.example.data.model.CreateMemorizationRequest
import com.example.data.model.MemorizationCreateFormOptionsDto
import com.example.data.model.MemorizationRecordDto
import com.example.data.model.PreviousMemorizationResponse
import com.example.data.remote.ApiResult
import com.example.data.remote.RattilRepository
import com.example.domain.QuranCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OperationsUiState(
  val isLoadingSessions: Boolean = false,
  val sessions: List<ClassSessionDto> = emptyList(),
  val selectedSessionDetail: ClassSessionDetailDto? = null,
  val isLoadingSessionDetail: Boolean = false,
  val isLoadingMemorization: Boolean = false,
  val memorizationRecords: List<MemorizationRecordDto> = emptyList(),
  val memorizationOptions: MemorizationCreateFormOptionsDto = MemorizationCreateFormOptionsDto(),
  val previousMemorization: PreviousMemorizationResponse? = null,
  val isLoadingPrevious: Boolean = false,
  val isSubmitting: Boolean = false,
  val errorMessage: String? = null,
  val successMessage: String? = null,
)

class OperationsViewModel(
  private val repository: RattilRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(OperationsUiState())
  val uiState: StateFlow<OperationsUiState> = _uiState.asStateFlow()

  fun loadSessions() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingSessions = true, errorMessage = null) }
      when (val result = repository.getAttendanceSessions()) {
        is ApiResult.Success -> _uiState.update {
          it.copy(isLoadingSessions = false, sessions = result.data)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isLoadingSessions = false, errorMessage = result.message)
        }
      }
    }
  }

  fun openSessionDetail(sessionId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingSessionDetail = true, errorMessage = null) }
      when (val result = repository.getAttendanceSessionDetail(sessionId)) {
        is ApiResult.Success -> _uiState.update {
          it.copy(isLoadingSessionDetail = false, selectedSessionDetail = result.data)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isLoadingSessionDetail = false, errorMessage = result.message)
        }
      }
    }
  }

  fun closeSessionDetail() {
    _uiState.update { it.copy(selectedSessionDetail = null) }
  }

  fun createSession(circleId: Long, sessionDate: String, onCreated: (Long) -> Unit) {
    if (circleId <= 0L) {
      _uiState.update { it.copy(errorMessage = "يرجى اختيار الحلقة.") }
      return
    }
    if (sessionDate.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى تحديد تاريخ الحصة.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val result = repository.createAttendanceSession(circleId, sessionDate.trim())) {
        is ApiResult.Success -> {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              successMessage = "تم فتح سجل الحصة. راجع القائمة ثم اعتمدها لحفظ الحضور.",
            )
          }
          loadSessions()
          onCreated(result.data.id)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isSubmitting = false, errorMessage = result.message)
        }
      }
    }
  }

  fun approveSession(sessionId: Long, attendanceMap: Map<Long, String>) {
    if (attendanceMap.isEmpty()) {
      _uiState.update { it.copy(errorMessage = "لا يوجد طلاب مسجلون في هذه الحصة للاعتماد.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      val payload = attendanceMap.mapKeys { it.key.toString() }
      when (val result = repository.approveAttendance(sessionId, payload)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = result.data.message) }
          openSessionDetail(sessionId)
          loadSessions()
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isSubmitting = false, errorMessage = result.message)
        }
      }
    }
  }

  fun correctSession(sessionId: Long, recordMap: Map<Long, String>, reason: String) {
    if (reason.isBlank()) {
      _uiState.update { it.copy(errorMessage = "سبب التصحيح إلزامي لحفظ سجل التعديل.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      val payload = recordMap.mapKeys { it.key.toString() }
      when (val result = repository.correctAttendance(sessionId, payload, reason.trim())) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = result.data.message) }
          openSessionDetail(sessionId)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isSubmitting = false, errorMessage = result.message)
        }
      }
    }
  }

  fun deleteDraftSession(sessionId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val result = repository.deleteDraftSession(sessionId)) {
        is ApiResult.Success -> {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              selectedSessionDetail = null,
              successMessage = result.data.message,
            )
          }
          loadSessions()
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isSubmitting = false, errorMessage = result.message)
        }
      }
    }
  }

  fun loadMemorization() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingMemorization = true, errorMessage = null) }
      when (val result = repository.getMemorizationRecords()) {
        is ApiResult.Success -> _uiState.update {
          it.copy(isLoadingMemorization = false, memorizationRecords = result.data)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isLoadingMemorization = false, errorMessage = result.message)
        }
      }
    }
  }

  fun loadMemorizationOptions() {
    viewModelScope.launch {
      when (val result = repository.getMemorizationFormOptions()) {
        is ApiResult.Success -> _uiState.update {
          it.copy(memorizationOptions = result.data)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(errorMessage = result.message)
        }
      }
    }
  }

  fun loadPreviousMemorization(studentId: Long?, surah: String?) {
    if (studentId == null || studentId <= 0L || surah.isNullOrBlank()) {
      _uiState.update { it.copy(previousMemorization = null) }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingPrevious = true) }
      when (val result = repository.getPreviousMemorization(studentId, surah)) {
        is ApiResult.Success -> _uiState.update {
          it.copy(isLoadingPrevious = false, previousMemorization = result.data)
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isLoadingPrevious = false, previousMemorization = null)
        }
      }
    }
  }

  fun createMemorization(
    studentId: Long?,
    circleId: Long?,
    teacherId: Long?,
    isAdmin: Boolean,
    recitedAt: String,
    recordType: String,
    surah: String,
    fromAyahStr: String,
    toAyahStr: String,
    amount: String,
    notes: String,
    onSuccess: () -> Unit,
  ) {
    val fromAyah = fromAyahStr.toIntOrNull()
    val toAyah = toAyahStr.toIntOrNull()
    if (studentId == null || studentId <= 0L) {
      _uiState.update { it.copy(errorMessage = "يرجى اختيار الطالب.") }
      return
    }
    if (!isAdmin && (circleId == null || circleId <= 0L)) {
      _uiState.update { it.copy(errorMessage = "يرجى اختيار الحلقة المسندة إليك.") }
      return
    }
    if (isAdmin && (teacherId == null || teacherId <= 0L)) {
      _uiState.update { it.copy(errorMessage = "يرجى تحديد المحفّظ المرتبط بالتسميع.") }
      return
    }
    if (recitedAt.isBlank() || surah.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى تحديد التاريخ والسورة.") }
      return
    }
    val maxAyah = QuranCatalog.maxAyahFor(surah)
    if (fromAyah == null || toAyah == null || fromAyah < 1 || toAyah < fromAyah || toAyah > maxAyah) {
      _uiState.update {
        it.copy(errorMessage = "أرقام الآيات غير صالحة (يجب أن تكون بين 1 و $maxAyah وأن تكون نهاية المقطع >= بدايته).")
      }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      val req = CreateMemorizationRequest(
        studentId = studentId,
        circleId = circleId,
        teacherId = if (isAdmin) teacherId else null,
        recitedAt = recitedAt.trim(),
        recordType = recordType,
        surah = surah,
        fromAyah = fromAyah,
        toAyah = toAyah,
        amount = amount.trim().ifEmpty { null },
        notes = notes.trim().ifEmpty { null },
      )
      when (val result = repository.createMemorizationRecord(req)) {
        is ApiResult.Success -> {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              previousMemorization = null,
              successMessage = "تم حفظ سجل التسميع بنجاح.",
            )
          }
          loadMemorization()
          onSuccess()
        }
        is ApiResult.Error -> _uiState.update {
          it.copy(isSubmitting = false, errorMessage = result.message)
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
      OperationsViewModel(repository) as T
  }
}
