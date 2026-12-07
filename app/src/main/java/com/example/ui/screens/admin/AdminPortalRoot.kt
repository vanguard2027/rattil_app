package com.example.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.UserDto
import com.example.ui.components.NavTabItem
import com.example.ui.components.RattilAdaptivePortalScaffold
import com.example.ui.screens.shared.AttendanceFeatureContent
import com.example.ui.screens.shared.MemorizationFeatureContent
import com.example.ui.viewmodel.AdminUiState
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.OperationsUiState
import com.example.ui.viewmodel.OperationsViewModel

@Composable
fun AdminPortalRoot(
  user: UserDto,
  adminViewModel: AdminViewModel,
  adminUiState: AdminUiState,
  operationsViewModel: OperationsViewModel,
  operationsUiState: OperationsUiState,
  onLogout: () -> Unit,
) {
  var selectedTab by rememberSaveable { mutableStateOf("dashboard") }
  var centerSubTab by rememberSaveable { mutableStateOf("circles") }
  var opsSubTab by rememberSaveable { mutableStateOf("attendance") }

  LaunchedEffect(user.id) {
    adminViewModel.loadDashboard()
    adminViewModel.loadCircles()
  }

  val tabs = listOf(
    NavTabItem("dashboard", "الرئيسية", Icons.Filled.Dashboard),
    NavTabItem("students", "الطلاب", Icons.Filled.Person),
    NavTabItem("center", "المركز", Icons.Filled.Groups),
    NavTabItem("operations", "المتابعة", Icons.Filled.EventAvailable),
    NavTabItem("reports", "التقارير", Icons.Filled.BarChart),
  )

  val title = when (selectedTab) {
    "students" -> "إدارة الطلاب"
    "center" -> when (centerSubTab) {
      "teachers" -> "إدارة المحفّظين"
      "courses" -> "إدارة الدورات"
      else -> "إدارة الحلقات"
    }
    "operations" -> if (opsSubTab == "memorization") "الحفظ والمراجعة" else "الحضور والغياب"
    "reports" -> "التقارير"
    else -> "لوحة المدير"
  }

  val bannerMsg = adminUiState.errorMessage
    ?: adminUiState.successMessage
    ?: operationsUiState.errorMessage
    ?: operationsUiState.successMessage
  val bannerErr = adminUiState.errorMessage != null || operationsUiState.errorMessage != null

  RattilAdaptivePortalScaffold(
    title = title,
    roleSubtitle = "إدارة المركز",
    profileName = user.name,
    tabs = tabs,
    selectedTabKey = selectedTab,
    onSelectTab = { selectedTab = it },
    onRefresh = {
      when (selectedTab) {
        "dashboard" -> adminViewModel.loadDashboard()
        "students" -> adminViewModel.loadStudents()
        "center" -> when (centerSubTab) {
          "teachers" -> adminViewModel.loadTeachers()
          "courses" -> adminViewModel.loadCourses()
          else -> adminViewModel.loadCircles()
        }
        "operations" -> if (opsSubTab == "memorization") operationsViewModel.loadMemorization() else operationsViewModel.loadSessions()
        "reports" -> adminViewModel.loadReports()
      }
    },
    onLogout = onLogout,
    isRefreshing = when (selectedTab) {
      "students" -> adminUiState.isLoadingStudents
      "center" -> if (centerSubTab == "teachers") adminUiState.isLoadingTeachers
        else if (centerSubTab == "courses") adminUiState.isLoadingCourses else adminUiState.isLoadingCircles
      "operations" -> if (opsSubTab == "memorization") operationsUiState.isLoadingMemorization else operationsUiState.isLoadingSessions
      "reports" -> adminUiState.isLoadingReports
      else -> adminUiState.isLoadingDashboard
    },
    bannerMessage = bannerMsg,
    bannerIsError = bannerErr,
    onDismissBanner = {
      adminViewModel.clearMessages()
      operationsViewModel.clearMessages()
    },
  ) { screenKey, _ ->
    when (screenKey) {
      "dashboard" -> AdminDashboardScreen(
        user = user,
        uiState = adminUiState,
        onRetry = adminViewModel::loadDashboard,
        onNavigateTab = { selectedTab = it },
        onOpenCenterSubTab = { sub ->
          centerSubTab = sub
          selectedTab = "center"
        },
        onOpenOpsSubTab = { sub ->
          opsSubTab = sub
          selectedTab = "operations"
        },
      )
      "students" -> AdminStudentsScreen(
        viewModel = adminViewModel,
        uiState = adminUiState,
      )
      "center" -> Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.Center,
        ) {
          val options = listOf("circles" to "الحلقات", "teachers" to "المحفّظون", "courses" to "الدورات")
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (key, label) ->
              SegmentedButton(
                selected = centerSubTab == key,
                onClick = { centerSubTab = key },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
              ) {
                Text(label, style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
        when (centerSubTab) {
          "teachers" -> AdminTeachersScreen(adminViewModel, adminUiState)
          "courses" -> AdminCoursesScreen(adminViewModel, adminUiState)
          else -> AdminCirclesScreen(adminViewModel, adminUiState)
        }
      }
      "operations" -> Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.Center,
        ) {
          val options = listOf("attendance" to "الحضور والغياب", "memorization" to "الحفظ والمراجعة")
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (key, label) ->
              SegmentedButton(
                selected = opsSubTab == key,
                onClick = { opsSubTab = key },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
              ) {
                Text(label, style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
        if (opsSubTab == "memorization") {
          MemorizationFeatureContent(
            isAdmin = true,
            viewModel = operationsViewModel,
            uiState = operationsUiState,
          )
        } else {
          AttendanceFeatureContent(
            isAdmin = true,
            circlesForSessionCreation = adminUiState.circles,
            viewModel = operationsViewModel,
            uiState = operationsUiState,
          )
        }
      }
      "reports" -> AdminReportsScreen(
        viewModel = adminViewModel,
        uiState = adminUiState,
      )
    }
  }
}
