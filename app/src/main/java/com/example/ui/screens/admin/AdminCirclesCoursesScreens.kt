package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import com.example.ui.components.RattilPrimaryButton
import com.example.ui.components.RattilSecondaryButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RattilTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CircleDetailDto
import com.example.data.model.CircleDto
import com.example.data.model.CircleEnrollmentDto
import com.example.data.model.CourseDetailDto
import com.example.data.model.CourseDto
import com.example.data.model.TeacherDto
import com.example.domain.QuranCatalog
import com.example.ui.components.PillTone
import com.example.ui.components.RattilDropdownField
import com.example.ui.components.RattilEmptyView
import com.example.ui.components.RattilErrorView
import com.example.ui.components.RattilLoadingView
import com.example.ui.components.RattilSearchField
import com.example.ui.components.RattilSectionCard
import com.example.ui.components.RattilStatCard
import com.example.ui.components.RattilStatusPill
import com.example.ui.components.StageFilterRow
import com.example.ui.theme.RattilError
import com.example.ui.theme.RattilGold
import com.example.ui.theme.RattilOnGold
import com.example.ui.viewmodel.AdminUiState
import com.example.ui.viewmodel.AdminViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun todayDateStr(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

@Composable
fun AdminCirclesScreen(
  viewModel: AdminViewModel,
  uiState: AdminUiState,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedStage by rememberSaveable { mutableStateOf<String?>(null) }
  var editingCircle by remember { mutableStateOf<CircleDto?>(null) }
  var creatingNew by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.loadCircles()
    if (uiState.teachers.isEmpty()) viewModel.loadTeachers()
  }

  if (creatingNew || editingCircle != null) {
    LaunchedEffect(Unit) {
      viewModel.loadTeachers()
    }
    BackHandler { creatingNew = false; editingCircle = null }
    CircleFormView(
      existing = editingCircle,
      teachers = uiState.teachers,
      isSubmitting = uiState.isSubmitting,
      onBack = { creatingNew = false; editingCircle = null },
      onSubmit = { name, teacherId, stage, days, notes, active ->
        viewModel.upsertCircle(editingCircle?.id, name, teacherId, stage, days, notes, active) {
          creatingNew = false
          editingCircle = null
        }
      },
    )
    return
  }

  val detail = uiState.selectedCircleDetail
  if (detail != null) {
    BackHandler { viewModel.closeCircleDetail() }
    AdminCircleDetailView(
      detail = detail,
      isSubmitting = uiState.isSubmitting,
      onBack = viewModel::closeCircleDetail,
      onEdit = { editingCircle = detail.circle },
      onDeactivate = { viewModel.deactivateCircle(detail.circle.id) },
      onEnroll = { ids, startedAt, reason, onDone -> viewModel.enrollCircleStudents(detail.circle.id, ids, startedAt, reason, onDone) },
      onTransfer = { studentId, targetId, startedAt, reason ->
        viewModel.transferCircleStudent(detail.circle.id, studentId, targetId, startedAt, reason)
      },
      onRemove = { studentId -> viewModel.removeCircleStudent(detail.circle.id, studentId) },
    )
    return
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("الحلقات", style = MaterialTheme.typography.titleLarge)
        RattilPrimaryButton(
          onClick = { creatingNew = true },
          colors = ButtonDefaults.buttonColors(containerColor = RattilGold, contentColor = RattilOnGold),
          modifier = Modifier.testTag("add_circle_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("إنشاء حلقة")
        }
      }
    }

    item {
      RattilSearchField(
        value = searchQuery,
        onValueChange = { searchQuery = it; viewModel.loadCircles(it, selectedStage) },
        placeholder = "ابحث باسم الحلقة",
      )
    }

    item {
      StageFilterRow(
        selectedStage = selectedStage,
        onSelectStage = { selectedStage = it; viewModel.loadCircles(searchQuery, it) },
      )
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RattilStatCard(
          title = "نتائج الحلقات",
          value = uiState.circles.size.toString(),
          icon = Icons.Filled.Groups,
          accentColor = MaterialTheme.colorScheme.primary,
          accentBackground = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.weight(1f),
        )
        RattilStatCard(
          title = "نشطة",
          value = uiState.circles.count { it.isActive }.toString(),
          icon = Icons.Filled.Groups,
          accentColor = com.example.ui.theme.RattilSuccess,
          accentBackground = com.example.ui.theme.RattilSuccessBg,
          modifier = Modifier.weight(1f),
        )
      }
    }

    if (uiState.isLoadingCircles && uiState.circles.isEmpty()) {
      item { RattilLoadingView() }
    } else if (uiState.errorMessage != null && uiState.circles.isEmpty()) {
      item { RattilErrorView(message = uiState.errorMessage, onRetry = { viewModel.loadCircles(searchQuery, selectedStage) }) }
    } else if (uiState.circles.isEmpty()) {
      item {
        RattilEmptyView(
          title = "لا توجد حلقات بعد",
          subtitle = "أنشئ حلقة وحدد المحفّظ والطلاب.",
        )
      }
    } else {
      items(uiState.circles, key = { it.id }) { circle ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.openCircleDetail(circle.id) }
            .testTag("admin_circle_card_${circle.id}"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(circle.name, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "${QuranCatalog.stageLabel(circle.educationStage)} · المحفّظ: ${circle.teacherName ?: "غير مسندة"} · ${circle.activeStudentsCount} طالب",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (!circle.studyDays.isNullOrBlank()) {
                Text(circle.studyDays, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
              }
            }
            RattilStatusPill(
              text = if (circle.isActive) "نشطة" else "متوقفة",
              tone = if (circle.isActive) PillTone.SUCCESS else PillTone.NEUTRAL,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CircleFormView(
  existing: CircleDto?,
  teachers: List<TeacherDto>,
  isSubmitting: Boolean,
  onBack: () -> Unit,
  onSubmit: (String, Long?, String?, List<String>, String, Boolean) -> Unit,
) {
  val isEditing = existing != null
  var name by rememberSaveable { mutableStateOf(existing?.name.orEmpty()) }
  var teacherId by rememberSaveable { mutableStateOf(existing?.teacherId) }
  var stage by rememberSaveable { mutableStateOf(existing?.educationStage.orEmpty()) }
  val selectedDays = remember {
    mutableStateListOf<String>().apply {
      existing?.studyDays?.split("،", ",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.let { addAll(it) }
    }
  }
  var notes by rememberSaveable { mutableStateOf(existing?.notes.orEmpty()) }
  var isActive by rememberSaveable { mutableStateOf(existing?.isActive ?: true) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    RattilSecondaryButton(onClick = onBack) {
      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("رجوع")
    }
    RattilSectionCard(title = if (isEditing) "تعديل الحلقة" else "إنشاء حلقة جديدة") {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RattilTextField(value = name, onValueChange = { name = it }, label = { Text("اسم الحلقة *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilDropdownField(
          label = "المرحلة الدراسية",
          selectedLabel = if (stage.isBlank()) "غير محددة" else QuranCatalog.stageLabel(stage),
          options = listOf("" to "غير محددة") + QuranCatalog.educationStages,
          onSelect = { stage = it },
        )
        RattilDropdownField(
          label = "المحفّظ المسؤول",
          selectedLabel = teachers.firstOrNull { it.id == teacherId }?.name ?: "غير مسندة",
          options = listOf(0L to "غير مسندة") + teachers.filter { it.isActive }.map { it.id to it.name },
          onSelect = { teacherId = if (it == 0L) null else it },
        )
        Text("أيام التحفيظ:", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          QuranCatalog.weekDays.forEach { day ->
            val checked = selectedDays.contains(day)
            FilterChip(
              selected = checked,
              onClick = { if (checked) selectedDays.remove(day) else selectedDays.add(day) },
              label = { Text(day) },
            )
          }
        }
        RattilTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظات") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text("الحلقة نشطة")
          Switch(checked = isActive, onCheckedChange = { isActive = it })
        }
        RattilPrimaryButton(
          onClick = { onSubmit(name, teacherId, stage.ifBlank { null }, selectedDays.toList(), notes, isActive) },
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_circle_button"),
        ) { Text("حفظ الحلقة", fontWeight = FontWeight.Bold) }
      }
    }
  }
}

@Composable
private fun AdminCircleDetailView(
  detail: CircleDetailDto,
  isSubmitting: Boolean,
  onBack: () -> Unit,
  onEdit: () -> Unit,
  onDeactivate: () -> Unit,
  onEnroll: (List<Long>, String, String, () -> Unit) -> Unit,
  onTransfer: (Long, Long, String, String) -> Unit,
  onRemove: (Long) -> Unit,
) {
  val circle = detail.circle
  val selectedIds = remember(detail.circle.id, detail.availableStudents) { mutableStateListOf<Long>() }
  var studentFilter by rememberSaveable { mutableStateOf("") }
  var startedAt by rememberSaveable { mutableStateOf(todayDateStr()) }
  var enrollReason by rememberSaveable { mutableStateOf("") }
  var transferTarget by remember { mutableStateOf<CircleEnrollmentDto?>(null) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RattilSecondaryButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("الحلقات")
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (circle.isActive) {
          RattilSecondaryButton(onClick = onDeactivate) { Text("إيقاف", color = RattilError) }
        }
        RattilPrimaryButton(onClick = onEdit) {
          Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("تعديل")
        }
      }
    }

    RattilSectionCard(
      title = circle.name,
      trailingAction = {
        RattilStatusPill(
          text = if (circle.isActive) "نشطة" else "متوقفة",
          tone = if (circle.isActive) PillTone.SUCCESS else PillTone.NEUTRAL,
        )
      },
    ) {
      Text(
        text = "${QuranCatalog.stageLabel(circle.educationStage)} · المحفّظ: ${circle.teacherName ?: "غير مسندة"}",
        style = MaterialTheme.typography.bodySmall,
      )
      Text(
        text = "أيام التحفيظ: ${circle.studyDays?.ifBlank { null } ?: "غير محددة"}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    // Enrolled students
    RattilSectionCard(title = "الطلاب المسجلون الآن (${detail.enrollments.size})") {
      if (detail.enrollments.isEmpty()) {
        Text("لا يوجد طلاب مسجلون في الحلقة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else {
        detail.enrollments.forEachIndexed { idx, enrollment ->
          if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(enrollment.studentName, style = MaterialTheme.typography.titleSmall)
              Text(
                "${enrollment.studentUsername} · منذ ${enrollment.startedAt}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              if (detail.transferCircles.isNotEmpty()) {
                RattilSecondaryButton(onClick = { transferTarget = enrollment }) {
                  Icon(Icons.Filled.SwapHoriz, contentDescription = "نقل", modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(2.dp))
                  Text("نقل")
                }
              }
              RattilSecondaryButton(onClick = { onRemove(enrollment.studentId) }) {
                Text("إزالة", color = RattilError)
              }
            }
          }
        }
      }
    }

    // Bulk enroll available students
    if (circle.isActive) {
      RattilSectionCard(title = "تسجيل طلاب في الحلقة") {
        if (detail.availableStudents.isEmpty()) {
          Text("لا يوجد طلاب غير مسجلين متاحون لهذه الحلقة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
          RattilSearchField(
            value = studentFilter,
            onValueChange = { studentFilter = it },
            placeholder = "ابحث عن طالب لإضافته",
          )
          Spacer(modifier = Modifier.height(8.dp))
          val shown = detail.availableStudents.filter {
            studentFilter.isBlank() || it.name.contains(studentFilter, true) || it.username.contains(studentFilter, true)
          }
          shown.take(20).forEach { st ->
            val checked = selectedIds.contains(st.id)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { if (checked) selectedIds.remove(st.id) else selectedIds.add(st.id) }
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Checkbox(
                checked = checked,
                onCheckedChange = { if (it) selectedIds.add(st.id) else selectedIds.remove(st.id) },
              )
              Column {
                Text(st.name, style = MaterialTheme.typography.bodyMedium)
                Text("${st.username} · ${QuranCatalog.stageLabel(st.educationStage)}", style = MaterialTheme.typography.labelSmall)
              }
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          RattilTextField(value = startedAt, onValueChange = { startedAt = it }, label = { Text("تاريخ التسجيل (YYYY-MM-DD) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          Spacer(modifier = Modifier.height(8.dp))
          RattilTextField(value = enrollReason, onValueChange = { enrollReason = it }, label = { Text("ملاحظة (اختياري)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          Spacer(modifier = Modifier.height(10.dp))
          RattilPrimaryButton(
            onClick = {
              onEnroll(selectedIds.toList(), startedAt, enrollReason) {
                selectedIds.clear()
                enrollReason = ""
              }
            },
            enabled = !isSubmitting && selectedIds.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text("تأكيد التسجيل (${selectedIds.size})")
          }
        }
      }
    }

    // Transfers log
    RattilSectionCard(title = "سجل الانتقالات") {
      if (detail.transfers.isEmpty()) {
        Text("لا توجد انتقالات مسجلة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else {
        detail.transfers.forEachIndexed { idx, t ->
          if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
          Column(modifier = Modifier.padding(vertical = 6.dp)) {
            Text("${t.studentName} · ${t.transferredAt}", style = MaterialTheme.typography.titleSmall)
            Text(
              "من: ${t.fromCircleName ?: "تسجيل أول"} ← إلى: ${t.toCircleName}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!t.reason.isNullOrBlank()) {
              Text("السبب: ${t.reason}", style = MaterialTheme.typography.labelSmall)
            }
          }
        }
      }
    }
  }

  val targetEnrollment = transferTarget
  if (targetEnrollment != null) {
    val eligibleCircles = detail.transferCircles.filter { target ->
      target.educationStage.isNullOrBlank() ||
        targetEnrollment.educationStage.isNullOrBlank() ||
        target.educationStage == targetEnrollment.educationStage
    }
    var chosenCircleId by remember { mutableStateOf(eligibleCircles.firstOrNull()?.id ?: 0L) }
    var transferDate by remember { mutableStateOf(todayDateStr()) }
    var transferReason by remember { mutableStateOf("") }

    AlertDialog(
      onDismissRequest = { transferTarget = null },
      title = { Text("نقل الطالب ${targetEnrollment.studentName}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          if (eligibleCircles.isEmpty()) {
            Text("لا توجد حلقات أخرى مطابقة للمرحلة الدراسية لهذا الطالب.")
          } else {
            RattilDropdownField(
              label = "الحلقة الجديدة *",
              selectedLabel = eligibleCircles.firstOrNull { it.id == chosenCircleId }?.name ?: "اختر الحلقة",
              options = eligibleCircles.map { it.id to "${it.name} · ${QuranCatalog.stageLabel(it.educationStage)}" },
              onSelect = { chosenCircleId = it },
            )
            RattilTextField(
              value = transferDate,
              onValueChange = { transferDate = it },
              label = { Text("تاريخ النقل (بعد ${targetEnrollment.startedAt}) *") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            RattilTextField(
              value = transferReason,
              onValueChange = { transferReason = it },
              label = { Text("سبب النقل (اختياري)") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      },
      confirmButton = {
        if (eligibleCircles.isNotEmpty()) {
          RattilPrimaryButton(
            onClick = {
              onTransfer(targetEnrollment.studentId, chosenCircleId, transferDate, transferReason)
              transferTarget = null
            },
          ) { Text("تأكيد النقل") }
        }
      },
      dismissButton = {
        TextButton(onClick = { transferTarget = null }) { Text("إلغاء") }
      },
    )
  }
}

@Composable
fun AdminCoursesScreen(
  viewModel: AdminViewModel,
  uiState: AdminUiState,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var editingCourse by remember { mutableStateOf<CourseDto?>(null) }
  var creatingNew by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.loadCourses()
  }

  if (creatingNew || editingCourse != null) {
    BackHandler { creatingNew = false; editingCourse = null }
    CourseFormView(
      existing = editingCourse,
      isSubmitting = uiState.isSubmitting,
      onBack = { creatingNew = false; editingCourse = null },
      onSubmit = { name, desc, trainer, stage, start, end, count, status ->
        viewModel.upsertCourse(editingCourse?.id, name, desc, trainer, stage, start, end, count, status) {
          creatingNew = false
          editingCourse = null
        }
      },
    )
    return
  }

  val detail = uiState.selectedCourseDetail
  if (detail != null) {
    BackHandler { viewModel.closeCourseDetail() }
    AdminCourseDetailView(
      detail = detail,
      isSubmitting = uiState.isSubmitting,
      onBack = viewModel::closeCourseDetail,
      onEdit = { editingCourse = detail.course },
      onCancelCourse = { viewModel.cancelCourse(detail.course.id) },
      onEnroll = { ids, date, onDone -> viewModel.enrollCourseStudents(detail.course.id, ids, date, onDone) },
      onUnenroll = { enrollmentId -> viewModel.unenrollCourseStudent(detail.course.id, enrollmentId) },
    )
    return
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("الدورات التعليمية", style = MaterialTheme.typography.titleLarge)
        RattilPrimaryButton(
          onClick = { creatingNew = true },
          colors = ButtonDefaults.buttonColors(containerColor = RattilGold, contentColor = RattilOnGold),
          modifier = Modifier.testTag("add_course_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("إنشاء دورة")
        }
      }
    }

    item {
      RattilSearchField(
        value = searchQuery,
        onValueChange = { searchQuery = it; viewModel.loadCourses(it) },
        placeholder = "ابحث باسم الدورة",
      )
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RattilStatCard(
          title = "نتائج الدورات",
          value = uiState.courses.size.toString(),
          icon = Icons.Filled.Bookmark,
          accentColor = MaterialTheme.colorScheme.primary,
          accentBackground = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.weight(1f),
        )
        RattilStatCard(
          title = "نشطة",
          value = uiState.courses.count { it.status == "active" }.toString(),
          icon = Icons.Filled.Bookmark,
          accentColor = com.example.ui.theme.RattilSuccess,
          accentBackground = com.example.ui.theme.RattilSuccessBg,
          modifier = Modifier.weight(1f),
        )
      }
    }

    if (uiState.isLoadingCourses && uiState.courses.isEmpty()) {
      item { RattilLoadingView() }
    } else if (uiState.errorMessage != null && uiState.courses.isEmpty()) {
      item { RattilErrorView(message = uiState.errorMessage, onRetry = { viewModel.loadCourses(searchQuery) }) }
    } else if (uiState.courses.isEmpty()) {
      item {
        RattilEmptyView(title = "لا توجد دورات بعد", subtitle = "أنشئ دورة وسجل الطلاب فيها.")
      }
    } else {
      items(uiState.courses, key = { it.id }) { course ->
        val tone = when (course.status) {
          "active" -> PillTone.SUCCESS
          "planned" -> PillTone.INFO
          "completed" -> PillTone.WARNING
          else -> PillTone.ERROR
        }
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.openCourseDetail(course.id) }
            .testTag("admin_course_card_${course.id}"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(course.name, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "الشيخ: ${course.trainerName ?: "—"} · الفئة: ${QuranCatalog.stageLabel(course.educationStage)} · ${course.enrollmentsCount} طالب",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            RattilStatusPill(text = QuranCatalog.courseStatusLabel(course.status), tone = tone)
          }
        }
      }
    }
  }
}

@Composable
private fun CourseFormView(
  existing: CourseDto?,
  isSubmitting: Boolean,
  onBack: () -> Unit,
  onSubmit: (String, String, String, String?, String, String, String, String) -> Unit,
) {
  val isEditing = existing != null
  var name by rememberSaveable { mutableStateOf(existing?.name.orEmpty()) }
  var description by rememberSaveable { mutableStateOf(existing?.description.orEmpty()) }
  var trainerName by rememberSaveable { mutableStateOf(existing?.trainerName.orEmpty()) }
  var stage by rememberSaveable { mutableStateOf(existing?.educationStage.orEmpty()) }
  var startsOn by rememberSaveable { mutableStateOf(existing?.startsOn.orEmpty()) }
  var endsOn by rememberSaveable { mutableStateOf(existing?.endsOn.orEmpty()) }
  var meetingCount by rememberSaveable { mutableStateOf(existing?.meetingCount?.toString().orEmpty()) }
  var status by rememberSaveable { mutableStateOf(existing?.status ?: "planned") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    RattilSecondaryButton(onClick = onBack) {
      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("رجوع")
    }
    RattilSectionCard(title = if (isEditing) "تعديل الدورة" else "إنشاء دورة جديدة") {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RattilTextField(value = name, onValueChange = { name = it }, label = { Text("اسم الدورة *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilDropdownField(
          label = "الفئة المستهدفة",
          selectedLabel = if (stage.isBlank()) "كل المراحل" else QuranCatalog.stageLabel(stage),
          options = listOf("" to "كل المراحل") + QuranCatalog.educationStages,
          onSelect = { stage = it },
        )
        RattilTextField(value = trainerName, onValueChange = { trainerName = it }, label = { Text("شيخ الدورة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          RattilTextField(value = startsOn, onValueChange = { startsOn = it }, label = { Text("البداية") }, singleLine = true, modifier = Modifier.weight(1f))
          RattilTextField(value = endsOn, onValueChange = { endsOn = it }, label = { Text("النهاية") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        RattilTextField(
          value = meetingCount,
          onValueChange = { meetingCount = it.filter(Char::isDigit) },
          label = { Text("عدد اللقاءات") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        RattilDropdownField(
          label = "الحالة *",
          selectedLabel = QuranCatalog.courseStatusLabel(status),
          options = QuranCatalog.courseStatuses,
          onSelect = { status = it },
        )
        RattilTextField(value = description, onValueChange = { description = it }, label = { Text("الوصف") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        RattilPrimaryButton(
          onClick = { onSubmit(name, description, trainerName, stage.ifBlank { null }, startsOn, endsOn, meetingCount, status) },
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_course_button"),
        ) { Text("حفظ الدورة", fontWeight = FontWeight.Bold) }
      }
    }
  }
}

@Composable
private fun AdminCourseDetailView(
  detail: CourseDetailDto,
  isSubmitting: Boolean,
  onBack: () -> Unit,
  onEdit: () -> Unit,
  onCancelCourse: () -> Unit,
  onEnroll: (List<Long>, String, () -> Unit) -> Unit,
  onUnenroll: (Long) -> Unit,
) {
  val course = detail.course
  val selectedIds = remember(detail.course.id, detail.availableStudents) { mutableStateListOf<Long>() }
  var enrolledAt by rememberSaveable { mutableStateOf(todayDateStr()) }
  var studentFilter by rememberSaveable { mutableStateOf("") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RattilSecondaryButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("الدورات")
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (course.status != "cancelled") {
          RattilSecondaryButton(onClick = onCancelCourse) { Text("إلغاء الدورة", color = RattilError) }
        }
        RattilPrimaryButton(onClick = onEdit) { Text("تعديل") }
      }
    }

    RattilSectionCard(
      title = course.name,
      trailingAction = {
        RattilStatusPill(text = QuranCatalog.courseStatusLabel(course.status), tone = PillTone.INFO)
      },
    ) {
      Text(course.description?.ifBlank { null } ?: "لا يوجد وصف للدورة.", style = MaterialTheme.typography.bodySmall)
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        "الشيخ: ${course.trainerName ?: "—"} · الفئة: ${QuranCatalog.stageLabel(course.educationStage)}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    RattilSectionCard(title = "الطلاب المسجلون (${detail.enrollments.size})") {
      if (detail.enrollments.isEmpty()) {
        Text("لا يوجد طلاب مسجلون في الدورة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else {
        detail.enrollments.forEachIndexed { idx, enrollment ->
          if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(enrollment.studentName, style = MaterialTheme.typography.titleSmall)
              Text("منذ ${enrollment.enrolledAt}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RattilSecondaryButton(onClick = { onUnenroll(enrollment.id) }) { Text("إزالة", color = RattilError) }
          }
        }
      }
    }

    if (course.status !in listOf("completed", "cancelled")) {
      RattilSectionCard(title = "تسجيل طلاب في الدورة") {
        if (detail.availableStudents.isEmpty()) {
          Text("لا يوجد طلاب متاحون لهذه الدورة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
          RattilSearchField(value = studentFilter, onValueChange = { studentFilter = it }, placeholder = "ابحث عن طالب")
          Spacer(modifier = Modifier.height(8.dp))
          detail.availableStudents
            .filter { studentFilter.isBlank() || it.name.contains(studentFilter, true) || it.username.contains(studentFilter, true) }
            .take(20)
            .forEach { st ->
              val checked = selectedIds.contains(st.id)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { if (checked) selectedIds.remove(st.id) else selectedIds.add(st.id) }
                  .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Checkbox(checked = checked, onCheckedChange = { if (it) selectedIds.add(st.id) else selectedIds.remove(st.id) })
                Text("${st.name} (${st.username})", style = MaterialTheme.typography.bodyMedium)
              }
            }
          Spacer(modifier = Modifier.height(8.dp))
          RattilTextField(value = enrolledAt, onValueChange = { enrolledAt = it }, label = { Text("تاريخ التسجيل *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          Spacer(modifier = Modifier.height(10.dp))
          RattilPrimaryButton(
            onClick = {
              onEnroll(selectedIds.toList(), enrolledAt) {
                selectedIds.clear()
              }
            },
            enabled = !isSubmitting && selectedIds.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
          ) { Text("تسجيل (${selectedIds.size})") }
        }
      }
    }
  }
}
