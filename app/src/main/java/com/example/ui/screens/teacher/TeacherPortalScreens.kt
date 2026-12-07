package com.example.ui.screens.teacher

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import com.example.ui.components.RattilPrimaryButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RattilSecondaryButton as OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CircleDetailDto
import com.example.data.model.TeacherStudentDetailDto
import com.example.data.model.UserDto
import com.example.domain.QuranCatalog
import com.example.ui.components.NavTabItem
import com.example.ui.components.PillTone
import com.example.ui.components.RattilAdaptivePortalScaffold
import com.example.ui.components.RattilEmptyView
import com.example.ui.components.RattilErrorView
import com.example.ui.components.RattilHeroBanner
import com.example.ui.components.RattilLoadingView
import com.example.ui.components.RattilSearchField
import com.example.ui.components.RattilSectionCard
import com.example.ui.components.RattilStatCard
import com.example.ui.components.RattilStatusPill
import com.example.ui.screens.shared.AttendanceFeatureContent
import com.example.ui.screens.shared.MemorizationFeatureContent
import com.example.ui.theme.RattilGold
import com.example.ui.theme.RattilGoldDeep
import com.example.ui.theme.RattilGoldContainer
import com.example.ui.theme.RattilOnGold
import com.example.ui.viewmodel.OperationsUiState
import com.example.ui.viewmodel.OperationsViewModel
import com.example.ui.viewmodel.TeacherUiState
import com.example.ui.viewmodel.TeacherViewModel

@Composable
fun TeacherPortalRoot(
  user: UserDto,
  teacherViewModel: TeacherViewModel,
  teacherUiState: TeacherUiState,
  operationsViewModel: OperationsViewModel,
  operationsUiState: OperationsUiState,
  onLogout: () -> Unit,
) {
  var selectedTab by rememberSaveable { mutableStateOf("circles") }

  LaunchedEffect(user.id) {
    teacherViewModel.loadDashboard()
  }

  val tabs = listOf(
    NavTabItem("circles", "حلقاتي", Icons.Filled.Groups),
    NavTabItem("attendance", "الحضور", Icons.Filled.EventAvailable),
    NavTabItem("memorization", "التسميع", Icons.AutoMirrored.Filled.MenuBook),
  )

  val title = when (selectedTab) {
    "attendance" -> "الحضور والغياب"
    "memorization" -> "الحفظ والمراجعة"
    else -> "لوحة المحفّظ"
  }

  val bannerMsg = teacherUiState.errorMessage
    ?: operationsUiState.errorMessage
    ?: operationsUiState.successMessage
  val bannerErr = teacherUiState.errorMessage != null || operationsUiState.errorMessage != null

  RattilAdaptivePortalScaffold(
    title = title,
    roleSubtitle = "مساحة المحفّظ",
    profileName = user.name,
    tabs = tabs,
    selectedTabKey = selectedTab,
    onSelectTab = { selectedTab = it },
    onRefresh = {
      when (selectedTab) {
        "attendance" -> operationsViewModel.loadSessions()
        "memorization" -> operationsViewModel.loadMemorization()
        else -> teacherViewModel.loadDashboard()
      }
    },
    onLogout = onLogout,
    isRefreshing = when (selectedTab) {
      "attendance" -> operationsUiState.isLoadingSessions
      "memorization" -> operationsUiState.isLoadingMemorization
      else -> teacherUiState.isLoading
    },
    bannerMessage = bannerMsg,
    bannerIsError = bannerErr,
    onDismissBanner = {
      teacherViewModel.clearError()
      operationsViewModel.clearMessages()
    },
  ) { screenKey, _ ->
    when (screenKey) {
      "circles" -> TeacherCirclesTab(
        user = user,
        viewModel = teacherViewModel,
        uiState = teacherUiState,
        onQuickAttendance = { selectedTab = "attendance" },
        onQuickMemorization = { selectedTab = "memorization" },
      )
      "attendance" -> AttendanceFeatureContent(
        isAdmin = false,
        circlesForSessionCreation = teacherUiState.circles,
        viewModel = operationsViewModel,
        uiState = operationsUiState,
      )
      "memorization" -> MemorizationFeatureContent(
        isAdmin = false,
        viewModel = operationsViewModel,
        uiState = operationsUiState,
      )
    }
  }
}

