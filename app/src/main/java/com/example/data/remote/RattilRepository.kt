package com.example.data.remote

import com.example.data.local.SessionManager
import com.example.data.model.AdminDashboardDto
import com.example.data.model.ApiMessageResponse
import com.example.data.model.ApproveAttendanceRequest
import com.example.data.model.CircleDetailDto
import com.example.data.model.CircleDto
import com.example.data.model.CircleUpsertRequest
import com.example.data.model.ClassSessionDetailDto
import com.example.data.model.ClassSessionDto
import com.example.data.model.CorrectAttendanceRequest
import com.example.data.model.CourseDetailDto
import com.example.data.model.CourseDto
import com.example.data.model.CourseUpsertRequest
import com.example.data.model.CreateMemorizationRequest
import com.example.data.model.CreateSessionRequest
import com.example.data.model.EnrollCircleStudentsRequest
import com.example.data.model.EnrollCourseStudentsRequest
import com.example.data.model.LaravelErrorResponse
import com.example.data.model.LoginRequest
import com.example.data.model.LoginResponse
import com.example.data.model.MemorizationCreateFormOptionsDto
import com.example.data.model.MemorizationRecordDto
import com.example.data.model.PreviousMemorizationResponse
import com.example.data.model.ReportsResponseDto
import com.example.data.model.SendStudentMessageRequest
import com.example.data.model.StudentDashboardDto
import com.example.data.model.StudentDetailResponse
import com.example.data.model.StudentDto
import com.example.data.model.StudentNotificationsDto
import com.example.data.model.StudentProfileUpdateRequest
import com.example.data.model.StudentUpsertRequest
import com.example.data.model.TeacherDashboardDto
import com.example.data.model.TeacherDto
import com.example.data.model.TeacherStudentDetailDto
import com.example.data.model.TeacherUpsertRequest
import com.example.data.model.TransferStudentRequest
import com.example.data.model.UserDto
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed class ApiResult<out T> {
  data class Success<T>(val data: T) : ApiResult<T>()
  data class Error(
    val message: String,
    val code: Int? = null,
    val kind: ApiErrorKind = if (code == null) ApiErrorKind.LOCAL else ApiErrorKind.HTTP,
  ) : ApiResult<Nothing>()
}

enum class ApiErrorKind { HTTP, NETWORK, LOCAL }

interface AuthRepository {
  suspend fun login(username: String, password: String): ApiResult<LoginResponse>
  suspend fun logout(): ApiResult<ApiMessageResponse>
  suspend fun refreshMe(): ApiResult<UserDto>
}

