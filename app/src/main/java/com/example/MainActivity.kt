package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.local.SessionManager
import com.example.data.model.UserRole
import com.example.data.remote.RattilApiClient
import com.example.data.remote.RattilRepository
import com.example.ui.components.RattilLogoMark
import com.example.ui.screens.admin.AdminPortalRoot
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.WelcomeScreen
import com.example.ui.screens.student.StudentPortalRoot
import com.example.ui.screens.teacher.TeacherPortalRoot
import com.example.ui.theme.RattilTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.OperationsViewModel
import com.example.ui.viewmodel.StudentViewModel
import com.example.ui.viewmodel.TeacherViewModel
import com.example.ui.viewmodel.SessionStatus

@Composable
private fun RattilSplashScreen() {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(Color(0xFF08170F), Color(0xFF0F3D2C)))),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      RattilLogoMark(sizeDp = 88)
      Text(
        text = "رَتِّل",
        style = MaterialTheme.typography.headlineLarge,
        color = Color.White,
      )
      Text(
        text = "رفيق رحلتك مع القرآن الكريم",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.78f),
      )
      Spacer(modifier = Modifier.height(8.dp))
      CircularProgressIndicator(color = Color(0xFFE8B84A), strokeWidth = 3.dp)
    }
  }
}

object RattilRoutes {
  const val WELCOME = "welcome"
  const val LOGIN = "login"
  const val ADMIN = "admin"
  const val TEACHER = "teacher"
  const val STUDENT = "student"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val appContext = applicationContext
    setContent {
      RattilTheme {
        val sessionManager = remember { SessionManager(appContext) }
        val apiClient = remember { RattilApiClient(sessionManager) }
        val repository = remember { RattilRepository(apiClient, sessionManager) }
        RattilAppNavigation(
          repository = repository,
          sessionManager = sessionManager,
        )
      }
    }
  }
}

@Composable
private fun RattilAppNavigation(
  repository: RattilRepository,
  sessionManager: SessionManager,
) {
  val authViewModel: AuthViewModel = viewModel(
    factory = AuthViewModel.Factory(repository, sessionManager)
  )
  val authState by authViewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()

  if (!authState.isInitialized) {
    RattilSplashScreen()
    return
  }

  val targetRouteForUser = authState.currentUser?.let { user ->
    when (UserRole.fromRaw(user.role)) {
      UserRole.ADMIN -> RattilRoutes.ADMIN
      UserRole.TEACHER -> RattilRoutes.TEACHER
      UserRole.STUDENT -> RattilRoutes.STUDENT
    }
  }

  LaunchedEffect(targetRouteForUser, authState.sessionStatus) {
    val currentRoute = navController.currentBackStackEntry?.destination?.route
    if (targetRouteForUser != null) {
      if (currentRoute != targetRouteForUser) {
        navController.navigate(targetRouteForUser) {
          popUpTo(navController.graph.startDestinationId) { inclusive = true }
          launchSingleTop = true
        }
      }
    } else if (
      currentRoute in listOf(RattilRoutes.ADMIN, RattilRoutes.TEACHER, RattilRoutes.STUDENT) ||
      authState.sessionStatus == SessionStatus.OFFLINE_UNVERIFIED ||
      authState.sessionStatus == SessionStatus.STORAGE_RETRY_REQUIRED ||
      authState.sessionStatus == SessionStatus.VERIFICATION_FAILED ||
      authState.sessionStatus == SessionStatus.EXPIRED
    ) {
      navController.navigate(RattilRoutes.LOGIN) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
      }
    }
  }

  NavHost(
    navController = navController,
    startDestination = when {
      targetRouteForUser != null -> targetRouteForUser
      authState.sessionStatus in listOf(
        SessionStatus.OFFLINE_UNVERIFIED,
        SessionStatus.STORAGE_RETRY_REQUIRED,
        SessionStatus.VERIFICATION_FAILED,
        SessionStatus.EXPIRED,
      ) -> RattilRoutes.LOGIN
      else -> RattilRoutes.WELCOME
    },
  ) {
    composable(RattilRoutes.WELCOME) {
      WelcomeScreen(
        onNavigateToLogin = {
          navController.navigate(RattilRoutes.LOGIN) { launchSingleTop = true }
        },
      )
    }

    composable(RattilRoutes.LOGIN) {
      LoginScreen(
        uiState = authState,
        onLogin = authViewModel::login,
        onUpdateServerUrl = authViewModel::updateServerBaseUrl,
        onClearMessages = authViewModel::clearMessages,
        onRetrySession = authViewModel::retrySessionVerification,
        onBackToWelcome = {
          if (!navController.popBackStack()) {
            navController.navigate(RattilRoutes.WELCOME) { launchSingleTop = true }
          }
        },
      )
    }

    composable(RattilRoutes.ADMIN) {
      val user = authState.currentUser ?: return@composable
      val adminVm: AdminViewModel = viewModel(factory = AdminViewModel.Factory(repository))
      val opsVm: OperationsViewModel = viewModel(factory = OperationsViewModel.Factory(repository))
      val adminState by adminVm.uiState.collectAsStateWithLifecycle()
      val opsState by opsVm.uiState.collectAsStateWithLifecycle()
      AdminPortalRoot(
        user = user,
        adminViewModel = adminVm,
        adminUiState = adminState,
        operationsViewModel = opsVm,
        operationsUiState = opsState,
        onLogout = authViewModel::logout,
      )
    }

    composable(RattilRoutes.TEACHER) {
      val user = authState.currentUser ?: return@composable
      val teacherVm: TeacherViewModel = viewModel(factory = TeacherViewModel.Factory(repository))
      val opsVm: OperationsViewModel = viewModel(factory = OperationsViewModel.Factory(repository))
      val teacherState by teacherVm.uiState.collectAsStateWithLifecycle()
      val opsState by opsVm.uiState.collectAsStateWithLifecycle()
      TeacherPortalRoot(
        user = user,
        teacherViewModel = teacherVm,
        teacherUiState = teacherState,
        operationsViewModel = opsVm,
        operationsUiState = opsState,
        onLogout = authViewModel::logout,
      )
    }

    composable(RattilRoutes.STUDENT) {
      val user = authState.currentUser ?: return@composable
      val studentVm: StudentViewModel = viewModel(factory = StudentViewModel.Factory(repository))
      val studentState by studentVm.uiState.collectAsStateWithLifecycle()
      StudentPortalRoot(
        user = user,
        viewModel = studentVm,
        uiState = studentState,
        onLogout = authViewModel::logout,
      )
    }
  }
}