@Composable
private fun TeacherCirclesTab(
  user: UserDto,
  viewModel: TeacherViewModel,
  uiState: TeacherUiState,
  onQuickAttendance: () -> Unit,
  onQuickMemorization: () -> Unit,
) {
  var circleQuery by rememberSaveable { mutableStateOf("") }
  val filteredCircles = uiState.circles.filter {
    circleQuery.isBlank() || it.name.contains(circleQuery, ignoreCase = true)
  }
  val studentDetail = uiState.selectedStudentDetail
  if (studentDetail != null) {
    BackHandler { viewModel.closeStudent() }
    TeacherStudentDetailView(detail = studentDetail, onBack = viewModel::closeStudent)
    return
  }

  val circleDetail = uiState.selectedCircleDetail
  if (circleDetail != null) {
    BackHandler { viewModel.closeCircle() }
    TeacherCircleDetailView(
      detail = circleDetail,
      onBack = viewModel::closeCircle,
      onSelectStudent = viewModel::openStudent,
      onOpenAttendance = onQuickAttendance,
      onOpenMemorization = onQuickMemorization,
    )
    return
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      RattilHeroBanner(
        eyebrow = "مساحة المحفّظ",
        title = "أهلًا بك، ${user.name}",
        subtitle = "حلقاتك وطلابك وسجلات الحضور والتسميع.",
      )
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RattilStatCard(
          title = "الحلقات المسندة",
          value = uiState.circles.size.toString(),
          icon = Icons.Filled.Groups,
          accentColor = MaterialTheme.colorScheme.primary,
          accentBackground = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.weight(1f),
        )
        RattilStatCard(
          title = "طلاب الحلقات",
          value = uiState.circles.sumOf { it.activeStudentsCount }.toString(),
          icon = Icons.Filled.Person,
          accentColor = RattilGoldDeep,
          accentBackground = RattilGoldContainer,
          modifier = Modifier.weight(1f),
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onQuickAttendance,
          colors = ButtonDefaults.buttonColors(containerColor = RattilGold, contentColor = RattilOnGold),
          modifier = Modifier.weight(1f).testTag("teacher_quick_attendance"),
        ) {
          Text("فتح سجل حصة")
        }
        OutlinedButton(
          onClick = onQuickMemorization,
          modifier = Modifier.weight(1f).testTag("teacher_quick_memorization"),
        ) {
          Text("تسجيل تسميع")
        }
      }
    }

    item {
      Text("حلقاتك المسندة", style = MaterialTheme.typography.titleLarge)
    }
    item {
      RattilSearchField(
        value = circleQuery,
        onValueChange = { circleQuery = it },
        placeholder = "ابحث باسم الحلقة",
      )
    }

    if (uiState.isLoading && uiState.circles.isEmpty()) {
      item { RattilLoadingView() }
    } else if (uiState.errorMessage != null && uiState.circles.isEmpty()) {
      item { RattilErrorView(message = uiState.errorMessage, onRetry = viewModel::loadDashboard) }
    } else if (filteredCircles.isEmpty()) {
      item {
        RattilEmptyView(
          title = if (circleQuery.isBlank()) "لا توجد حلقات مسندة حاليًا" else "لا توجد حلقات مطابقة",
          subtitle = if (circleQuery.isBlank()) {
            "ستظهر الحلقات هنا بعد أن يسندها مدير المركز إلى حسابك."
          } else {
            "جرّب البحث باسم مختلف."
          },
        )
      }
    } else {
      items(filteredCircles, key = { it.id }) { circle ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.openCircle(circle.id) }
            .testTag("teacher_circle_card_${circle.id}"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              modifier = Modifier.size(46.dp),
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(circle.name, style = MaterialTheme.typography.titleMedium)
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "${circle.activeStudentsCount} طالب · ${circle.studyDays?.ifBlank { null } ?: "أيام التحفيظ غير محددة"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            RattilStatusPill(
              text = QuranCatalog.stageLabel(circle.educationStage),
              tone = PillTone.SUCCESS,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TeacherCircleDetailView(
  detail: CircleDetailDto,
  onBack: () -> Unit,
  onSelectStudent: (Long) -> Unit,
  onOpenAttendance: () -> Unit,
  onOpenMemorization: () -> Unit,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  val filtered = detail.enrollments.filter {
    searchQuery.isBlank() ||
      it.studentName.contains(searchQuery, ignoreCase = true) ||
      it.studentUsername.contains(searchQuery, ignoreCase = true)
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
        OutlinedButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("حلقاتي")
        }
        Button(onClick = onOpenAttendance) {
          Text("فتح سجل حصة")
        }
      }
    }

    item {
      OutlinedButton(
        onClick = onOpenMemorization,
        modifier = Modifier.fillMaxWidth().testTag("teacher_circle_quick_memorization"),
      ) {
        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("الانتقال إلى سجل التسميع")
      }
    }

    item {
      RattilSectionCard(
        title = detail.circle.name,
        trailingAction = {
          RattilStatusPill(
            text = QuranCatalog.stageLabel(detail.circle.educationStage),
            tone = PillTone.INFO,
          )
        },
      ) {
        Text(
          text = "أيام التحفيظ: ${detail.circle.studyDays?.ifBlank { null } ?: "غير محددة"} · ${detail.enrollments.size} طالب",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    item {
      RattilSearchField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = "ابحث عن طالب بالاسم أو اسم المستخدم",
      )
    }

    if (filtered.isEmpty()) {
      item {
        RattilEmptyView(
          title = "لا يوجد طلاب مطابقون",
          subtitle = "لم يتم العثور على طلاب في هذه الحلقة.",
        )
      }
    } else {
      items(filtered, key = { it.id }) { enrollment ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectStudent(enrollment.studentId) }
            .testTag("teacher_student_item_${enrollment.studentId}"),
          shape = RoundedCornerShape(16.dp),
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
              Text(enrollment.studentName, style = MaterialTheme.typography.titleSmall)
              Text(
                text = "${enrollment.studentUsername} · منذ ${enrollment.startedAt}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            RattilStatusPill(text = "السجل التعليمي", tone = PillTone.INFO)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeacherStudentDetailView(
  detail: TeacherStudentDetailDto,
  onBack: () -> Unit,
) {
  val profile = detail.profile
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
      Text("العودة للحلقة")
    }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      RattilStatCard(
        title = "مرات الحضور",
        value = detail.attendance.count { it.status == "present" }.toString(),
        icon = Icons.Filled.EventAvailable,
        accentColor = MaterialTheme.colorScheme.primary,
        accentBackground = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.weight(1f),
      )
      RattilStatCard(
        title = "سجلات التسميع",
        value = detail.memorization.size.toString(),
        icon = Icons.AutoMirrored.Filled.MenuBook,
        accentColor = RattilGoldDeep,
        accentBackground = RattilGoldContainer,
        modifier = Modifier.weight(1f),
      )
    }

    RattilSectionCard(title = profile.name) {
      Text(
        text = "الهاتف: ${profile.phone ?: "غير مسجل"} · المرحلة: ${QuranCatalog.stageLabel(profile.educationStage)}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "موضعه الحالي: ${profile.currentSurah ?: "غير محدد"}${profile.currentAyah?.let { " · الآية $it" } ?: ""}",
        style = MaterialTheme.typography.titleSmall,
      )
      Spacer(modifier = Modifier.height(8.dp))
      if (profile.testedJuz.isEmpty()) {
        Text("لم تُسجّل أجزاء مختبرة بعد.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          profile.testedJuz.sorted().forEach { juz ->
            Surface(shape = RoundedCornerShape(999.dp), color = RattilGoldContainer) {
              Text(
                text = "الجزء $juz",
                style = MaterialTheme.typography.labelMedium,
                color = RattilOnGold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
      }
    }

    RattilSectionCard(title = "سجل الحضور السابق") {
      if (detail.attendance.isEmpty()) {
        Text("لا توجد سجلات حضور.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else {
        detail.attendance.forEachIndexed { idx, rec ->
          if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("${rec.sessionDate} · ${rec.circleName}", style = MaterialTheme.typography.bodySmall)
            RattilStatusPill(
              text = if (rec.status == "present") "حاضر" else "غائب",
              tone = if (rec.status == "present") PillTone.SUCCESS else PillTone.ERROR,
            )
          }
        }
      }
    }

    RattilSectionCard(title = "سجل الحفظ والمراجعة") {
      if (detail.memorization.isEmpty()) {
        Text("لا توجد سجلات تسميع.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else {
        detail.memorization.forEachIndexed { idx, rec ->
          if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
          Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text("${rec.surah} (${rec.fromAyah}–${rec.toAyah})", style = MaterialTheme.typography.titleSmall)
              RattilStatusPill(
                text = if (rec.recordType == "revision") "مراجعة" else "حفظ",
                tone = if (rec.recordType == "revision") PillTone.INFO else PillTone.SUCCESS,
              )
            }
            Text(
              text = "${rec.recitedAt}${rec.amount?.let { " · $it" } ?: ""}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!rec.notes.isNullOrBlank()) {
              Text(
                text = "ملاحظات: ${rec.notes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }
  }
}
