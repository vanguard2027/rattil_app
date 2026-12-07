package com.example.ui.screens.shared

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RattilPrimaryButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RattilSecondaryButton as OutlinedButton
import com.example.ui.components.RattilConfirmationDialog
import com.example.ui.components.RattilTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.model.CircleDto
import com.example.data.model.ClassSessionDetailDto
import com.example.domain.QuranCatalog
import com.example.ui.components.PillTone
import com.example.ui.components.RattilDropdownField
import com.example.ui.components.RattilEmptyView
import com.example.ui.components.RattilErrorView
import com.example.ui.components.RattilLoadingView
import com.example.ui.components.RattilSectionCard
import com.example.ui.components.RattilStatCard
import com.example.ui.components.RattilStatusPill
import com.example.ui.theme.RattilError
import com.example.ui.theme.RattilErrorBg
import com.example.ui.theme.RattilGold
import com.example.ui.theme.RattilOnGold
import com.example.ui.theme.RattilSuccess
import com.example.ui.theme.RattilSuccessBg
import com.example.ui.theme.RattilWarning
import com.example.ui.theme.RattilWarningBg
import com.example.ui.viewmodel.OperationsUiState
import com.example.ui.viewmodel.OperationsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun todayIsoDate(): String =
  SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

@Composable
fun AttendanceFeatureContent(
  isAdmin: Boolean,
  circlesForSessionCreation: List<CircleDto>,
  viewModel: OperationsViewModel,
  uiState: OperationsUiState,
) {
  var showCreateDialog by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.loadSessions()
  }

  val detail = uiState.selectedSessionDetail
  if (detail != null) {
    BackHandler { viewModel.closeSessionDetail() }
    AttendanceSessionDetailView(
      detail = detail,
      isAdmin = isAdmin,
      isSubmitting = uiState.isSubmitting,
      onBack = viewModel::closeSessionDetail,
      onApprove = { map -> viewModel.approveSession(detail.session.id, map) },
      onCorrect = { map, reason -> viewModel.correctSession(detail.session.id, map, reason) },
      onDeleteDraft = { viewModel.deleteDraftSession(detail.session.id) },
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
        Column(modifier = Modifier.weight(1f)) {
          Text("سجلات الحضور والغياب", style = MaterialTheme.typography.titleLarge)
          Text(
            "لا تُحفظ حالات الطلاب في قاعدة البيانات إلا عند اعتماد سجل الحصة.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = {
            viewModel.clearMessages()
            showCreateDialog = true
          },
          colors = ButtonDefaults.buttonColors(containerColor = RattilGold, contentColor = RattilOnGold),
          modifier = Modifier.testTag("open_create_session_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("فتح حصة")
        }
      }
    }

    if (isAdmin && uiState.sessions.isNotEmpty()) {
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          RattilStatCard(
            title = "إجمالي الحصص",
            value = uiState.sessions.size.toString(),
            icon = Icons.Filled.Check,
            accentColor = MaterialTheme.colorScheme.primary,
            accentBackground = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.weight(1f),
          )
          RattilStatCard(
            title = "معتمدة",
            value = uiState.sessions.count { it.status == "approved" }.toString(),
            icon = Icons.Filled.Check,
            accentColor = RattilSuccess,
            accentBackground = RattilSuccessBg,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    if (uiState.isLoadingSessions && uiState.sessions.isEmpty()) {
      item { RattilLoadingView() }
    } else if (uiState.errorMessage != null && uiState.sessions.isEmpty()) {
      item { RattilErrorView(message = uiState.errorMessage, onRetry = viewModel::loadSessions) }
    } else if (uiState.sessions.isEmpty()) {
      item {
        RattilEmptyView(
          title = "لا توجد سجلات حصص بعد",
          subtitle = "افتح سجل حصة جديد لتسجيل الحضور واعتماده.",
          actionLabel = "فتح سجل حصة",
          onAction = { showCreateDialog = true },
        )
      }
    } else {
      items(uiState.sessions, key = { it.id }) { session ->
        val isApproved = session.status == "approved"
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.openSessionDetail(session.id) }
            .testTag("session_card_${session.id}"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(session.circleName, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "التاريخ: ${session.sessionDate} · المحفّظ: ${session.teacherName ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (isApproved && !session.approvedByName.isNullOrBlank()) {
                Text(
                  text = "اعتمدها: ${session.approvedByName}",
                  style = MaterialTheme.typography.bodySmall,
                  color = RattilSuccess,
                )
              }
            }
            RattilStatusPill(
              text = if (isApproved) "معتمدة" else "مسودة",
              tone = if (isApproved) PillTone.SUCCESS else PillTone.WARNING,
            )
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    var selectedCircleId by remember {
      mutableStateOf(circlesForSessionCreation.firstOrNull { it.isActive }?.id ?: 0L)
    }
    var sessionDate by remember { mutableStateOf(todayIsoDate()) }

    val activeCircles = circlesForSessionCreation.filter { it.isActive }
    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      title = { Text("فتح سجل حصة جديد") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            "سيُنشأ سجل مسودة أولاً، ولن تُحفظ حالات الحضور قبل خطوة الاعتماد.",
            style = MaterialTheme.typography.bodySmall,
          )
          if (!uiState.errorMessage.isNullOrBlank()) {
            Text(
              text = uiState.errorMessage,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
          if (activeCircles.isEmpty()) {
            Text(
              text = "لا توجد حلقات نشطة متاحة حاليًا.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          } else {
            RattilDropdownField(
              label = "الحلقة *",
              selectedLabel = activeCircles.firstOrNull { it.id == selectedCircleId }?.name ?: "اختر الحلقة",
              options = activeCircles.map { it.id to it.name },
              onSelect = { selectedCircleId = it },
            )
          }
          RattilTextField(
            value = sessionDate,
            onValueChange = { sessionDate = it },
            label = { Text("تاريخ الحصة (YYYY-MM-DD) *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.createSession(selectedCircleId, sessionDate) { newId ->
              showCreateDialog = false
              viewModel.openSessionDetail(newId)
            }
          },
          enabled = !uiState.isSubmitting && activeCircles.isNotEmpty(),
          modifier = Modifier.testTag("confirm_create_session_button"),
        ) {
          Text("فتح السجل")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateDialog = false }) { Text("إلغاء") }
      },
    )
  }
}

@Composable
private fun AttendanceSessionDetailView(
  detail: ClassSessionDetailDto,
  isAdmin: Boolean,
  isSubmitting: Boolean,
  onBack: () -> Unit,
  onApprove: (Map<Long, String>) -> Unit,
  onCorrect: (Map<Long, String>, String) -> Unit,
  onDeleteDraft: () -> Unit,
) {
  val session = detail.session
  val isDraft = session.status == "draft"
  var confirmApprove by remember { mutableStateOf(false) }

  val draftChoices = remember(detail.session.id, detail.students) {
    mutableStateMapOf<Long, String>().apply {
      detail.students.forEach { put(it.id, "present") }
    }
  }

  val correctionChoices = remember(detail.session.id, detail.records) {
    mutableStateMapOf<Long, String>().apply {
      detail.records.forEach { put(it.id, it.status) }
    }
  }
  var correctionReason by remember { mutableStateOf("") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      OutlinedButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("كل السجلات")
      }
      RattilStatusPill(
        text = if (isDraft) "مسودة غير معتمدة" else "سجل معتمد",
        tone = if (isDraft) PillTone.WARNING else PillTone.SUCCESS,
      )
    }

    RattilSectionCard(title = "${session.circleName} · ${session.sessionDate}") {
      if (isDraft) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = RattilWarningBg,
        ) {
          Text(
            text = "تظهر الحالة الافتراضية «حاضر» في النموذج فقط. لن تُحفظ السجلات قبل الضغط على اعتماد الحصة.",
            style = MaterialTheme.typography.bodySmall,
            color = RattilWarning,
            modifier = Modifier.padding(12.dp),
          )
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (detail.students.isEmpty()) {
          Text("لا يوجد طلاب مسجلون في الحلقة بتاريخ هذه الحصة.")
        } else {
          detail.students.forEachIndexed { idx, student ->
            if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            val current = draftChoices[student.id] ?: "present"
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(student.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                  selected = current == "present",
                  onClick = { draftChoices[student.id] = "present" },
                  label = { Text("حاضر") },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RattilSuccessBg,
                    selectedLabelColor = RattilSuccess,
                  ),
                )
                FilterChip(
                  selected = current == "absent",
                  onClick = { draftChoices[student.id] = "absent" },
                  label = { Text("غائب") },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RattilErrorBg,
                    selectedLabelColor = RattilError,
                  ),
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
          Button(
            onClick = { confirmApprove = true },
            enabled = !isSubmitting,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("approve_attendance_button"),
          ) {
            Icon(Icons.Filled.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("اعتماد الحصة وحفظ الحضور")
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
          onClick = onDeleteDraft,
          enabled = !isSubmitting,
          modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
          Icon(Icons.Filled.Delete, contentDescription = null, tint = RattilError)
          Spacer(modifier = Modifier.width(6.dp))
          Text("إلغاء سجل الحصة غير المعتمد", color = RattilError)
        }
      } else {
        detail.records.forEachIndexed { idx, rec ->
          if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
          Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(rec.studentName, style = MaterialTheme.typography.titleSmall)
              RattilStatusPill(
                text = if (rec.status == "present") "حاضر" else "غائب",
                tone = if (rec.status == "present") PillTone.SUCCESS else PillTone.ERROR,
              )
            }
            if (!rec.note.isNullOrBlank()) {
              Text(
                "ملاحظة: ${rec.note}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            rec.adjustments.forEach { adj ->
              val oldAr = if (adj.oldStatus == "present") "حاضر" else "غائب"
              val newAr = if (adj.newStatus == "present") "حاضر" else "غائب"
              Text(
                text = "تصحيح: $oldAr ← $newAr · ${adj.reason} (${adj.editorName})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
        if (!session.approvedByName.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "اعتمدها ${session.approvedByName} · ${session.approvedAt ?: ""}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    if (!isDraft && isAdmin && detail.records.isNotEmpty()) {
      RattilSectionCard(title = "تصحيح سجل معتمد (صلاحية المدير)") {
        Text(
          "يحفظ النظام الحالة السابقة والجديدة وسبب التعديل وهوية المدير.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))
        detail.records.forEach { rec ->
          val current = correctionChoices[rec.id] ?: rec.status
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(rec.studentName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilterChip(
                selected = current == "present",
                onClick = { correctionChoices[rec.id] = "present" },
                label = { Text("حاضر") },
              )
              FilterChip(
                selected = current == "absent",
                onClick = { correctionChoices[rec.id] = "absent" },
                label = { Text("غائب") },
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        RattilTextField(
          value = correctionReason,
          onValueChange = { correctionReason = it },
          label = { Text("سبب التصحيح *") },
          modifier = Modifier.fillMaxWidth().testTag("correction_reason_input"),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
          onClick = { onCorrect(correctionChoices.toMap(), correctionReason) },
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth().testTag("save_correction_button"),
        ) {
          Text("حفظ التصحيح")
        }
      }
    }
  }

  if (confirmApprove) {
    RattilConfirmationDialog(
      title = "اعتماد الحصة",
      message = "سيتم اعتماد الحصة وحفظ حالات جميع الطلاب في قاعدة البيانات. متابعة؟",
      confirmLabel = "اعتماد وحفظ",
      onConfirm = {
        confirmApprove = false
        onApprove(draftChoices.toMap())
      },
      onDismiss = { confirmApprove = false },
    )
  }
}

@Composable
fun MemorizationFeatureContent(
  isAdmin: Boolean,
  viewModel: OperationsViewModel,
  uiState: OperationsUiState,
) {
  var showCreateForm by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.loadMemorization()
    viewModel.loadMemorizationOptions()
  }

  if (showCreateForm) {
    BackHandler { showCreateForm = false }
    AddMemorizationScreen(
      isAdmin = isAdmin,
      viewModel = viewModel,
      uiState = uiState,
      onBack = { showCreateForm = false },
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
        Column(modifier = Modifier.weight(1f)) {
          Text("سجل الحفظ والمراجعة", style = MaterialTheme.typography.titleLarge)
          Text(
            "توثيق التسميع اليومي ومقارنته بالحفظ السابق.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = {
            viewModel.loadMemorizationOptions()
            showCreateForm = true
          },
          colors = ButtonDefaults.buttonColors(containerColor = RattilGold, contentColor = RattilOnGold),
          modifier = Modifier.testTag("open_create_memorization_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("إضافة تسميع")
        }
      }
    }

    if (isAdmin && uiState.memorizationRecords.isNotEmpty()) {
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          RattilStatCard(
            title = "إجمالي السجلات",
            value = uiState.memorizationRecords.size.toString(),
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accentColor = MaterialTheme.colorScheme.primary,
            accentBackground = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.weight(1f),
          )
          RattilStatCard(
            title = "مراجعة",
            value = uiState.memorizationRecords.count { it.recordType == "revision" }.toString(),
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accentColor = RattilSuccess,
            accentBackground = RattilSuccessBg,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    if (uiState.isLoadingMemorization && uiState.memorizationRecords.isEmpty()) {
      item { RattilLoadingView() }
    } else if (uiState.errorMessage != null && uiState.memorizationRecords.isEmpty()) {
      item { RattilErrorView(message = uiState.errorMessage, onRetry = viewModel::loadMemorization) }
    } else if (uiState.memorizationRecords.isEmpty()) {
      item {
        RattilEmptyView(
          title = "لا توجد سجلات تسميع بعد",
          subtitle = "سجّل أول تسميع حفظ أو مراجعة للطلاب.",
          actionLabel = "تسجيل تسميع",
          onAction = {
            viewModel.loadMemorizationOptions()
            showCreateForm = true
          },
        )
      }
    } else {
      items(uiState.memorizationRecords, key = { it.id }) { rec ->
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(rec.studentName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
              RattilStatusPill(
                text = if (rec.recordType == "revision") "مراجعة" else "حفظ جديد",
                tone = if (rec.recordType == "revision") PillTone.INFO else PillTone.SUCCESS,
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "سورة ${rec.surah} · الآيات ${rec.fromAyah}–${rec.toAyah}${rec.amount?.let { " · $it" } ?: ""}",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "${rec.recitedAt} · ${rec.circleName ?: "بدون حلقة"} · المحفّظ: ${rec.teacherName}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!rec.notes.isNullOrBlank()) {
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "ملاحظات: ${rec.notes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AddMemorizationScreen(
  isAdmin: Boolean,
  viewModel: OperationsViewModel,
  uiState: OperationsUiState,
  onBack: () -> Unit,
) {
  val options = uiState.memorizationOptions
  var selectedStudentId by rememberSaveable { mutableStateOf<Long?>(null) }
  var selectedCircleId by rememberSaveable { mutableStateOf<Long?>(null) }
  var selectedTeacherId by rememberSaveable { mutableStateOf<Long?>(null) }
  var recitedAt by rememberSaveable { mutableStateOf(todayIsoDate()) }
  var recordType by rememberSaveable { mutableStateOf("memorization") }
  var selectedSurah by rememberSaveable { mutableStateOf("") }
  var fromAyah by rememberSaveable { mutableStateOf("") }
  var toAyah by rememberSaveable { mutableStateOf("") }
  var amount by rememberSaveable { mutableStateOf("") }
  var notes by rememberSaveable { mutableStateOf("") }

  LaunchedEffect(selectedStudentId, selectedSurah, recordType) {
    if (recordType == "memorization") {
      viewModel.loadPreviousMemorization(selectedStudentId, selectedSurah)
    } else {
      viewModel.loadPreviousMemorization(null, null)
    }
  }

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
      Text("العودة للسجل")
    }

    RattilSectionCard(title = "إضافة سجل تسميع") {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RattilDropdownField(
          label = "الطالب *",
          selectedLabel = options.students.firstOrNull { it.id == selectedStudentId }?.name ?: "اختر الطالب",
          options = options.students.map { it.id to "${it.name} (${it.username})" },
          onSelect = { id ->
            selectedStudentId = id
            val studentCircleId = options.students.firstOrNull { it.id == id }?.activeCircleId
            if (studentCircleId != null && options.circles.any { it.id == studentCircleId }) {
              selectedCircleId = studentCircleId
            }
          },
        )

        RattilDropdownField(
          label = if (isAdmin) "الحلقة (اختياري)" else "الحلقة *",
          selectedLabel = options.circles.firstOrNull { it.id == selectedCircleId }?.name
            ?: if (isAdmin) "بدون حلقة" else "اختر الحلقة",
          options = buildList {
            if (isAdmin) add(0L to "بدون حلقة")
            options.circles.forEach { add(it.id to it.name) }
          },
          onSelect = { selectedCircleId = if (it == 0L) null else it },
        )

        if (isAdmin) {
          RattilDropdownField(
            label = "المحفّظ *",
            selectedLabel = options.teachers.firstOrNull { it.id == selectedTeacherId }?.name ?: "اختر المحفّظ",
            options = options.teachers.map { it.id to it.name },
            onSelect = { selectedTeacherId = it },
          )
        }

        RattilTextField(
          value = recitedAt,
          onValueChange = { recitedAt = it },
          label = { Text("تاريخ التسميع (YYYY-MM-DD) *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        RattilDropdownField(
          label = "النوع *",
          selectedLabel = if (recordType == "revision") "مراجعة" else "حفظ جديد",
          options = listOf("memorization" to "حفظ جديد", "revision" to "مراجعة"),
          onSelect = { recordType = it },
        )

        RattilDropdownField(
          label = "السورة *",
          selectedLabel = selectedSurah.ifBlank { "اختر السورة" },
          options = QuranCatalog.surahs.map { it.name to "${it.number}. ${it.name} (${it.ayahCount} آية)" },
          onSelect = {
            selectedSurah = it
            fromAyah = ""
            toAyah = ""
          },
        )

        val maxAyah = QuranCatalog.maxAyahFor(selectedSurah)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          RattilTextField(
            value = fromAyah,
            onValueChange = { fromAyah = it.filter(Char::isDigit) },
            label = { Text("من آية *") },
            supportingText = { if (selectedSurah.isNotBlank()) Text("١ – $maxAyah") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("memorization_from_ayah"),
          )
          RattilTextField(
            value = toAyah,
            onValueChange = { toAyah = it.filter(Char::isDigit) },
            label = { Text("إلى آية *") },
            supportingText = { if (selectedSurah.isNotBlank()) Text("١ – $maxAyah") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("memorization_to_ayah"),
          )
        }

        // Previous memorization overlap comparison (exact logic from memorization/create.blade.php)
        if (recordType == "memorization" && selectedStudentId != null && selectedSurah.isNotBlank()) {
          val prev = uiState.previousMemorization
          val fromInt = fromAyah.toIntOrNull()
          val toInt = toAyah.toIntOrNull()
          val overlaps = if (prev != null && fromInt != null && toInt != null && toInt >= fromInt) {
            prev.ranges.filter { fromInt <= it.to && toInt >= it.from }
          } else {
            emptyList()
          }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (overlaps.isNotEmpty()) RattilWarningBg else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, if (overlaps.isNotEmpty()) RattilWarning else MaterialTheme.colorScheme.outline),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (overlaps.isNotEmpty()) {
                  Icon(Icons.Filled.Warning, contentDescription = null, tint = RattilWarning, modifier = Modifier.size(18.dp))
                }
                Text("مقارنة مع الحفظ السابق", style = MaterialTheme.typography.labelLarge)
              }
              if (uiState.isLoadingPrevious) {
                Text("جارٍ تحميل الحفظ السابق…", style = MaterialTheme.typography.bodySmall)
              } else if (prev != null) {
                val summary = when {
                  prev.ranges.isEmpty() -> {
                    val pos = prev.currentPosition
                    if (!pos?.surah.isNullOrBlank()) {
                      "لا توجد سجلات تفصيلية في هذه السورة. موضعه الحالي: ${pos.surah}${pos.ayah?.let { " · الآية $it" } ?: ""}."
                    } else {
                      "لا توجد سجلات حفظ سابقة لهذا الطالب في هذه السورة."
                    }
                  }
                  overlaps.isNotEmpty() ->
                    "تنبيه: المقطع ($fromAyah–$toAyah) يتداخل مع حفظ سابق (${overlaps.joinToString("، ") { "${it.from}–${it.to}" }})."
                  fromInt != null && toInt != null && toInt >= fromInt ->
                    "المقطع ($fromAyah–$toAyah) لا يتداخل مع الحفظ السابق في هذه السورة."
                  else -> {
                    val latest = prev.ranges.first()
                    "آخر حفظ سابق: من آية ${latest.from} إلى ${latest.to} (${latest.date})."
                  }
                }
                Text(summary, style = MaterialTheme.typography.bodySmall)
                prev.ranges.take(5).forEach { r ->
                  Text("• من ${r.from} إلى ${r.to} · ${r.date}", style = MaterialTheme.typography.labelSmall)
                }
              }
            }
          }
        }

        RattilTextField(
          value = amount,
          onValueChange = { amount = it },
          label = { Text("المقدار / التقييم (اختياري)") },
          placeholder = { Text("مثال: نصف صفحة · ممتاز") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        RattilTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("ملاحظات المحفّظ") },
          minLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )

        Button(
          onClick = {
            viewModel.createMemorization(
              studentId = selectedStudentId,
              circleId = selectedCircleId,
              teacherId = selectedTeacherId,
              isAdmin = isAdmin,
              recitedAt = recitedAt,
              recordType = recordType,
              surah = selectedSurah,
              fromAyahStr = fromAyah,
              toAyahStr = toAyah,
              amount = amount,
              notes = notes,
              onSuccess = onBack,
            )
          },
          enabled = !uiState.isSubmitting,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("save_memorization_button"),
        ) {
          if (uiState.isSubmitting) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
          } else {
            Text("حفظ السجل", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
