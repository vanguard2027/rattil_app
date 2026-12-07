package com.example.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import com.example.ui.components.RattilPrimaryButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RattilSecondaryButton as OutlinedButton
import com.example.ui.components.RattilTextField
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
import com.example.data.model.UserDto
import com.example.ui.components.PillTone
import com.example.ui.components.RattilEmptyView
import com.example.ui.components.RattilErrorView
import com.example.ui.components.RattilHeroBanner
import com.example.ui.components.RattilLoadingView
import com.example.ui.components.RattilSectionCard
import com.example.ui.components.RattilStatCard
import com.example.ui.components.RattilStatusPill
import com.example.ui.theme.RattilError
import com.example.ui.theme.RattilErrorBg
import com.example.ui.theme.RattilGold
import com.example.ui.theme.RattilInfo
import com.example.ui.theme.RattilInfoBg
import com.example.ui.theme.RattilOnGold
import com.example.ui.theme.RattilSuccess
import com.example.ui.theme.RattilSuccessBg
import com.example.ui.theme.RattilWarning
import com.example.ui.theme.RattilWarningBg
import com.example.ui.viewmodel.AdminUiState
import com.example.ui.viewmodel.AdminViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(
  user: UserDto,
  uiState: AdminUiState,
  onRetry: () -> Unit,
  onNavigateTab: (String) -> Unit,
  onOpenCenterSubTab: (String) -> Unit,
  onOpenOpsSubTab: (String) -> Unit,
) {
  LaunchedEffect(Unit) {
    if (uiState.dashboard == null) onRetry()
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      RattilHeroBanner(
        eyebrow = "إدارة المركز",
        title = "مرحبًا، ${user.name}",
        subtitle = "نظرة سريعة على بيانات مركز الجليل الأعلى وسجلاته التعليمية.",
      )
    }

    if (uiState.isLoadingDashboard && uiState.dashboard == null) {
      item { RattilLoadingView() }
    } else if (uiState.errorMessage != null && uiState.dashboard == null) {
      item { RattilErrorView(message = uiState.errorMessage, onRetry = onRetry) }
    } else {
      val stats = uiState.dashboard
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          RattilStatCard(
            title = "الطلاب",
            value = "${stats?.studentCount ?: 0}",
            icon = Icons.Filled.Person,
            accentColor = RattilSuccess,
            accentBackground = RattilSuccessBg,
            modifier = Modifier.weight(1f),
            onClick = { onNavigateTab("students") },
          )
          RattilStatCard(
            title = "المحفّظون",
            value = "${stats?.teacherCount ?: 0}",
            icon = Icons.Filled.School,
            accentColor = RattilInfo,
            accentBackground = RattilInfoBg,
            modifier = Modifier.weight(1f),
            onClick = { onOpenCenterSubTab("teachers") },
          )
        }
      }
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          RattilStatCard(
            title = "الحلقات النشطة",
            value = "${stats?.circleCount ?: 0}",
            icon = Icons.Filled.Groups,
            accentColor = RattilWarning,
            accentBackground = RattilWarningBg,
            modifier = Modifier.weight(1f),
            onClick = { onOpenCenterSubTab("circles") },
          )
          RattilStatCard(
            title = "الدورات القائمة",
            value = "${stats?.courseCount ?: 0}",
            icon = Icons.Filled.Bookmark,
            accentColor = RattilError,
            accentBackground = RattilErrorBg,
            modifier = Modifier.weight(1f),
            onClick = { onOpenCenterSubTab("courses") },
          )
        }
      }
    }

    item {
      RattilSectionCard(title = "وصول سريع") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
              onClick = { onNavigateTab("students") },
              modifier = Modifier.weight(1f),
            ) { Text("إدارة الطلاب") }
            OutlinedButton(
              onClick = { onOpenCenterSubTab("teachers") },
              modifier = Modifier.weight(1f),
            ) { Text("إدارة المحفّظين") }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
              onClick = { onOpenCenterSubTab("circles") },
              modifier = Modifier.weight(1f),
            ) { Text("إدارة الحلقات") }
            OutlinedButton(
              onClick = { onOpenCenterSubTab("courses") },
              modifier = Modifier.weight(1f),
            ) { Text("إدارة الدورات") }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
              onClick = { onOpenOpsSubTab("attendance") },
              modifier = Modifier.weight(1f),
            ) { Text("سجلات الحضور") }
            OutlinedButton(
              onClick = { onOpenOpsSubTab("memorization") },
              modifier = Modifier.weight(1f),
            ) { Text("الحفظ والمراجعة") }
          }
          Button(
            onClick = { onNavigateTab("reports") },
            colors = ButtonDefaults.buttonColors(containerColor = RattilGold, contentColor = RattilOnGold),
            modifier = Modifier.fillMaxWidth().testTag("admin_quick_reports"),
          ) {
            Icon(Icons.Filled.BarChart, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("التقارير والإحصائيات")
          }
        }
      }
    }
  }
}

