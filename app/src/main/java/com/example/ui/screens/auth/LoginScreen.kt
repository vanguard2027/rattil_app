package com.example.ui.screens.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RattilPrimaryButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RattilSecondaryButton as OutlinedButton
import com.example.ui.components.RattilTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import kotlin.math.sqrt
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.RattilFeedbackBanner
import com.example.ui.components.RattilLogoMark
import com.example.ui.theme.RattilGold
import com.example.ui.theme.RattilOnGold
import com.example.ui.theme.RattilForest
import com.example.ui.theme.RattilForestDeep
import com.example.ui.theme.RattilSuccess
import com.example.ui.viewmodel.AuthUiState
import com.example.ui.viewmodel.SessionStatus

@Composable
fun LoginScreen(
  uiState: AuthUiState,
  onLogin: (String, String) -> Unit,
  onUpdateServerUrl: (String) -> Unit,
  onClearMessages: () -> Unit,
  onRetrySession: () -> Unit,
  onBackToWelcome: () -> Unit,
) {
  val context = LocalContext.current
  var username by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var passwordVisible by rememberSaveable { mutableStateOf(false) }
  var showServerDialog by rememberSaveable { mutableStateOf(false) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .siteLoginBackdrop()
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_rattil_hero_1796547655834),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .matchParentSize()
        .alpha(0.08f),
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 460.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 18.dp),
      ) {
        // شريط علوي أخضر مثل .login-card::before في الموقع
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(Brush.horizontalGradient(listOf(SiteGreen, SiteGreenLight))),
        )
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 28.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              RattilLogoMark(sizeDp = 46)
              Text(
                text = "رَتِّل",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
              )
            }
            IconButton(
              onClick = { showServerDialog = true },
              modifier = Modifier.testTag("server_settings_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Dns,
                contentDescription = stringResource(R.string.cd_server_settings),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color(0xFFE7F3EC),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .background(SiteGoldDeep, RoundedCornerShape(999.dp)),
              )
              Text(
                text = "أهلًا بعودتك",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = SiteGreen,
              )
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "تسجيل الدخول",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
          )
          Text(
            text = "أدخل بيانات حسابك للمتابعة.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Spacer(modifier = Modifier.height(16.dp))

          if (!uiState.errorMessage.isNullOrBlank()) {
            RattilFeedbackBanner(
              message = uiState.errorMessage,
              isError = true,
              onDismiss = onClearMessages,
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (uiState.sessionStatus in setOf(
                SessionStatus.OFFLINE_UNVERIFIED,
                SessionStatus.STORAGE_RETRY_REQUIRED,
              )
            ) {
              TextButton(onClick = onRetrySession, enabled = !uiState.isLoading) {
                Text("إعادة التحقق من الجلسة")
              }
              Spacer(modifier = Modifier.height(8.dp))
            }
          } else if (!uiState.infoMessage.isNullOrBlank()) {
            RattilFeedbackBanner(
              message = uiState.infoMessage,
              isError = false,
              onDismiss = onClearMessages,
            )
            Spacer(modifier = Modifier.height(12.dp))
          }

          RattilTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("اسم المستخدم") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Ascii,
              imeAction = ImeAction.Next,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("login_username_input"),
          )

          Spacer(modifier = Modifier.height(12.dp))

          RattilTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("كلمة المرور") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            trailingIcon = {
              IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                  imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription = stringResource(R.string.cd_toggle_password),
                )
              }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Password,
              imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
              onDone = {
                if (!uiState.isLoading) onLogin(username, password)
              }
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("login_password_input"),
          )

          Spacer(modifier = Modifier.height(18.dp))

          Button(
            onClick = { onLogin(username, password) },
            enabled = !uiState.isLoading,
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = Color.Transparent,
              contentColor = SiteOnGold,
              disabledContainerColor = Color.Transparent,
              disabledContentColor = SiteOnGold.copy(alpha = 0.6f),
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .goldButton()
              .testTag("login_submit_button"),
          ) {
            if (uiState.isLoading) {
              CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = RattilOnGold,
              )
            } else {
              Text(
                text = "تسجيل الدخول",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          DashedDivider()
          Spacer(modifier = Modifier.height(10.dp))

          TextButton(
            onClick = {
              val msg = "https://wa.me/970567252624?text=%D8%A7%D9%84%D8%B3%D9%84%D8%A7%D9%85%20%D8%B9%D9%84%D9%8A%D9%83%D9%85%D8%8C%20%D8%A3%D8%B1%D8%BA%D8%A8%20%D9%81%D9%8A%20%D8%A5%D9%86%D8%B4%D8%A7%D8%A1%20%D8%AD%D8%B3%D8%A7%D8%A8%20%D9%81%D9%8A%20%D9%85%D9%86%D8%B8%D9%88%D9%85%D8%A9%20%D8%B1%D9%8E%D8%AA%D9%90%D9%91%D9%84."
              runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(msg))) }
            },
            modifier = Modifier.align(Alignment.CenterHorizontally),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Chat,
              contentDescription = null,
              tint = RattilSuccess,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "كل بداية مع القرآن تبدأ بخطوة… تواصل مع الإدارة لاستلام حسابك.",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
              color = SiteGreen,
            )
          }

          OutlinedButton(
            onClick = { showServerDialog = true },
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.Dns, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "خادم API: ${uiState.baseUrl}",
              style = MaterialTheme.typography.bodySmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      TextButton(
        onClick = onBackToWelcome,
        modifier = Modifier.testTag("login_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = null,
          tint = Color.White,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("العودة إلى الصفحة الرئيسية", color = Color.White.copy(alpha = 0.85f), fontWeight = FontWeight.Bold)
      }
    }
  }

  if (showServerDialog) {
    var draftUrl by remember { mutableStateOf(uiState.baseUrl) }
    AlertDialog(
      onDismissRequest = { showServerDialog = false },
      title = { Text("إعدادات خادم Laravel API") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "أدخل عنوان خادم Laravel المتصل بقاعدة البيانات (مثال: https://domain.com/api/v1/ أو http://10.0.2.2:8000/api/v1/).",
            style = MaterialTheme.typography.bodySmall,
          )
          RattilTextField(
            value = draftUrl,
            onValueChange = { draftUrl = it },
            label = { Text("رابط الخادم (Base URL)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("server_url_input"),
          )
          if (BuildConfig.DEBUG) {
            Text(
              text = "اختصارات التطوير للمحاكي:",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
              onClick = { draftUrl = "http://10.0.2.2/rattil/public/api/v1/" },
            ) {
              Text("XAMPP المحلي (10.0.2.2/rattil/public/api/v1/)", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateServerUrl(draftUrl)
            showServerDialog = false
          },
          modifier = Modifier.testTag("save_server_url_button"),
        ) {
          Text("حفظ")
        }
      },
      dismissButton = {
        TextButton(onClick = { showServerDialog = false }) {
          Text("إلغاء")
        }
      },
    )
  }
}

// ───────── ألوان وأدوات مطابقة لموقع رتّل ─────────
private val HeroDark = Color(0xFF08170F)
private val HeroMid = Color(0xFF0F3D2C)
private val HeroEnd = Color(0xFF1C5A3F)
private val SiteGreen = Color(0xFF166A4A)
private val SiteGreenMid = Color(0xFF1F7A56)
private val SiteGreenLight = Color(0xFF3CB887)
private val SiteGold = Color(0xFFE8B84A)
private val SiteGoldDeep = Color(0xFFC99A2E)
private val SiteOnGold = Color(0xFF3B2A05)
private val SiteLine = Color(0xFFDCE6E0)

@Composable
private fun DashedDivider() {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(1.dp)
      .drawBehind {
        drawLine(
          color = SiteLine,
          start = Offset(0f, 0f),
          end = Offset(size.width, 0f),
          strokeWidth = 1.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
        )
      },
  )
}

