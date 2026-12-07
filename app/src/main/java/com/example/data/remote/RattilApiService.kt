package com.example.data.remote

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
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RattilApiService {

  // Auth
  @POST("auth/login")
  suspend fun login(@Body request: LoginRequest): LoginResponse

  @POST("auth/logout")
  suspend fun logout(): ApiMessageResponse

  @GET("auth/me")
  suspend fun me(): UserDto

  // Admin Dashboard & Reports
  @GET("admin/dashboard")
  suspend fun getAdminDashboard(): AdminDashboardDto

  @GET("admin/reports")
  suspend fun getReports(
    @Query("from") from: String? = null,
    @Query("to") to: String? = null,
  ): ReportsResponseDto

  // Admin Students
  @GET("admin/students")
  suspend fun getStudents(
    @Query("q") query: String? = null,
    @Query("stage") stage: String? = null,
  ): List<StudentDto>

  @GET("admin/students/trashed")
  suspend fun getTrashedStudents(): List<StudentDto>

  @POST("admin/students/{id}/restore")
  suspend fun restoreStudent(@Path("id") studentId: Long): ApiMessageResponse

  @GET("admin/students/{id}")
  suspend fun getStudentDetail(@Path("id") studentId: Long): StudentDetailResponse

  @POST("admin/students")
  suspend fun createStudent(@Body request: StudentUpsertRequest): StudentDto

  @PUT("admin/students/{id}")
  suspend fun updateStudent(
    @Path("id") studentId: Long,
    @Body request: StudentUpsertRequest,
  ): StudentDto

  @DELETE("admin/students/{id}")
  suspend fun archiveStudent(@Path("id") studentId: Long): ApiMessageResponse

  @POST("admin/students/{id}/messages")
  suspend fun sendStudentMessage(
    @Path("id") studentId: Long,
    @Body request: SendStudentMessageRequest,
  ): ApiMessageResponse

  // Admin Teachers
  @GET("admin/teachers")
  suspend fun getTeachers(@Query("q") query: String? = null): List<TeacherDto>

  @GET("admin/teachers/trashed")
  suspend fun getTrashedTeachers(): List<TeacherDto>

  @POST("admin/teachers/{id}/restore")
  suspend fun restoreTeacher(@Path("id") teacherId: Long): ApiMessageResponse

  @POST("admin/teachers")
  suspend fun createTeacher(@Body request: TeacherUpsertRequest): TeacherDto

  @PUT("admin/teachers/{id}")
  suspend fun updateTeacher(
    @Path("id") teacherId: Long,
    @Body request: TeacherUpsertRequest,
  ): TeacherDto

  @DELETE("admin/teachers/{id}")
  suspend fun archiveTeacher(@Path("id") teacherId: Long): ApiMessageResponse

  // Admin Circles
  @GET("admin/circles")
  suspend fun getCircles(
    @Query("q") query: String? = null,
    @Query("stage") stage: String? = null,
  ): List<CircleDto>

  @GET("admin/circles/{id}")
  suspend fun getCircleDetail(@Path("id") circleId: Long): CircleDetailDto

  @POST("admin/circles")
  suspend fun createCircle(@Body request: CircleUpsertRequest): CircleDto

  @PUT("admin/circles/{id}")
  suspend fun updateCircle(
    @Path("id") circleId: Long,
    @Body request: CircleUpsertRequest,
  ): CircleDto

  @DELETE("admin/circles/{id}")
  suspend fun deactivateCircle(@Path("id") circleId: Long): ApiMessageResponse

  @POST("admin/circles/{id}/enrollments")
  suspend fun enrollCircleStudents(
    @Path("id") circleId: Long,
    @Body request: EnrollCircleStudentsRequest,
  ): ApiMessageResponse

  @POST("admin/circles/{circleId}/students/{studentId}/transfer")
  suspend fun transferCircleStudent(
    @Path("circleId") circleId: Long,
    @Path("studentId") studentId: Long,
    @Body request: TransferStudentRequest,
  ): ApiMessageResponse

  @DELETE("admin/circles/{circleId}/students/{studentId}")
  suspend fun removeCircleStudent(
    @Path("circleId") circleId: Long,
    @Path("studentId") studentId: Long,
  ): ApiMessageResponse

  // Admin Courses
  @GET("admin/courses")
  suspend fun getCourses(@Query("q") query: String? = null): List<CourseDto>

  @GET("admin/courses/{id}")
  suspend fun getCourseDetail(@Path("id") courseId: Long): CourseDetailDto

  @POST("admin/courses")
  suspend fun createCourse(@Body request: CourseUpsertRequest): CourseDto

  @PUT("admin/courses/{id}")
  suspend fun updateCourse(
    @Path("id") courseId: Long,
    @Body request: CourseUpsertRequest,
  ): CourseDto

  @DELETE("admin/courses/{id}")
  suspend fun cancelCourse(@Path("id") courseId: Long): ApiMessageResponse

  @POST("admin/courses/{id}/enrollments")
  suspend fun enrollCourseStudents(
    @Path("id") courseId: Long,
    @Body request: EnrollCourseStudentsRequest,
  ): ApiMessageResponse

  @DELETE("admin/courses/{courseId}/enrollments/{enrollmentId}")
  suspend fun unenrollCourseStudent(
    @Path("courseId") courseId: Long,
    @Path("enrollmentId") enrollmentId: Long,
  ): ApiMessageResponse

  // Shared Attendance (Admin + Teacher)
  @GET("attendance")
  suspend fun getAttendanceSessions(): List<ClassSessionDto>

  @POST("attendance")
  suspend fun createAttendanceSession(@Body request: CreateSessionRequest): ClassSessionDto

  @GET("attendance/{id}")
  suspend fun getAttendanceSessionDetail(@Path("id") sessionId: Long): ClassSessionDetailDto

  @POST("attendance/{id}/approve")
  suspend fun approveAttendanceSession(
    @Path("id") sessionId: Long,
    @Body request: ApproveAttendanceRequest,
  ): ApiMessageResponse

  @POST("attendance/{id}/correct")
  suspend fun correctAttendanceSession(
    @Path("id") sessionId: Long,
    @Body request: CorrectAttendanceRequest,
  ): ApiMessageResponse

  @DELETE("attendance/{id}")
  suspend fun deleteDraftSession(@Path("id") sessionId: Long): ApiMessageResponse

  // Shared Memorization (Admin + Teacher)
  @GET("memorization")
  suspend fun getMemorizationRecords(): List<MemorizationRecordDto>

  @GET("memorization/options")
  suspend fun getMemorizationFormOptions(): MemorizationCreateFormOptionsDto

  @GET("memorization/previous")
  suspend fun getPreviousMemorization(
    @Query("student_id") studentId: Long,
    @Query("surah") surah: String,
  ): PreviousMemorizationResponse

  @POST("memorization")
  suspend fun createMemorizationRecord(@Body request: CreateMemorizationRequest): MemorizationRecordDto

  // Teacher Portal
  @GET("teacher/dashboard")
  suspend fun getTeacherDashboard(): TeacherDashboardDto

  @GET("teacher/circles/{id}")
  suspend fun getTeacherCircleDetail(@Path("id") circleId: Long): CircleDetailDto

  @GET("teacher/students/{id}")
  suspend fun getTeacherStudentDetail(@Path("id") studentId: Long): TeacherStudentDetailDto

  // Student Portal
  @GET("student/dashboard")
  suspend fun getStudentDashboard(): StudentDashboardDto

  @PUT("student/profile")
  suspend fun updateStudentProfile(@Body request: StudentProfileUpdateRequest): ApiMessageResponse

  @GET("student/notifications")
  suspend fun getStudentNotifications(): StudentNotificationsDto

  @POST("student/notifications/{id}/read")
  suspend fun markNotificationRead(@Path("id") messageId: Long): ApiMessageResponse
}
