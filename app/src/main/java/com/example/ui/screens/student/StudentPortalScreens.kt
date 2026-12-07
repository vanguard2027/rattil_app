package com.example.ui.screens.student

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import com.example.ui.components.RattilPrimaryButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RattilSecondaryButton as OutlinedButton
import com.example.ui.components.RattilTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.UserDto
import com.example.domain.QuranCatalog
import com.example.ui.components.NavTabItem
import com.example.ui.components.PillTone
import com.example.ui.components.RattilAdaptivePortalScaffold
import com.example.ui.components.RattilDropdownField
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
import com.example.ui.theme.RattilGoldContainer
import com.example.ui.theme.RattilOnGold
import com.example.ui.theme.RattilSuccess
import com.example.ui.theme.RattilSuccessBg
import com.example.ui.theme.RattilWarning
import com.example.ui.theme.RattilWarningBg
import com.example.ui.viewmodel.StudentUiState
import com.example.ui.viewmodel.StudentViewModel

@Composable
fun StudentPortalRoot(
  user: UserDto,
  viewModel: StudentViewModel,
  uiState: StudentUiState,
  onLogout: () -> Unit,
) {
  var selectedTab by rememberSaveable { mutableStateOf("dashboard") }

  LaunchedEffect(user.id) {
    viewModel.loadDashboard()
    viewModel.loadNotifications()
  }

  val unread = uiState.dashboard?.unreadNotificationsCount
    ?: uiState.notifications?.unreadCount
    ?: 0

  val tabs = listOf(
    NavTabItem("dashboard", "لوحتي", Icons.Filled.Dashboard),
    NavTabItem("notifications", "الإشعارات", Icons.Filled.Notifications, unread),
    NavTabItem("profile", "ملفي", Icons.Filled.Person),
  )

  val title = when (selectedTab) {
    "notifications" -> "الإشعارات"
    "profile" -> "البيانات الشخصية"
    else -> "لوحة الطالب"
  }

  RattilAdaptivePortalScaffold(
    title = title,
    roleSubtitle = "مساحة الطالب",
    profileName = user.name,
    onOpenProfile = { selectedTab = "profile" },
    onOpenNotifications = { selectedTab = "notifications" },
    notificationCount = unread,
    tabs = tabs,
    selectedTabKey = selectedTab,
    onSelectTab = { selectedTab = it },
    onRefresh = {
      if (selectedTab == "notifications") viewModel.loadNotifications() else viewModel.loadDashboard()
    },
    onLogout = onLogout,
    isRefreshing = uiState.isLoading || uiState.isSavingProfile,
    bannerMessage = uiState.errorMessage ?: uiState.successMessage,
    bannerIsError = uiState.errorMessage != null,
    onDismissBanner = viewModel::clearMessages,
  ) { screenKey, _ ->
    when (screenKey) {
      "dashboard" -> StudentDashboardScreen(
        user = user,
        uiState = uiState,
        onRetry = viewModel::loadDashboard,
        onOpenProfile = { selectedTab = "profile" },
        onOpenNotifications = { selectedTab = "notifications" },
      )
      "notifications" -> StudentNotificationsScreen(
        uiState = uiState,
        onRefresh = viewModel::loadNotifications,
        onMarkRead = viewModel::markNotificationRead,
      )
      "profile" -> StudentProfileScreen(
        user = user,
        uiState = uiState,
        onSaveProfile = viewModel::updateProfile,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentDashboardScreen(
  user: UserDto,
  uiState: StudentUiState,
  onRetry: () -> Unit,
  onOpenProfile: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val dashboard = uiState.dashboard

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      RattilHeroBanner(
        eyebrow = "رحلتك في الحفظ",
        title = "مرحبًا، ${user.name}",
        subtitle = "ملخص الحلقة والحضور وسجل التسميع الخاص بك.",
      )
    }

    if (uiState.isLoading && dashboard == null) {
      item { RattilLoadingView() }
      return@LazyColumn
    }

    if (uiState.errorMessage != null && dashboard == null) {
      item { RattilErrorView(message = uiState.errorMessage, onRetry = onRetry) }
      return@LazyColumn
    }

    val student = dashboard?.student
    if (student == null) {
      item {
        RattilEmptyView(
          title = "ملف الطالب غير مرتبط بهذا الحساب",
          subtitle = "يرجى التواصل مع إدارة المركز لربط الملف.",
        )
      }
      return@LazyColumn
    }

    item {
      val needsCompletion = student.birthDate.isNullOrBlank() ||
        student.address.isNullOrBlank() ||
        student.school.isNullOrBlank() ||
        student.grade.isNullOrBlank()
      RattilSectionCard(title = "البيانات الشخصية والتعليمية") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (needsCompletion) {
              "يرجى إكمال بيانات الطالب الشخصية والتعليمية."
            } else {
              "يمكنكم مراجعة بيانات الطالب وتحديثها في أي وقت."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = onOpenProfile,
            colors = ButtonDefaults.buttonColors(
              containerColor = RattilGold,
              contentColor = RattilOnGold,
            ),
            modifier = Modifier.testTag("student_open_profile_button"),
          ) {
            Text(if (needsCompletion) "إكمال البيانات" else "تعديل")
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        RattilStatCard(
          title = "حالات الحضور",
          value = "${dashboard.presentCount}",
          icon = Icons.Filled.CheckCircle,
          accentColor = RattilSuccess,
          accentBackground = RattilSuccessBg,
          modifier = Modifier.weight(1f),
        )
        RattilStatCard(
          title = "حالات الغياب",
          value = "${dashboard.absentCount}",
          icon = Icons.Filled.EventAvailable,
          accentColor = RattilError,
          accentBackground = RattilErrorBg,
          modifier = Modifier.weight(1f),
        )
      }
    }

    item {
      RattilSectionCard(
        title = "إشعارات المركز",
        trailingAction = {
          RattilStatusPill(
            text = "${dashboard.unreadNotificationsCount} غير مقروء",
            tone = if (dashboard.unreadNotificationsCount > 0) PillTone.WARNING else PillTone.NEUTRAL,
          )
        },
      ) {
        OutlinedButton(
          onClick = onOpenNotifications,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("عرض الإشعارات")
        }
      }
    }

    // Active Circle
    item {
      val circle = dashboard.activeCircle
      RattilSectionCard(title = "حلقتك الحالية") {
        if (circle != null) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              modifier = Modifier.size(44.dp),
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(circle.name, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "المحفّظ: ${circle.teacherName ?: "غير محدد"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "${QuranCatalog.stageLabel(circle.educationStage)} · ${circle.studyDays?.ifBlank { null } ?: "أيام التحفيظ غير محددة"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        } else {
          Text(
            text = "لا توجد حلقة نشطة مسجلة لك حالياً.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Quran Progress
    item {
      val testedCount = student.testedJuz.size
      RattilSectionCard(
        title = "متابعة القرآن الكريم",
        trailingAction = {
          RattilStatusPill(text = "$testedCount / 30 جزء", tone = PillTone.INFO)
        },
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Text(
            text = "موضعي الحالي: ${student.currentSurah ?: "غير محدد"}${student.currentAyah?.let { " · الآية $it" } ?: ""}",
            style = MaterialTheme.typography.titleSmall,
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
          progress = { (testedCount / 30f).coerceIn(0f, 1f) },
          color = RattilGold,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(8.dp)),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("الأجزاء التي اختُبرت فيها:", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(8.dp))
        if (student.testedJuz.isEmpty()) {
          Text(
            text = "لم تُسجّل أجزاء بعد.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            student.testedJuz.sorted().forEach { juz ->
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = RattilGoldContainer,
              ) {
                Text(
                  text = "الجزء $juz",
                  style = MaterialTheme.typography.labelMedium,
                  color = RattilOnGold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
              }
            }
          }
        }
      }
    }

    item {
      val achievements = buildList {
        if (student.testedJuz.isNotEmpty()) add("أول جزء مختبَر")
        if (student.testedJuz.size >= 5) add("5 أجزاء مختبرة")
        if (student.testedJuz.size >= 30) add("اختُبرت في الأجزاء كاملة")
        if (dashboard.memorizationRecords.isNotEmpty()) add("أول تسميع موثّق")
        if (dashboard.presentCount >= 10) add("10 مرات حضور")
      }
      RattilSectionCard(
        title = "إنجازاتك",
        trailingAction = {
          RattilStatusPill(
            text = "${achievements.size} إنجاز",
            tone = if (achievements.isEmpty()) PillTone.NEUTRAL else PillTone.WARNING,
          )
        },
      ) {
        if (achievements.isEmpty()) {
          Text(
            "ابدأ بتسجيل تقدمك، وستظهر إنجازاتك هنا من سجلاتك المعتمدة.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            achievements.forEach { achievement ->
              Surface(shape = RoundedCornerShape(999.dp), color = RattilGoldContainer) {
                Text(
                  achievement,
                  style = MaterialTheme.typography.labelMedium,
                  color = RattilOnGold,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
              }
            }
          }
        }
      }
    }

    // Memorization & Revision
    item {
      RattilSectionCard(title = "سجل الحفظ والمراجعة والتقييمات") {
        if (dashboard.memorizationRecords.isEmpty()) {
          Text(
            text = "لا توجد سجلات تسميع بعد.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            dashboard.memorizationRecords.forEachIndexed { idx, rec ->
              if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${rec.surah} (${rec.fromAyah}–${rec.toAyah})",
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Text(
                    text = "${rec.recitedAt} · المحفّظ: ${rec.teacherName.ifBlank { "—" }}${rec.amount?.let { " · $it" } ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (!rec.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "ملاحظة: ${rec.notes}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
                RattilStatusPill(
                  text = if (rec.recordType == "revision") "مراجعة" else "حفظ",
                  tone = if (rec.recordType == "revision") PillTone.INFO else PillTone.SUCCESS,
                )
              }
            }
          }
        }
      }
    }

    // Attendance history
    item {
      RattilSectionCard(title = "سجل الحضور والغياب") {
        if (dashboard.attendanceRecords.isEmpty()) {
          Text(
            text = "لا توجد سجلات حضور بعد.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            dashboard.attendanceRecords.forEachIndexed { idx, rec ->
              if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(rec.circleName.ifBlank { "الحلقة" }, style = MaterialTheme.typography.titleSmall)
                  Text(
                    text = rec.sessionDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                RattilStatusPill(
                  text = if (rec.status == "present") "حاضر" else "غائب",
                  tone = if (rec.status == "present") PillTone.SUCCESS else PillTone.ERROR,
                )
              }
            }
          }
        }
      }
    }

    // Enrolled courses
    item {
      RattilSectionCard(title = "الدورات المسجل بها") {
        if (dashboard.courseEnrollments.isEmpty()) {
          Text(
            text = "لا توجد دورات مسجل بها حالياً.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            dashboard.courseEnrollments.forEachIndexed { idx, ce ->
              if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Filled.Bookmark, contentDescription = null, tint = RattilWarning)
                  Column {
                    Text(ce.courseName, style = MaterialTheme.typography.titleSmall)
                    Text(
                      text = "تاريخ التسجيل: ${ce.enrolledAt}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                RattilStatusPill(
                  text = if (ce.status == "active") "نشط" else ce.status,
                  tone = if (ce.status == "active") PillTone.SUCCESS else PillTone.NEUTRAL,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StudentNotificationsScreen(
  uiState: StudentUiState,
  onRefresh: () -> Unit,
  onMarkRead: (Long) -> Unit,
) {
  val data = uiState.notifications
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (uiState.isLoading && data == null) {
      item { RattilLoadingView() }
      return@LazyColumn
    }

    if (uiState.errorMessage != null && data == null) {
      item { RattilErrorView(message = uiState.errorMessage, onRetry = onRefresh) }
      return@LazyColumn
    }

    val messages = data?.messages.orEmpty()
    if (messages.isEmpty()) {
      item {
        RattilEmptyView(
          title = "لا توجد إشعارات حالياً",
          subtitle = "ستظهر هنا أي رسالة تصلك من إدارة المركز.",
        )
      }
    } else {
      items(messages, key = { it.id }) { msg ->
        val isUnread = msg.readAt.isNullOrBlank()
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(
            width = if (isUnread) 1.5.dp else 1.dp,
            color = if (isUnread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
          ),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = msg.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
              )
              RattilStatusPill(
                text = if (isUnread) "جديد" else "مقروء",
                tone = if (isUnread) PillTone.WARNING else PillTone.NEUTRAL,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = msg.body, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${msg.senderName ?: "إدارة المركز"} · ${msg.createdAt}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (isUnread) {
                OutlinedButton(
                  onClick = { onMarkRead(msg.id) },
                  modifier = Modifier.testTag("mark_read_button_${msg.id}"),
                ) {
                  Text("تحديد كمقروء")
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
private fun StudentProfileScreen(
  user: UserDto,
  uiState: StudentUiState,
  onSaveProfile: (String, String, String, String, String, String, String, String) -> Unit,
) {
  val student = uiState.dashboard?.student
  var name by rememberSaveable(student?.name) { mutableStateOf(student?.name ?: user.name) }
  var birthDate by rememberSaveable(student?.birthDate) { mutableStateOf(student?.birthDate.orEmpty()) }
  var address by rememberSaveable(student?.address) { mutableStateOf(student?.address.orEmpty()) }
  var school by rememberSaveable(student?.school) { mutableStateOf(student?.school.orEmpty()) }
  var grade by rememberSaveable(student?.grade) { mutableStateOf(student?.grade.orEmpty()) }
  var phone by rememberSaveable(student?.phone) { mutableStateOf(student?.phone.orEmpty()) }
  var guardianPhone by rememberSaveable(student?.guardianPhone) { mutableStateOf(student?.guardianPhone.orEmpty()) }
  var countryCode by rememberSaveable(student?.guardianPhoneCountryCode) {
    mutableStateOf(student?.guardianPhoneCountryCode ?: "+970")
  }
  val profileFieldCount = listOf(name, birthDate, address, school, grade, guardianPhone).count { it.isNotBlank() }
  val profileCompletion = (profileFieldCount * 100) / 6

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    RattilSectionCard(
      title = "اكتمال الملف",
      trailingAction = {
        RattilStatusPill(
          text = "$profileCompletion%",
          tone = if (profileCompletion == 100) PillTone.SUCCESS else PillTone.WARNING,
        )
      },
    ) {
      Text(
        "$profileFieldCount من 6 حقول أساسية مكتملة",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { profileCompletion / 100f },
        color = RattilGold,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
      )
    }

    RattilSectionCard(title = "البيانات الشخصية والتعليمية") {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "اسم المستخدم: ${user.username} · المرحلة: ${QuranCatalog.stageLabel(student?.educationStage)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RattilTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("الاسم الكامل *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("student_profile_name"),
        )
        RattilTextField(
          value = birthDate,
          onValueChange = { birthDate = it },
          label = { Text("تاريخ الميلاد (YYYY-MM-DD) *") },
          placeholder = { Text("2012-05-15") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("student_profile_birth_date"),
        )
        RattilTextField(
          value = address,
          onValueChange = { address = it },
          label = { Text("العنوان *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        RattilTextField(
          value = school,
          onValueChange = { school = it },
          label = { Text("المدرسة *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        RattilTextField(
          value = grade,
          onValueChange = { grade = it },
          label = { Text("الصف *") },
          placeholder = { Text("مثال: الصف الخامس") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        RattilTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("هاتف الطالب (اختياري)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        RattilDropdownField(
          label = "مقدمة رقم ولي الأمر *",
          selectedLabel = countryCode,
          options = listOf("+970" to "+970 (فلسطين)", "+972" to "+972"),
          onSelect = { countryCode = it },
        )
        RattilTextField(
          value = guardianPhone,
          onValueChange = { guardianPhone = it },
          label = { Text("هاتف ولي الأمر *") },
          placeholder = { Text("0591234567") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("student_profile_guardian_phone"),
        )
        Button(
          onClick = {
            onSaveProfile(name, birthDate, address, school, grade, phone, guardianPhone, countryCode)
          },
          enabled = !uiState.isSavingProfile,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("student_profile_save_button"),
        ) {
          if (uiState.isSavingProfile) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
          } else {
            Text("حفظ البيانات", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
