package com.example.ui.screens.admin

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RattilPrimaryButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RattilSecondaryButton as OutlinedButton
import com.example.ui.components.RattilConfirmationDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.StudentDetailResponse
import com.example.data.model.StudentDto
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
import com.example.ui.theme.RattilSuccess
import com.example.ui.viewmodel.AdminUiState
import com.example.ui.viewmodel.AdminViewModel

@Composable
fun AdminStudentsScreen(
  viewModel: AdminViewModel,
  uiState: AdminUiState,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedStage by rememberSaveable { mutableStateOf<String?>(null) }
  var showTrash by rememberSaveable { mutableStateOf(false) }
  var editingStudent by remember { mutableStateOf<StudentDto?>(null) }
  var creatingNew by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.loadStudents()
  }

  if (creatingNew || editingStudent != null) {
    BackHandler {
      creatingNew = false
      editingStudent = null
    }
    StudentFormView(
      existing = editingStudent,
      isSubmitting = uiState.isSubmitting,
      onBack = {
        creatingNew = false
        editingStudent = null
      },
      onSubmit = { name, username, pass, birth, addr, school, grade, phone, gPhone, code, stage, surah, ayah, juz, notes, active ->
        viewModel.upsertStudent(
          editingId = editingStudent?.id,
          name = name,
          username = username,
          password = pass,
          birthDate = birth,
          address = addr,
          school = school,
          grade = grade,
          phone = phone,
          guardianPhone = gPhone,
          countryCode = code,
          educationStage = stage,
          currentSurah = surah,
          currentAyah = ayah,
          testedJuz = juz,
          notes = notes,
          isActive = active,
        ) {
          creatingNew = false
          editingStudent = null
        }
      },
    )
    return
  }

  val detail = uiState.selectedStudentDetail
  if (detail != null) {
    BackHandler { viewModel.closeStudentDetail() }
    StudentDetailView(
      detail = detail,
      isSubmitting = uiState.isSubmitting,
      onBack = viewModel::closeStudentDetail,
      onEdit = { editingStudent = detail.student },
      onArchive = { viewModel.archiveStudent(detail.student.id) },
      onSendMessage = { title, body, onSent -> viewModel.sendStudentMessage(detail.student.id, title, body, onSent) },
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
        Text(
          text = if (showTrash) "أرشيف الطلاب" else "الطلاب",
          style = MaterialTheme.typography.titleLarge,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = {
              showTrash = !showTrash
              if (showTrash) viewModel.loadTrashedStudents() else viewModel.loadStudents(searchQuery, selectedStage)
            },
            modifier = Modifier.testTag("toggle_student_archive_button"),
          ) {
            Icon(Icons.Filled.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (showTrash) "الطلاب" else "الأرشيف")
          }
          if (!showTrash) {
            Button(
              onClick = { creatingNew = true },
              colors = ButtonDefaults.buttonColors(containerColor = RattilGold, contentColor = RattilOnGold),
              modifier = Modifier.testTag("add_student_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("إضافة")
            }
          }
        }
      }
    }

    if (!showTrash) {
      item {
        RattilSearchField(
          value = searchQuery,
          onValueChange = {
            searchQuery = it
            viewModel.loadStudents(it, selectedStage)
          },
          placeholder = "ابحث بالاسم أو اسم المستخدم",
        )
      }
      item {
        StageFilterRow(
          selectedStage = selectedStage,
          onSelectStage = {
            selectedStage = it
            viewModel.loadStudents(searchQuery, it)
          },
        )
      }
    }

    val list = if (showTrash) uiState.trashedStudents else uiState.students
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RattilStatCard(
          title = if (showTrash) "في الأرشيف" else "نتائج الطلاب",
          value = list.size.toString(),
          icon = Icons.Filled.Person,
          accentColor = MaterialTheme.colorScheme.primary,
          accentBackground = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.weight(1f),
        )
        if (!showTrash) {
          RattilStatCard(
            title = "نشطون",
            value = list.count { it.isActive }.toString(),
            icon = Icons.Filled.CheckCircle,
            accentColor = com.example.ui.theme.RattilSuccess,
            accentBackground = com.example.ui.theme.RattilSuccessBg,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
    if (uiState.isLoadingStudents && list.isEmpty()) {
      item { RattilLoadingView() }
    } else if (uiState.errorMessage != null && list.isEmpty()) {
      item {
        RattilErrorView(
          message = uiState.errorMessage,
          onRetry = {
            if (showTrash) viewModel.loadTrashedStudents() else viewModel.loadStudents(searchQuery, selectedStage)
          },
        )
      }
    } else if (list.isEmpty()) {
      item {
        RattilEmptyView(
          title = if (showTrash) "الأرشيف فارغ" else "لا توجد ملفات طلاب",
          subtitle = if (showTrash) "لا يوجد طلاب مؤرشفون حالياً." else "أضف أول طالب في المركز للبدء.",
        )
      }
    } else {
      items(list, key = { it.id }) { st ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .then(if (!showTrash) Modifier.clickable { viewModel.openStudentDetail(st.id) } else Modifier)
            .testTag("admin_student_card_${st.id}"),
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
              Text(st.name, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "${st.username} · ${QuranCatalog.stageLabel(st.educationStage)} · ${st.activeCircleName ?: "بدون حلقة"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (showTrash) {
              OutlinedButton(onClick = { viewModel.restoreStudent(st.id) }) {
                Icon(Icons.Filled.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("استعادة")
              }
            } else {
              RattilStatusPill(
                text = if (st.isActive) "نشط" else "موقوف",
                tone = if (st.isActive) PillTone.SUCCESS else PillTone.ERROR,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StudentDetailView(
  detail: StudentDetailResponse,
  isSubmitting: Boolean,
  onBack: () -> Unit,
  onEdit: () -> Unit,
  onArchive: () -> Unit,
  onSendMessage: (String, String, () -> Unit) -> Unit,
) {
  val context = LocalContext.current
  val st = detail.student
  var msgTitle by rememberSaveable { mutableStateOf("") }
  var msgBody by rememberSaveable { mutableStateOf("") }
  var confirmArchive by remember { mutableStateOf(false) }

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
      OutlinedButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("قائمة الطلاب")
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { confirmArchive = true }) {
          Icon(Icons.Filled.Archive, contentDescription = "أرشفة", tint = RattilError, modifier = Modifier.size(18.dp))
        }
        Button(onClick = onEdit, modifier = Modifier.testTag("edit_student_button")) {
          Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("تعديل")
        }
      }
    }

    RattilSectionCard(
      title = st.name,
      trailingAction = {
        RattilStatusPill(
          text = if (st.isActive) "نشط" else "موقوف",
          tone = if (st.isActive) PillTone.SUCCESS else PillTone.ERROR,
        )
      },
    ) {
      val rows = listOf(
        "اسم المستخدم" to st.username,
        "المرحلة" to QuranCatalog.stageLabel(st.educationStage),
        "الصف والمدرسة" to "${st.grade ?: "—"} · ${st.school ?: "—"}",
        "تاريخ الميلاد" to "${st.birthDate ?: "—"}${st.age?.let { " ($it سنة)" } ?: ""}",
        "العنوان" to (st.address ?: "—"),
        "هاتف الطالب" to (st.phone ?: "—"),
        "هاتف ولي الأمر" to (st.guardianPhone?.let { "${st.guardianPhoneCountryCode} $it" } ?: "—"),
        "الحلقة الحالية" to (st.activeCircleName ?: "غير مسجل"),
        "موضعه في المصحف" to "${st.currentSurah ?: "غير محدد"}${st.currentAyah?.let { " · آية $it" } ?: ""}",
      )
      rows.forEach { (k, v) ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(k, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(v, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
      }
      if (!st.guardianWhatsappUrl.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        Button(
          onClick = {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(st.guardianWhatsappUrl))) }
          },
          colors = ButtonDefaults.buttonColors(containerColor = RattilSuccess),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("مراسلة ولي الأمر عبر واتساب")
        }
      }
    }

    RattilSectionCard(title = "إرسال إشعار إلى حساب الطالب") {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RattilTextField(
          value = msgTitle,
          onValueChange = { msgTitle = it },
          label = { Text("عنوان الإشعار *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        RattilTextField(
          value = msgBody,
          onValueChange = { msgBody = it },
          label = { Text("نص الرسالة *") },
          minLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
        Button(
          onClick = {
            onSendMessage(msgTitle, msgBody) {
              msgTitle = ""
              msgBody = ""
            }
          },
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth().testTag("send_student_message_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("إرسال الإشعار")
        }
      }
    }

    RattilSectionCard(title = "الإشعارات المرسلة") {
      if (detail.messages.isEmpty()) {
        Text("لم تُرسل إشعارات لهذا الطالب بعد.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else {
        detail.messages.forEachIndexed { idx, msg ->
          if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
          Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(msg.title, style = MaterialTheme.typography.titleSmall)
              Text(if (msg.readAt != null) "مقروء" else "غير مقروء", style = MaterialTheme.typography.labelSmall)
            }
            Text(msg.body, style = MaterialTheme.typography.bodySmall)
          }
        }
      }
    }
  }

  if (confirmArchive) {
    RattilConfirmationDialog(
      title = "أرشفة ملف الطالب",
      message = "سيتم إيقاف حساب الطالب وأرشفة ملفه مع الاحتفاظ بكافة سجلاته التعليمية. متابعة؟",
      confirmLabel = "أرشفة",
      destructive = true,
      onConfirm = {
        confirmArchive = false
        onArchive()
      },
      onDismiss = { confirmArchive = false },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentFormView(
  existing: StudentDto?,
  isSubmitting: Boolean,
  onBack: () -> Unit,
  onSubmit: (String, String, String, String, String, String, String, String, String, String, String, String?, String, List<Int>, String, Boolean) -> Unit,
) {
  val isEditing = existing != null
  var name by rememberSaveable { mutableStateOf(existing?.name.orEmpty()) }
  var username by rememberSaveable { mutableStateOf(existing?.username.orEmpty()) }
  var password by rememberSaveable { mutableStateOf("") }
  var birthDate by rememberSaveable { mutableStateOf(existing?.birthDate.orEmpty()) }
  var address by rememberSaveable { mutableStateOf(existing?.address.orEmpty()) }
  var school by rememberSaveable { mutableStateOf(existing?.school.orEmpty()) }
  var grade by rememberSaveable { mutableStateOf(existing?.grade.orEmpty()) }
  var phone by rememberSaveable { mutableStateOf(existing?.phone.orEmpty()) }
  var guardianPhone by rememberSaveable { mutableStateOf(existing?.guardianPhone.orEmpty()) }
  var countryCode by rememberSaveable { mutableStateOf(existing?.guardianPhoneCountryCode ?: "+970") }
  var stage by rememberSaveable { mutableStateOf(existing?.educationStage ?: "primary") }
  var surah by rememberSaveable { mutableStateOf(existing?.currentSurah.orEmpty()) }
  var ayah by rememberSaveable { mutableStateOf(existing?.currentAyah?.toString().orEmpty()) }
  val selectedJuz = remember {
    mutableStateListOf<Int>().apply { addAll(existing?.testedJuz.orEmpty()) }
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
    OutlinedButton(onClick = onBack) {
      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("رجوع")
    }

    RattilSectionCard(title = if (isEditing) "تعديل بيانات الطالب" else "إضافة طالب جديد") {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (isEditing) {
          RattilTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم الكامل *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        RattilTextField(value = username, onValueChange = { username = it }, label = { Text("اسم المستخدم *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilTextField(
          value = password,
          onValueChange = { password = it },
          label = { Text(if (isEditing) "كلمة مرور جديدة (12 حرفًا فأكثر - اختياري)" else "كلمة المرور (12 حرفًا فأكثر) *") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        RattilTextField(value = birthDate, onValueChange = { birthDate = it }, label = { Text("تاريخ الميلاد (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilTextField(value = address, onValueChange = { address = it }, label = { Text("العنوان") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilTextField(value = school, onValueChange = { school = it }, label = { Text("المدرسة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilTextField(value = grade, onValueChange = { grade = it }, label = { Text("الصف") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilTextField(value = phone, onValueChange = { phone = it }, label = { Text("هاتف الطالب") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilDropdownField(
          label = "مقدمة رقم ولي الأمر",
          selectedLabel = countryCode,
          options = listOf("+970" to "+970", "+972" to "+972"),
          onSelect = { countryCode = it },
        )
        RattilTextField(value = guardianPhone, onValueChange = { guardianPhone = it }, label = { Text("هاتف ولي الأمر") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilDropdownField(
          label = "المرحلة الدراسية",
          selectedLabel = QuranCatalog.stageLabel(stage),
          options = listOf("" to "غير محددة") + QuranCatalog.educationStages,
          onSelect = { stage = it },
        )
        RattilDropdownField(
          label = "السورة الحالية",
          selectedLabel = surah.ifBlank { "اختر السورة" },
          options = listOf("" to "غير محددة") + QuranCatalog.surahs.map { it.name to "${it.number}. ${it.name}" },
          onSelect = { surah = it; ayah = "" },
        )
        RattilTextField(
          value = ayah,
          onValueChange = { ayah = it.filter(Char::isDigit) },
          label = { Text("رقم الآية") },
          enabled = surah.isNotBlank(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("الأجزاء التي اختُبر فيها:", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          (1..30).forEach { juz ->
            val checked = selectedJuz.contains(juz)
            FilterChip(
              selected = checked,
              onClick = { if (checked) selectedJuz.remove(juz) else selectedJuz.add(juz) },
              label = { Text("ج$juz") },
            )
          }
        }
        RattilTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظات") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text("الحساب نشط ويمكنه تسجيل الدخول")
          Switch(checked = isActive, onCheckedChange = { isActive = it })
        }
        Button(
          onClick = {
            onSubmit(name, username, password, birthDate, address, school, grade, phone, guardianPhone, countryCode, stage, surah, ayah, selectedJuz.toList(), notes, isActive)
          },
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_student_button"),
        ) {
          Text(if (isEditing) "حفظ التعديلات" else "إنشاء الطالب", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun AdminTeachersScreen(
  viewModel: AdminViewModel,
  uiState: AdminUiState,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var showTrash by rememberSaveable { mutableStateOf(false) }
  var editingTeacher by remember { mutableStateOf<TeacherDto?>(null) }
  var creatingNew by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.loadTeachers()
  }

  if (creatingNew || editingTeacher != null) {
    BackHandler { creatingNew = false; editingTeacher = null }
    TeacherFormView(
      existing = editingTeacher,
      isSubmitting = uiState.isSubmitting,
      onBack = { creatingNew = false; editingTeacher = null },
      onSubmit = { name, user, pass, phone, qual, notes, active ->
        viewModel.upsertTeacher(editingTeacher?.id, name, user, pass, phone, qual, notes, active) {
          creatingNew = false
          editingTeacher = null
        }
      },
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
        Text(if (showTrash) "أرشيف المحفّظين" else "المحفّظون", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = {
              showTrash = !showTrash
              if (showTrash) viewModel.loadTrashedTeachers() else viewModel.loadTeachers(searchQuery)
            },
          ) { Text(if (showTrash) "المحفّظون" else "الأرشيف") }
          if (!showTrash) {
            Button(
              onClick = { creatingNew = true },
              colors = ButtonDefaults.buttonColors(containerColor = RattilGold, contentColor = RattilOnGold),
              modifier = Modifier.testTag("add_teacher_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("إضافة")
            }
          }
        }
      }
    }

    if (!showTrash) {
      item {
        RattilSearchField(
          value = searchQuery,
          onValueChange = { searchQuery = it; viewModel.loadTeachers(it) },
          placeholder = "ابحث بالاسم أو اسم المستخدم",
        )
      }
    }

    val list = if (showTrash) uiState.trashedTeachers else uiState.teachers
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RattilStatCard(
          title = if (showTrash) "في الأرشيف" else "نتائج المحفّظين",
          value = list.size.toString(),
          icon = Icons.Filled.School,
          accentColor = MaterialTheme.colorScheme.primary,
          accentBackground = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.weight(1f),
        )
        if (!showTrash) {
          RattilStatCard(
            title = "نشطون",
            value = list.count { it.isActive }.toString(),
            icon = Icons.Filled.CheckCircle,
            accentColor = com.example.ui.theme.RattilSuccess,
            accentBackground = com.example.ui.theme.RattilSuccessBg,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
    if (uiState.isLoadingTeachers && list.isEmpty()) {
      item { RattilLoadingView() }
    } else if (uiState.errorMessage != null && list.isEmpty()) {
      item {
        RattilErrorView(
          message = uiState.errorMessage,
          onRetry = {
            if (showTrash) viewModel.loadTrashedTeachers() else viewModel.loadTeachers(searchQuery)
          },
        )
      }
    } else if (list.isEmpty()) {
      item {
        RattilEmptyView(
          title = if (showTrash) "الأرشيف فارغ" else "لا يوجد محفّظون",
          subtitle = if (showTrash) "لا يوجد محفّظون مؤرشفون." else "أضف محفّظًا جديدًا لإسناد الحلقات إليه.",
        )
      }
    } else {
      items(list, key = { it.id }) { t ->
        RattilSectionCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(t.name, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "${t.username} · ${t.phone ?: "بدون هاتف"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (t.circleNames.isNotEmpty()) {
                Text(
                  text = "الحلقات: ${t.circleNames.joinToString("، ")}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            if (showTrash) {
              OutlinedButton(onClick = { viewModel.restoreTeacher(t.id) }) {
                Text("استعادة")
              }
            } else {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { editingTeacher = t }) { Text("تعديل") }
                OutlinedButton(onClick = { viewModel.archiveTeacher(t.id) }) {
                  Text("إيقاف", color = RattilError)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TeacherFormView(
  existing: TeacherDto?,
  isSubmitting: Boolean,
  onBack: () -> Unit,
  onSubmit: (String, String, String, String, String, String, Boolean) -> Unit,
) {
  val isEditing = existing != null
  var name by rememberSaveable { mutableStateOf(existing?.name.orEmpty()) }
  var username by rememberSaveable { mutableStateOf(existing?.username.orEmpty()) }
  var password by rememberSaveable { mutableStateOf("") }
  var phone by rememberSaveable { mutableStateOf(existing?.phone.orEmpty()) }
  var qualification by rememberSaveable { mutableStateOf(existing?.qualification.orEmpty()) }
  var notes by rememberSaveable { mutableStateOf(existing?.notes.orEmpty()) }
  var isActive by rememberSaveable { mutableStateOf(existing?.isActive ?: true) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OutlinedButton(onClick = onBack) {
      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("رجوع")
    }
    RattilSectionCard(title = if (isEditing) "تعديل بيانات المحفّظ" else "إضافة محفّظ جديد") {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RattilTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilTextField(value = username, onValueChange = { username = it }, label = { Text("اسم المستخدم *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilTextField(
          value = password,
          onValueChange = { password = it },
          label = { Text(if (isEditing) "كلمة مرور جديدة (اختياري)" else "كلمة المرور (12 حرفًا فأكثر) *") },
          visualTransformation = PasswordVisualTransformation(),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        RattilTextField(value = phone, onValueChange = { phone = it }, label = { Text("الهاتف") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilTextField(value = qualification, onValueChange = { qualification = it }, label = { Text("المؤهل") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        RattilTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظات") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        if (isEditing) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("الحساب نشط")
            Switch(checked = isActive, onCheckedChange = { isActive = it })
          }
        }
        Button(
          onClick = { onSubmit(name, username, password, phone, qualification, notes, isActive) },
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_teacher_button"),
        ) {
          Text(if (isEditing) "حفظ التعديلات" else "إنشاء المحفّظ", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
