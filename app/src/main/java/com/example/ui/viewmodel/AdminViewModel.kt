package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AdminDashboardDto
import com.example.data.model.CircleDetailDto
import com.example.data.model.CircleDto
import com.example.data.model.CircleUpsertRequest
import com.example.data.model.CourseDetailDto
import com.example.data.model.CourseDto
import com.example.data.model.CourseUpsertRequest
import com.example.data.model.EnrollCircleStudentsRequest
import com.example.data.model.EnrollCourseStudentsRequest
import com.example.data.model.ReportsResponseDto
import com.example.data.model.StudentDetailResponse
import com.example.data.model.StudentDto
import com.example.data.model.StudentUpsertRequest
import com.example.data.model.TeacherDto
import com.example.data.model.TeacherUpsertRequest
import com.example.data.model.TransferStudentRequest
import com.example.data.remote.ApiResult
import com.example.data.remote.RattilRepository
import com.example.domain.QuranCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
  val isLoadingDashboard: Boolean = false,
  val dashboard: AdminDashboardDto? = null,
  val isLoadingStudents: Boolean = false,
  val students: List<StudentDto> = emptyList(),
  val trashedStudents: List<StudentDto> = emptyList(),
  val selectedStudentDetail: StudentDetailResponse? = null,
  val isLoadingTeachers: Boolean = false,
  val teachers: List<TeacherDto> = emptyList(),
  val trashedTeachers: List<TeacherDto> = emptyList(),
  val isLoadingCircles: Boolean = false,
  val circles: List<CircleDto> = emptyList(),
  val selectedCircleDetail: CircleDetailDto? = null,
  val isLoadingCourses: Boolean = false,
  val courses: List<CourseDto> = emptyList(),
  val selectedCourseDetail: CourseDetailDto? = null,
  val isLoadingReports: Boolean = false,
  val reports: ReportsResponseDto? = null,
  val isSubmitting: Boolean = false,
  val errorMessage: String? = null,
  val successMessage: String? = null,
)