@Composable
fun AdminReportsScreen(
  viewModel: AdminViewModel,
  uiState: AdminUiState,
) {
  val monthStart = rememberSaveable {
    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_MONTH, 1)
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
  }
  val today = rememberSaveable {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
  }
  var fromDate by rememberSaveable { mutableStateOf(monthStart) }
  var toDate by rememberSaveable { mutableStateOf(today) }

  LaunchedEffect(Unit) {
    if (uiState.reports == null) viewModel.loadReports(fromDate, toDate)
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      RattilSectionCard(title = "تقارير المركز") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RattilTextField(
              value = fromDate,
              onValueChange = { fromDate = it },
              label = { Text("من تاريخ") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            RattilTextField(
              value = toDate,
              onValueChange = { toDate = it },
              label = { Text("إلى تاريخ") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
          Button(
            onClick = { viewModel.loadReports(fromDate, toDate) },
            modifier = Modifier.fillMaxWidth().testTag("run_report_button"),
          ) {
            Text("عرض التقرير")
          }
        }
      }
    }

    if (uiState.isLoadingReports && uiState.reports == null) {
      item { RattilLoadingView() }
      return@LazyColumn
    }

    if (uiState.errorMessage != null && uiState.reports == null) {
      item { RattilErrorView(message = uiState.errorMessage, onRetry = { viewModel.loadReports(fromDate, toDate) }) }
      return@LazyColumn
    }

    val report = uiState.reports ?: return@LazyColumn

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RattilStatCard(
          title = "الحصص المسجلة",
          value = "${report.totals.sessions}",
          icon = Icons.Filled.EventAvailable,
          accentColor = RattilInfo,
          accentBackground = RattilInfoBg,
          modifier = Modifier.weight(1f),
        )
        RattilStatCard(
          title = "حالات الحضور",
          value = "${report.totals.present}",
          icon = Icons.Filled.CheckCircle,
          accentColor = RattilSuccess,
          accentBackground = RattilSuccessBg,
          modifier = Modifier.weight(1f),
        )
      }
    }
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RattilStatCard(
          title = "إجمالي السجلات",
          value = "${report.totals.records}",
          icon = Icons.Filled.BarChart,
          accentColor = RattilWarning,
          accentBackground = RattilWarningBg,
          modifier = Modifier.weight(1f),
        )
        RattilStatCard(
          title = "سجلات التسميع",
          value = "${report.totals.memorizationCount}",
          icon = Icons.AutoMirrored.Filled.MenuBook,
          accentColor = RattilError,
          accentBackground = RattilErrorBg,
          modifier = Modifier.weight(1f),
        )
      }
    }

    item {
      Text("ملخص أداء وحضور الطلاب", style = MaterialTheme.typography.titleMedium)
    }

    if (report.students.isEmpty()) {
      item {
        RattilEmptyView(
          title = "لا توجد سجلات حضور ضمن الفترة",
          subtitle = "عدّل نطاق التاريخ واضغط على عرض التقرير.",
        )
      }
    } else {
      items(report.students, key = { it.id }) { st ->
        val pct = if (st.total > 0) (100f * st.present / st.total) else 0f
        RattilSectionCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(st.name, style = MaterialTheme.typography.titleSmall)
              Text(
                text = "السجلات: ${st.total} · حاضر: ${st.present} · غائب: ${st.absent}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            RattilStatusPill(
              text = String.format(Locale.US, "%.1f%%", pct),
              tone = if (pct >= 80f) PillTone.SUCCESS else if (pct >= 50f) PillTone.WARNING else PillTone.ERROR,
            )
          }
        }
      }
    }
  }
}
