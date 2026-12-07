package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

enum class UserRole(val raw: String, val arabicTitle: String) {
  ADMIN("admin", "إدارة المركز"),
  TEACHER("teacher", "مساحة المحفّظ"),
  STUDENT("student", "مساحة الطالب");

  companion object {
    fun fromRaw(raw: String?): UserRole =
      entries.firstOrNull { it.raw == raw?.lowercase() } ?: STUDENT
  }
}

@JsonClass(generateAdapter = true)
data class UserDto(
  val id: Long,
  val name: String,
  val username: String,
  val role: String,
  @Json(name = "is_active") val isActive: Boolean = true,
  @Json(name = "student_id") val studentId: Long? = null,
  @Json(name = "teacher_id") val teacherId: Long? = null,
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
  val username: String,
  val password: String,
  @Json(name = "device_name") val deviceName: String = "rattil-android",
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
  val token: String,
  val user: UserDto,
  @Json(name = "expires_at") val expiresAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class ApiMessageResponse(
  val message: String,
)

@JsonClass(generateAdapter = true)
data class LaravelErrorResponse(
  val message: String? = null,
  val errors: Map<String, List<String>>? = null,
)

@JsonClass(generateAdapter = true)
data class AdminDashboardDto(
  @Json(name = "student_count") val studentCount: Int = 0,
  @Json(name = "teacher_count") val teacherCount: Int = 0,
  @Json(name = "circle_count") val circleCount: Int = 0,
  @Json(name = "course_count") val courseCount: Int = 0,
)

@JsonClass(generateAdapter = true)
data class StudentDto(
  val id: Long,
  @Json(name = "user_id") val userId: Long = 0,
  val name: String,
  val username: String,
  @Json(name = "is_active") val isActive: Boolean = true,
  val phone: String? = null,
  @Json(name = "guardian_phone") val guardianPhone: String? = null,
  @Json(name = "guardian_phone_country_code") val guardianPhoneCountryCode: String = "+970",
  @Json(name = "guardian_whatsapp_url") val guardianWhatsappUrl: String? = null,
  @Json(name = "education_stage") val educationStage: String? = null,
  @Json(name = "current_surah") val currentSurah: String? = null,
  @Json(name = "current_ayah") val currentAyah: Int? = null,
  @Json(name = "tested_juz") val testedJuz: List<Int> = emptyList(),
  @Json(name = "birth_date") val birthDate: String? = null,
  val age: Int? = null,
  val address: String? = null,
  val school: String? = null,
  val grade: String? = null,
  val notes: String? = null,
  @Json(name = "active_circle_id") val activeCircleId: Long? = null,
  @Json(name = "active_circle_name") val activeCircleName: String? = null,
  @Json(name = "deleted_at") val deletedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class StudentUpsertRequest(
  val name: String? = null,
  val username: String,
  val password: String? = null,
  val phone: String? = null,
  @Json(name = "guardian_phone") val guardianPhone: String? = null,
  @Json(name = "guardian_phone_country_code") val guardianPhoneCountryCode: String? = null,
  @Json(name = "birth_date") val birthDate: String? = null,
  val address: String? = null,
  val school: String? = null,
  val grade: String? = null,
  @Json(name = "education_stage") val educationStage: String? = null,
  @Json(name = "current_surah") val currentSurah: String? = null,
  @Json(name = "current_ayah") val currentAyah: Int? = null,
  @Json(name = "tested_juz") val testedJuz: List<Int> = emptyList(),
  val notes: String? = null,
  @Json(name = "is_active") val isActive: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class StudentProfileUpdateRequest(
  val name: String,
  @Json(name = "birth_date") val birthDate: String,
  val address: String,
  val school: String,
  val grade: String,
  val phone: String? = null,
  @Json(name = "guardian_phone") val guardianPhone: String,
  @Json(name = "guardian_phone_country_code") val guardianPhoneCountryCode: String,
)

@JsonClass(generateAdapter = true)
data class StudentMessageDto(
  val id: Long,
  @Json(name = "student_id") val studentId: Long = 0,
  @Json(name = "sender_name") val senderName: String? = null,
  val title: String,
  val body: String,
  @Json(name = "read_at") val readAt: String? = null,
  @Json(name = "created_at") val createdAt: String = "",
)

@JsonClass(generateAdapter = true)
data class SendStudentMessageRequest(
  val title: String,
  val body: String,
)

@JsonClass(generateAdapter = true)
data class StudentDetailResponse(
  val student: StudentDto,
  val messages: List<StudentMessageDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class TeacherDto(
  val id: Long,
  @Json(name = "user_id") val userId: Long = 0,
  val name: String,
  val username: String,
  @Json(name = "is_active") val isActive: Boolean = true,
  val phone: String? = null,
  val qualification: String? = null,
  val notes: String? = null,
  @Json(name = "circle_names") val circleNames: List<String> = emptyList(),
  @Json(name = "deleted_at") val deletedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class TeacherUpsertRequest(
  val name: String,
  val username: String,
  val password: String? = null,
  val phone: String? = null,
  val qualification: String? = null,
  val notes: String? = null,
  @Json(name = "is_active") val isActive: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class CircleDto(
  val id: Long,
  val name: String,
  @Json(name = "teacher_id") val teacherId: Long? = null,
  @Json(name = "teacher_name") val teacherName: String? = null,
  @Json(name = "education_stage") val educationStage: String? = null,
  @Json(name = "study_days") val studyDays: String? = null,
  @Json(name = "is_active") val isActive: Boolean = true,
  val notes: String? = null,
  @Json(name = "active_students_count") val activeStudentsCount: Int = 0,
)

@JsonClass(generateAdapter = true)
data class CircleUpsertRequest(
  val name: String,
  @Json(name = "teacher_id") val teacherId: Long? = null,
  @Json(name = "education_stage") val educationStage: String? = null,
  @Json(name = "study_days") val studyDays: List<String> = emptyList(),
  val notes: String? = null,
  @Json(name = "is_active") val isActive: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class CircleEnrollmentDto(
  val id: Long,
  @Json(name = "student_id") val studentId: Long,
  @Json(name = "student_name") val studentName: String,
  @Json(name = "student_username") val studentUsername: String = "",
  @Json(name = "student_phone") val studentPhone: String? = null,
  @Json(name = "education_stage") val educationStage: String? = null,
  @Json(name = "started_at") val startedAt: String = "",
  @Json(name = "ended_at") val endedAt: String? = null,
  val status: String = "active",
)

@JsonClass(generateAdapter = true)
data class CircleTransferDto(
  val id: Long,
  @Json(name = "student_name") val studentName: String,
  @Json(name = "from_circle_name") val fromCircleName: String? = null,
  @Json(name = "to_circle_name") val toCircleName: String,
  @Json(name = "transferred_at") val transferredAt: String = "",
  val reason: String? = null,
)

@JsonClass(generateAdapter = true)
data class CircleDetailDto(
  val circle: CircleDto,
  val enrollments: List<CircleEnrollmentDto> = emptyList(),
  @Json(name = "available_students") val availableStudents: List<StudentDto> = emptyList(),
  @Json(name = "transfer_circles") val transferCircles: List<CircleDto> = emptyList(),
  val transfers: List<CircleTransferDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class EnrollCircleStudentsRequest(
  @Json(name = "student_ids") val studentIds: List<Long>,
  @Json(name = "started_at") val startedAt: String,
  val reason: String? = null,
)

@JsonClass(generateAdapter = true)
data class TransferStudentRequest(
  @Json(name = "target_circle_id") val targetCircleId: Long,
  @Json(name = "started_at") val startedAt: String,
  val reason: String? = null,
)

@JsonClass(generateAdapter = true)
data class CourseDto(
  val id: Long,
  val name: String,
  val description: String? = null,
  @Json(name = "trainer_name") val trainerName: String? = null,
  @Json(name = "education_stage") val educationStage: String? = null,
  @Json(name = "starts_on") val startsOn: String? = null,
  @Json(name = "ends_on") val endsOn: String? = null,
  @Json(name = "meeting_count") val meetingCount: Int? = null,
  val status: String = "planned",
  @Json(name = "enrollments_count") val enrollmentsCount: Int = 0,
)

@JsonClass(generateAdapter = true)
data class CourseUpsertRequest(
  val name: String,
  val description: String? = null,
  @Json(name = "trainer_name") val trainerName: String? = null,
  @Json(name = "education_stage") val educationStage: String? = null,
  @Json(name = "starts_on") val startsOn: String? = null,
  @Json(name = "ends_on") val endsOn: String? = null,
  @Json(name = "meeting_count") val meetingCount: Int? = null,
  val status: String = "planned",
)

@JsonClass(generateAdapter = true)
data class CourseEnrollmentDto(
  val id: Long,
  @Json(name = "course_id") val courseId: Long = 0,
  @Json(name = "course_name") val courseName: String = "",
  @Json(name = "student_id") val studentId: Long = 0,
  @Json(name = "student_name") val studentName: String = "",
  @Json(name = "enrolled_at") val enrolledAt: String = "",
  val status: String = "active",
)

@JsonClass(generateAdapter = true)
data class CourseDetailDto(
  val course: CourseDto,
  val enrollments: List<CourseEnrollmentDto> = emptyList(),
  @Json(name = "available_students") val availableStudents: List<StudentDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class EnrollCourseStudentsRequest(
  @Json(name = "student_ids") val studentIds: List<Long>,
  @Json(name = "enrolled_at") val enrolledAt: String,
)

@JsonClass(generateAdapter = true)
data class ClassSessionDto(
  val id: Long,
  @Json(name = "circle_id") val circleId: Long,
  @Json(name = "circle_name") val circleName: String = "",
  @Json(name = "teacher_name") val teacherName: String? = null,
  @Json(name = "session_date") val sessionDate: String,
  val status: String = "draft",
  @Json(name = "approved_by_name") val approvedByName: String? = null,
  @Json(name = "approved_at") val approvedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class AttendanceAdjustmentDto(
  val id: Long,
  @Json(name = "old_status") val oldStatus: String,
  @Json(name = "new_status") val newStatus: String,
  val reason: String,
  @Json(name = "editor_name") val editorName: String = "",
  @Json(name = "created_at") val createdAt: String = "",
)

@JsonClass(generateAdapter = true)
data class AttendanceRecordDto(
  val id: Long,
  @Json(name = "class_session_id") val classSessionId: Long = 0,
  @Json(name = "student_id") val studentId: Long = 0,
  @Json(name = "student_name") val studentName: String = "",
  @Json(name = "circle_name") val circleName: String = "",
  @Json(name = "session_date") val sessionDate: String = "",
  val status: String,
  val note: String? = null,
  val adjustments: List<AttendanceAdjustmentDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ClassSessionDetailDto(
  val session: ClassSessionDto,
  val students: List<StudentDto> = emptyList(),
  val records: List<AttendanceRecordDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CreateSessionRequest(
  @Json(name = "circle_id") val circleId: Long,
  @Json(name = "session_date") val sessionDate: String,
)

@JsonClass(generateAdapter = true)
data class ApproveAttendanceRequest(
  val attendance: Map<String, String>,
)

@JsonClass(generateAdapter = true)
data class CorrectAttendanceRequest(
  val attendance: Map<String, String>,
  val reason: String,
)

@JsonClass(generateAdapter = true)
data class MemorizationRecordDto(
  val id: Long,
  @Json(name = "student_id") val studentId: Long = 0,
  @Json(name = "student_name") val studentName: String = "",
  @Json(name = "teacher_id") val teacherId: Long = 0,
  @Json(name = "teacher_name") val teacherName: String = "",
  @Json(name = "circle_id") val circleId: Long? = null,
  @Json(name = "circle_name") val circleName: String? = null,
  @Json(name = "recited_at") val recitedAt: String,
  @Json(name = "record_type") val recordType: String = "memorization",
  val surah: String,
  @Json(name = "from_ayah") val fromAyah: Int,
  @Json(name = "to_ayah") val toAyah: Int,
  val amount: String? = null,
  val notes: String? = null,
)

@JsonClass(generateAdapter = true)
data class CreateMemorizationRequest(
  @Json(name = "student_id") val studentId: Long,
  @Json(name = "circle_id") val circleId: Long? = null,
  @Json(name = "teacher_id") val teacherId: Long? = null,
  @Json(name = "recited_at") val recitedAt: String,
  @Json(name = "record_type") val recordType: String,
  val surah: String,
  @Json(name = "from_ayah") val fromAyah: Int,
  @Json(name = "to_ayah") val toAyah: Int,
  val amount: String? = null,
  val notes: String? = null,
)

@JsonClass(generateAdapter = true)
data class CurrentPositionDto(
  val surah: String? = null,
  val ayah: Int? = null,
)

@JsonClass(generateAdapter = true)
data class MemorizationRangeDto(
  val from: Int,
  val to: Int,
  val date: String,
)

@JsonClass(generateAdapter = true)
data class PreviousMemorizationResponse(
  @Json(name = "current_position") val currentPosition: CurrentPositionDto? = null,
  val ranges: List<MemorizationRangeDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ReportTotalsDto(
  val sessions: Int = 0,
  val records: Int = 0,
  val present: Int = 0,
  val absent: Int = 0,
  @Json(name = "memorization_count") val memorizationCount: Int = 0,
)

@JsonClass(generateAdapter = true)
data class StudentAttendanceSummaryDto(
  val id: Long,
  val name: String,
  val total: Int = 0,
  val present: Int = 0,
  val absent: Int = 0,
)

@JsonClass(generateAdapter = true)
data class ReportsResponseDto(
  val from: String,
  val to: String,
  val totals: ReportTotalsDto,
  val students: List<StudentAttendanceSummaryDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class TeacherDashboardDto(
  val circles: List<CircleDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class TeacherStudentDetailDto(
  val profile: StudentDto,
  val attendance: List<AttendanceRecordDto> = emptyList(),
  val memorization: List<MemorizationRecordDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class StudentDashboardDto(
  val student: StudentDto? = null,
  @Json(name = "unread_notifications_count") val unreadNotificationsCount: Int = 0,
  @Json(name = "active_circle") val activeCircle: CircleDto? = null,
  @Json(name = "present_count") val presentCount: Int = 0,
  @Json(name = "absent_count") val absentCount: Int = 0,
  @Json(name = "attendance_records") val attendanceRecords: List<AttendanceRecordDto> = emptyList(),
  @Json(name = "memorization_records") val memorizationRecords: List<MemorizationRecordDto> = emptyList(),
  @Json(name = "course_enrollments") val courseEnrollments: List<CourseEnrollmentDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class StudentNotificationsDto(
  @Json(name = "unread_count") val unreadCount: Int = 0,
  val messages: List<StudentMessageDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class MemorizationCreateFormOptionsDto(
  val circles: List<CircleDto> = emptyList(),
  val students: List<StudentDto> = emptyList(),
  val teachers: List<TeacherDto> = emptyList(),
)