class RattilRepository(
  private val apiClient: RattilApiClient,
  private val sessionManager: SessionManager,
) : AuthRepository {
  private val api: RattilApiService get() = apiClient.apiService
  private val errorAdapter = apiClient.moshi.adapter(LaravelErrorResponse::class.java)

  private suspend fun <T> safeCall(block: suspend () -> T): ApiResult<T> {
    return try {
      ApiResult.Success(block())
    } catch (e: CancellationException) {
      throw e
    } catch (e: HttpException) {
      val code = e.code()
      val rawBody = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
      val parsed = rawBody?.let { runCatching { errorAdapter.fromJson(it) }.getOrNull() }
      val firstValidationError = parsed?.errors?.values?.firstOrNull()?.firstOrNull()
      val message = when {
        !firstValidationError.isNullOrBlank() -> firstValidationError
        !parsed?.message.isNullOrBlank() -> parsed.message
        code == 401 -> "اسم المستخدم أو كلمة المرور غير صحيحة، أو انتهت الجلسة."
        code == 403 -> "ليس لديك صلاحية لتنفيذ هذا الإجراء."
        code == 404 -> "السجل أو المسار المطلوب غير موجود على الخادم."
        code == 422 -> "يرجى التحقق من صحة البيانات المدخلة."
        code == 408 -> "استغرق الطلب وقتًا أطول من المتوقع. حاول مجددًا."
        code == 429 -> "تلقّى الخادم طلبات كثيرة. انتظر قليلًا ثم حاول مجددًا."
        code == 502 || code == 503 || code == 504 -> "الخادم غير متاح مؤقتًا. حاول مجددًا بعد قليل."
        code >= 500 -> "حدث خطأ في الخادم. حاول مجددًا لاحقًا."
        else -> "تعذر إتمام الطلب (رمز الاستجابة: $code)."
      }
      ApiResult.Error(message, code, ApiErrorKind.HTTP)
    } catch (e: UnknownHostException) {
      ApiResult.Error("تعذر الوصول إلى خادم المنصة. تحقق من اتصال الإنترنت أو رابط الخادم.", kind = ApiErrorKind.NETWORK)
    } catch (e: ConnectException) {
      ApiResult.Error("تعذر الاتصال بالخادم. تأكد من تشغيل خادم Laravel وصحة الرابط.", kind = ApiErrorKind.NETWORK)
    } catch (e: SocketTimeoutException) {
      ApiResult.Error("انتهت مهلة الاتصال بالخادم. حاول مجدداً.", kind = ApiErrorKind.NETWORK)
    } catch (e: IOException) {
      ApiResult.Error("حدث خطأ في الشبكة. تحقق من الاتصال بالإنترنت.", kind = ApiErrorKind.NETWORK)
    } catch (_: Exception) {
      ApiResult.Error("حدث خطأ غير متوقع أثناء معالجة الطلب. حاول مجددًا.", kind = ApiErrorKind.LOCAL)
    }
  }

  override suspend fun login(username: String, password: String): ApiResult<LoginResponse> {
    val result = safeCall { api.login(LoginRequest(username.trim(), password)) }
    if (result is ApiResult.Success) {
      try {
        sessionManager.saveSession(result.data.token, result.data.user)
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        return ApiResult.Error("تعذر حفظ الجلسة بأمان على هذا الجهاز.", kind = ApiErrorKind.LOCAL)
      }
    }
    return result
  }

  override suspend fun logout(): ApiResult<ApiMessageResponse> {
    val result = safeCall { api.logout() }
    sessionManager.clearSession()
    return result
  }

  override suspend fun refreshMe(): ApiResult<UserDto> {
    val result = safeCall { api.me() }
    if (result is ApiResult.Success) {
      try {
        sessionManager.updateUser(result.data)
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        return ApiResult.Error("تعذر حفظ بيانات المستخدم على هذا الجهاز.", kind = ApiErrorKind.LOCAL)
      }
    }
    return result
  }

  // Admin
  suspend fun getAdminDashboard(): ApiResult<AdminDashboardDto> = safeCall { api.getAdminDashboard() }
  suspend fun getReports(from: String?, to: String?): ApiResult<ReportsResponseDto> = safeCall { api.getReports(from, to) }

  suspend fun getStudents(query: String?, stage: String?): ApiResult<List<StudentDto>> =
    safeCall { api.getStudents(query?.takeIf { it.isNotBlank() }, stage?.takeIf { it.isNotBlank() }) }

  suspend fun getTrashedStudents(): ApiResult<List<StudentDto>> = safeCall { api.getTrashedStudents() }
  suspend fun restoreStudent(id: Long): ApiResult<ApiMessageResponse> = safeCall { api.restoreStudent(id) }
  suspend fun getStudentDetail(id: Long): ApiResult<StudentDetailResponse> = safeCall { api.getStudentDetail(id) }
  suspend fun createStudent(request: StudentUpsertRequest): ApiResult<StudentDto> = safeCall { api.createStudent(request) }
  suspend fun updateStudent(id: Long, request: StudentUpsertRequest): ApiResult<StudentDto> = safeCall { api.updateStudent(id, request) }
  suspend fun archiveStudent(id: Long): ApiResult<ApiMessageResponse> = safeCall { api.archiveStudent(id) }
  suspend fun sendStudentMessage(id: Long, title: String, body: String): ApiResult<ApiMessageResponse> =
    safeCall { api.sendStudentMessage(id, SendStudentMessageRequest(title, body)) }

  suspend fun getTeachers(query: String?): ApiResult<List<TeacherDto>> =
    safeCall { api.getTeachers(query?.takeIf { it.isNotBlank() }) }

  suspend fun getTrashedTeachers(): ApiResult<List<TeacherDto>> = safeCall { api.getTrashedTeachers() }
  suspend fun restoreTeacher(id: Long): ApiResult<ApiMessageResponse> = safeCall { api.restoreTeacher(id) }
  suspend fun createTeacher(request: TeacherUpsertRequest): ApiResult<TeacherDto> = safeCall { api.createTeacher(request) }
  suspend fun updateTeacher(id: Long, request: TeacherUpsertRequest): ApiResult<TeacherDto> = safeCall { api.updateTeacher(id, request) }
  suspend fun archiveTeacher(id: Long): ApiResult<ApiMessageResponse> = safeCall { api.archiveTeacher(id) }

  suspend fun getCircles(query: String?, stage: String?): ApiResult<List<CircleDto>> =
    safeCall { api.getCircles(query?.takeIf { it.isNotBlank() }, stage?.takeIf { it.isNotBlank() }) }

  suspend fun getCircleDetail(id: Long): ApiResult<CircleDetailDto> = safeCall { api.getCircleDetail(id) }
  suspend fun createCircle(request: CircleUpsertRequest): ApiResult<CircleDto> = safeCall { api.createCircle(request) }
  suspend fun updateCircle(id: Long, request: CircleUpsertRequest): ApiResult<CircleDto> = safeCall { api.updateCircle(id, request) }
  suspend fun deactivateCircle(id: Long): ApiResult<ApiMessageResponse> = safeCall { api.deactivateCircle(id) }
  suspend fun enrollCircleStudents(circleId: Long, request: EnrollCircleStudentsRequest): ApiResult<ApiMessageResponse> =
    safeCall { api.enrollCircleStudents(circleId, request) }

  suspend fun transferCircleStudent(circleId: Long, studentId: Long, request: TransferStudentRequest): ApiResult<ApiMessageResponse> =
    safeCall { api.transferCircleStudent(circleId, studentId, request) }

  suspend fun removeCircleStudent(circleId: Long, studentId: Long): ApiResult<ApiMessageResponse> =
    safeCall { api.removeCircleStudent(circleId, studentId) }

  suspend fun getCourses(query: String?): ApiResult<List<CourseDto>> =
    safeCall { api.getCourses(query?.takeIf { it.isNotBlank() }) }

  suspend fun getCourseDetail(id: Long): ApiResult<CourseDetailDto> = safeCall { api.getCourseDetail(id) }
  suspend fun createCourse(request: CourseUpsertRequest): ApiResult<CourseDto> = safeCall { api.createCourse(request) }
  suspend fun updateCourse(id: Long, request: CourseUpsertRequest): ApiResult<CourseDto> = safeCall { api.updateCourse(id, request) }
  suspend fun cancelCourse(id: Long): ApiResult<ApiMessageResponse> = safeCall { api.cancelCourse(id) }
  suspend fun enrollCourseStudents(courseId: Long, request: EnrollCourseStudentsRequest): ApiResult<ApiMessageResponse> =
    safeCall { api.enrollCourseStudents(courseId, request) }

  suspend fun unenrollCourseStudent(courseId: Long, enrollmentId: Long): ApiResult<ApiMessageResponse> =
    safeCall { api.unenrollCourseStudent(courseId, enrollmentId) }

  // Attendance & Memorization
  suspend fun getAttendanceSessions(): ApiResult<List<ClassSessionDto>> = safeCall { api.getAttendanceSessions() }
  suspend fun createAttendanceSession(circleId: Long, sessionDate: String): ApiResult<ClassSessionDto> =
    safeCall { api.createAttendanceSession(CreateSessionRequest(circleId, sessionDate)) }

  suspend fun getAttendanceSessionDetail(id: Long): ApiResult<ClassSessionDetailDto> = safeCall { api.getAttendanceSessionDetail(id) }
  suspend fun approveAttendance(sessionId: Long, attendance: Map<String, String>): ApiResult<ApiMessageResponse> =
    safeCall { api.approveAttendanceSession(sessionId, ApproveAttendanceRequest(attendance)) }

  suspend fun correctAttendance(sessionId: Long, attendance: Map<String, String>, reason: String): ApiResult<ApiMessageResponse> =
    safeCall { api.correctAttendanceSession(sessionId, CorrectAttendanceRequest(attendance, reason)) }

  suspend fun deleteDraftSession(sessionId: Long): ApiResult<ApiMessageResponse> = safeCall { api.deleteDraftSession(sessionId) }

  suspend fun getMemorizationRecords(): ApiResult<List<MemorizationRecordDto>> = safeCall { api.getMemorizationRecords() }
  suspend fun getMemorizationFormOptions(): ApiResult<MemorizationCreateFormOptionsDto> = safeCall { api.getMemorizationFormOptions() }
  suspend fun getPreviousMemorization(studentId: Long, surah: String): ApiResult<PreviousMemorizationResponse> =
    safeCall { api.getPreviousMemorization(studentId, surah) }

  suspend fun createMemorizationRecord(request: CreateMemorizationRequest): ApiResult<MemorizationRecordDto> =
    safeCall { api.createMemorizationRecord(request) }

  // Teacher
  suspend fun getTeacherDashboard(): ApiResult<TeacherDashboardDto> = safeCall { api.getTeacherDashboard() }
  suspend fun getTeacherCircleDetail(id: Long): ApiResult<CircleDetailDto> = safeCall { api.getTeacherCircleDetail(id) }
  suspend fun getTeacherStudentDetail(id: Long): ApiResult<TeacherStudentDetailDto> = safeCall { api.getTeacherStudentDetail(id) }

  // Student
  suspend fun getStudentDashboard(): ApiResult<StudentDashboardDto> = safeCall { api.getStudentDashboard() }
  suspend fun updateStudentProfile(request: StudentProfileUpdateRequest): ApiResult<ApiMessageResponse> =
    safeCall { api.updateStudentProfile(request) }

  suspend fun getStudentNotifications(): ApiResult<StudentNotificationsDto> = safeCall { api.getStudentNotifications() }
  suspend fun markNotificationRead(id: Long): ApiResult<ApiMessageResponse> = safeCall { api.markNotificationRead(id) }
}