private fun Modifier.goldButton(): Modifier = this
  .shadow(10.dp, RoundedCornerShape(999.dp), ambientColor = SiteGoldDeep, spotColor = SiteGoldDeep)
  .background(
    Brush.linearGradient(listOf(Color(0xFFF3CF72), SiteGoldDeep)),
    RoundedCornerShape(999.dp),
  )

private fun Modifier.siteLoginBackdrop(): Modifier = this.drawBehind {
  drawRect(
    Brush.linearGradient(
      colors = listOf(HeroDark, HeroMid, HeroEnd),
      start = Offset.Zero,
      end = Offset(size.width, size.height),
    ),
  )
  fun blob(center: Offset, radius: Float, color: Color) {
    drawCircle(
      brush = Brush.radialGradient(listOf(color, Color.Transparent), center = center, radius = radius),
      radius = radius,
      center = center,
    )
  }
  blob(Offset(size.width * 0.95f, 0f), 190.dp.toPx(), SiteGreenLight.copy(alpha = 0.4f))
  blob(Offset(size.width * 0.05f, size.height), 210.dp.toPx(), SiteGreenMid.copy(alpha = 0.5f))
  blob(Offset(size.width * 0.45f, size.height * 0.55f), 110.dp.toPx(), SiteGold.copy(alpha = 0.12f))
  drawSitePattern()
}

private fun DrawScope.drawSitePattern() {
  val cell = 40.dp.toPx()
  val half = cell / 2f
  val dia = cell * 0.707f
  val stroke = Stroke(width = 1.dp.toPx())
  val cx0 = size.width * 0.5f
  val cy0 = size.height * 0.5f
  val cols = (size.width / cell).toInt() + 1
  val rows = (size.height / cell).toInt() + 1
  for (i in 0..cols) {
    for (j in 0..rows) {
      if ((i + j) % 2 != 0) continue
      val x = i * cell
      val y = j * cell
      val dx = (x - cx0) / (size.width * 0.5f)
      val dy = (y - cy0) / (size.height * 0.5f)
      val fade = (1f - (sqrt(dx * dx + dy * dy) - 0.3f) / 0.45f).coerceIn(0f, 1f)
      if (fade <= 0f) continue
      val lineColor = SiteGold.copy(alpha = 0.2f * fade)
      drawRect(lineColor, topLeft = Offset(x - half, y - half), size = Size(cell, cell), style = stroke)
      val diamond = Path().apply {
        moveTo(x, y - dia)
        lineTo(x + dia, y)
        lineTo(x, y + dia)
        lineTo(x - dia, y)
        close()
      }
      drawPath(diamond, lineColor, style = stroke)
      drawCircle(SiteGold.copy(alpha = 0.22f * fade), radius = 2.2.dp.toPx(), center = Offset(x, y))
    }
  }
}