class AdminViewModel(
  private val repository: RattilRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(AdminUiState())
  val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

  fun loadDashboard() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingDashboard = true, errorMessage = null) }
      when (val res = repository.getAdminDashboard()) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingDashboard = false, dashboard = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingDashboard = false, errorMessage = res.message) }
      }
    }
  }

  // Students
  fun loadStudents(query: String? = null, stage: String? = null) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingStudents = true, errorMessage = null) }
      when (val res = repository.getStudents(query, stage)) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingStudents = false, students = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingStudents = false, errorMessage = res.message) }
      }
    }
  }

  fun loadTrashedStudents() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingStudents = true, errorMessage = null) }
      when (val res = repository.getTrashedStudents()) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingStudents = false, trashedStudents = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingStudents = false, errorMessage = res.message) }
      }
    }
  }

  fun openStudentDetail(studentId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingStudents = true, errorMessage = null) }
      when (val res = repository.getStudentDetail(studentId)) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingStudents = false, selectedStudentDetail = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingStudents = false, errorMessage = res.message) }
      }
    }
  }

  fun closeStudentDetail() {
    _uiState.update { it.copy(selectedStudentDetail = null) }
  }

  fun upsertStudent(
    editingId: Long?,
    name: String,
    username: String,
    password: String,
    birthDate: String,
    address: String,
    school: String,
    grade: String,
    phone: String,
    guardianPhone: String,
    countryCode: String,
    educationStage: String,
    currentSurah: String?,
    currentAyah: String,
    testedJuz: List<Int>,
    notes: String,
    isActive: Boolean,
    onSuccess: () -> Unit,
  ) {
    val cleanUser = username.trim()
    if (editingId != null && name.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى إدخال اسم الطالب.") }
      return
    }
    if (cleanUser.length < 3 || !cleanUser.matches(Regex("^[A-Za-z0-9_-]+$"))) {
      _uiState.update { it.copy(errorMessage = "اسم المستخدم يجب أن يكون 3 أحرف على الأقل (أحرف إنجليزية أو أرقام أو - _).") }
      return
    }
    if (editingId == null && password.length < 12) {
      _uiState.update { it.copy(errorMessage = "كلمة المرور يجب أن تكون 12 حرفًا على الأقل.") }
      return
    }
    if (editingId != null && password.isNotEmpty() && password.length < 12) {
      _uiState.update { it.copy(errorMessage = "كلمة المرور الجديدة يجب أن تكون 12 حرفًا على الأقل.") }
      return
    }
    val cleanBirthDate = birthDate.trim()
    if (cleanBirthDate.isNotEmpty() && !cleanBirthDate.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) {
      _uiState.update { it.copy(errorMessage = "صيغة تاريخ الميلاد يجب أن تكون YYYY-MM-DD.") }
      return
    }
    val ayahInt = currentAyah.toIntOrNull()
    if (!currentSurah.isNullOrBlank() && ayahInt != null) {
      val max = QuranCatalog.maxAyahFor(currentSurah)
      if (ayahInt !in 1..max) {
        _uiState.update { it.copy(errorMessage = "رقم الآية يجب أن يكون بين 1 و $max لسورة $currentSurah.") }
        return
      }
    }

    val cleanGuardianPhone = guardianPhone.trim().ifEmpty { null }
    val request = StudentUpsertRequest(
      name = if (editingId != null) name.trim() else cleanUser,
      username = cleanUser,
      password = password.ifEmpty { null },
      phone = phone.trim().ifEmpty { null },
      guardianPhone = cleanGuardianPhone,
      guardianPhoneCountryCode = if (cleanGuardianPhone != null) countryCode else null,
      birthDate = cleanBirthDate.ifEmpty { null },
      address = address.trim().ifEmpty { null },
      school = school.trim().ifEmpty { null },
      grade = grade.trim().ifEmpty { null },
      educationStage = educationStage.ifBlank { null },
      currentSurah = currentSurah?.ifBlank { null },
      currentAyah = if (currentSurah.isNullOrBlank()) null else ayahInt,
      testedJuz = testedJuz.sorted(),
      notes = notes.trim().ifEmpty { null },
      isActive = isActive,
    )

    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      val res = if (editingId == null) repository.createStudent(request) else repository.updateStudent(editingId, request)
      when (res) {
        is ApiResult.Success -> {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              successMessage = if (editingId == null) "تمت إضافة الطالب وحسابه." else "تم تحديث بيانات الطالب.",
            )
          }
          loadStudents()
          loadDashboard()
          if (editingId != null) openStudentDetail(editingId)
          onSuccess()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun archiveStudent(studentId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val res = repository.archiveStudent(studentId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, selectedStudentDetail = null, successMessage = res.data.message) }
          loadStudents()
          loadDashboard()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun restoreStudent(studentId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val res = repository.restoreStudent(studentId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message) }
          loadTrashedStudents()
          loadStudents()
          loadDashboard()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun sendStudentMessage(studentId: Long, title: String, body: String, onSuccess: () -> Unit = {}) {
    if (title.isBlank() || body.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى كتابة عنوان الإشعار ونص الرسالة.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val res = repository.sendStudentMessage(studentId, title.trim(), body.trim())) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message) }
          openStudentDetail(studentId)
          onSuccess()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  // Teachers
  fun loadTeachers(query: String? = null) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingTeachers = true, errorMessage = null) }
      when (val res = repository.getTeachers(query)) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingTeachers = false, teachers = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingTeachers = false, errorMessage = res.message) }
      }
    }
  }

  fun loadTrashedTeachers() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingTeachers = true, errorMessage = null) }
      when (val res = repository.getTrashedTeachers()) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingTeachers = false, trashedTeachers = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingTeachers = false, errorMessage = res.message) }
      }
    }
  }

  fun upsertTeacher(
    editingId: Long?,
    name: String,
    username: String,
    password: String,
    phone: String,
    qualification: String,
    notes: String,
    isActive: Boolean,
    onSuccess: () -> Unit,
  ) {
    val cleanUser = username.trim()
    if (name.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى إدخال اسم المحفّظ.") }
      return
    }
    if (cleanUser.length < 3 || !cleanUser.matches(Regex("^[A-Za-z0-9_-]+$"))) {
      _uiState.update { it.copy(errorMessage = "اسم المستخدم يجب أن يكون 3 أحرف على الأقل.") }
      return
    }
    if (editingId == null && password.length < 12) {
      _uiState.update { it.copy(errorMessage = "كلمة المرور يجب أن تكون 12 حرفًا على الأقل.") }
      return
    }
    if (editingId != null && password.isNotEmpty() && password.length < 12) {
      _uiState.update { it.copy(errorMessage = "كلمة المرور الجديدة يجب أن تكون 12 حرفًا على الأقل.") }
      return
    }

    val req = TeacherUpsertRequest(
      name = name.trim(),
      username = cleanUser,
      password = password.ifEmpty { null },
      phone = phone.trim().ifEmpty { null },
      qualification = qualification.trim().ifEmpty { null },
      notes = notes.trim().ifEmpty { null },
      isActive = isActive,
    )
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      val res = if (editingId == null) repository.createTeacher(req) else repository.updateTeacher(editingId, req)
      when (res) {
        is ApiResult.Success -> {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              successMessage = if (editingId == null) "تمت إضافة المحفّظ وحسابه." else "تم تحديث بيانات المحفّظ.",
            )
          }
          loadTeachers()
          loadDashboard()
          onSuccess()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun archiveTeacher(id: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val res = repository.archiveTeacher(id)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message) }
          loadTeachers()
          loadDashboard()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun restoreTeacher(id: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val res = repository.restoreTeacher(id)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message) }
          loadTrashedTeachers()
          loadTeachers()
          loadDashboard()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  // Circles
  fun loadCircles(query: String? = null, stage: String? = null) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingCircles = true, errorMessage = null) }
      when (val res = repository.getCircles(query, stage)) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingCircles = false, circles = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingCircles = false, errorMessage = res.message) }
      }
    }
  }

  fun openCircleDetail(id: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingCircles = true, errorMessage = null) }
      when (val res = repository.getCircleDetail(id)) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingCircles = false, selectedCircleDetail = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingCircles = false, errorMessage = res.message) }
      }
    }
  }

  fun closeCircleDetail() {
    _uiState.update { it.copy(selectedCircleDetail = null) }
  }

  fun upsertCircle(
    editingId: Long?,
    name: String,
    teacherId: Long?,
    educationStage: String?,
    studyDays: List<String>,
    notes: String,
    isActive: Boolean,
    onSuccess: () -> Unit,
  ) {
    if (name.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى إدخال اسم الحلقة.") }
      return
    }
    val req = CircleUpsertRequest(
      name = name.trim(),
      teacherId = teacherId,
      educationStage = educationStage?.ifBlank { null },
      studyDays = studyDays,
      notes = notes.trim().ifEmpty { null },
      isActive = isActive,
    )
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      val res = if (editingId == null) repository.createCircle(req) else repository.updateCircle(editingId, req)
      when (res) {
        is ApiResult.Success -> {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              successMessage = if (editingId == null) "تم إنشاء الحلقة." else "تم تحديث الحلقة.",
            )
          }
          loadCircles()
          loadDashboard()
          if (editingId != null) openCircleDetail(editingId)
          onSuccess()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun deactivateCircle(id: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val res = repository.deactivateCircle(id)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, selectedCircleDetail = null, successMessage = res.data.message) }
          loadCircles()
          loadDashboard()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun enrollCircleStudents(circleId: Long, studentIds: List<Long>, startedAt: String, reason: String, onSuccess: () -> Unit = {}) {
    if (studentIds.isEmpty()) {
      _uiState.update { it.copy(errorMessage = "يرجى تحديد طالب واحد على الأقل.") }
      return
    }
    if (startedAt.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى تحديد تاريخ التسجيل.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      val req = EnrollCircleStudentsRequest(studentIds, startedAt.trim(), reason.trim().ifEmpty { null })
      when (val res = repository.enrollCircleStudents(circleId, req)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message) }
          openCircleDetail(circleId)
          loadCircles()
          onSuccess()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun transferCircleStudent(circleId: Long, studentId: Long, targetCircleId: Long, startedAt: String, reason: String) {
    if (targetCircleId <= 0L || startedAt.isBlank()) {
      _uiState.update { it.copy(errorMessage = "اختر الحلقة الجديدة وتاريخ النقل.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      val req = TransferStudentRequest(targetCircleId, startedAt.trim(), reason.trim().ifEmpty { null })
      when (val res = repository.transferCircleStudent(circleId, studentId, req)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message) }
          openCircleDetail(circleId)
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun removeCircleStudent(circleId: Long, studentId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val res = repository.removeCircleStudent(circleId, studentId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message) }
          openCircleDetail(circleId)
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  // Courses
  fun loadCourses(query: String? = null) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingCourses = true, errorMessage = null) }
      when (val res = repository.getCourses(query)) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingCourses = false, courses = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingCourses = false, errorMessage = res.message) }
      }
    }
  }

  fun openCourseDetail(id: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingCourses = true, errorMessage = null) }
      when (val res = repository.getCourseDetail(id)) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingCourses = false, selectedCourseDetail = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingCourses = false, errorMessage = res.message) }
      }
    }
  }

  fun closeCourseDetail() {
    _uiState.update { it.copy(selectedCourseDetail = null) }
  }

  fun upsertCourse(
    editingId: Long?,
    name: String,
    description: String,
    trainerName: String,
    educationStage: String?,
    startsOn: String,
    endsOn: String,
    meetingCount: String,
    status: String,
    onSuccess: () -> Unit,
  ) {
    if (name.isBlank()) {
      _uiState.update { it.copy(errorMessage = "يرجى إدخال اسم الدورة.") }
      return
    }
    val req = CourseUpsertRequest(
      name = name.trim(),
      description = description.trim().ifEmpty { null },
      trainerName = trainerName.trim().ifEmpty { null },
      educationStage = educationStage?.ifBlank { null },
      startsOn = startsOn.trim().ifEmpty { null },
      endsOn = endsOn.trim().ifEmpty { null },
      meetingCount = meetingCount.toIntOrNull(),
      status = status,
    )
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      val res = if (editingId == null) repository.createCourse(req) else repository.updateCourse(editingId, req)
      when (res) {
        is ApiResult.Success -> {
          _uiState.update {
            it.copy(
              isSubmitting = false,
              successMessage = if (editingId == null) "تم إنشاء الدورة." else "تم تحديث الدورة.",
            )
          }
          loadCourses()
          loadDashboard()
          if (editingId != null) openCourseDetail(editingId)
          onSuccess()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun cancelCourse(id: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val res = repository.cancelCourse(id)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, selectedCourseDetail = null, successMessage = res.data.message) }
          loadCourses()
          loadDashboard()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun enrollCourseStudents(courseId: Long, studentIds: List<Long>, enrolledAt: String, onSuccess: () -> Unit = {}) {
    if (studentIds.isEmpty() || enrolledAt.isBlank()) {
      _uiState.update { it.copy(errorMessage = "حدد الطلاب وتاريخ التسجيل.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val res = repository.enrollCourseStudents(courseId, EnrollCourseStudentsRequest(studentIds, enrolledAt.trim()))) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message) }
          openCourseDetail(courseId)
          loadCourses()
          onSuccess()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  fun unenrollCourseStudent(courseId: Long, enrollmentId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
      when (val res = repository.unenrollCourseStudent(courseId, enrollmentId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(isSubmitting = false, successMessage = res.data.message) }
          openCourseDetail(courseId)
          loadCourses()
        }
        is ApiResult.Error -> _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
      }
    }
  }

  // Reports
  fun loadReports(from: String? = null, to: String? = null) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingReports = true, errorMessage = null) }
      when (val res = repository.getReports(from?.takeIf { it.isNotBlank() }, to?.takeIf { it.isNotBlank() })) {
        is ApiResult.Success -> _uiState.update { it.copy(isLoadingReports = false, reports = res.data) }
        is ApiResult.Error -> _uiState.update { it.copy(isLoadingReports = false, errorMessage = res.message) }
      }
    }
  }

  fun clearMessages() {
    _uiState.update { it.copy(errorMessage = null, successMessage = null) }
  }

  class Factory(private val repository: RattilRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      AdminViewModel(repository) as T
  }
}
