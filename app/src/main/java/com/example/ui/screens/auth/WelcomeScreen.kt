package com.example.ui.screens.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import com.example.ui.components.RattilPrimaryButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RattilSecondaryButton as OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.RattilLogoMark
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.RattilSuccess
import kotlinx.coroutines.delay
import kotlin.math.sqrt

// ───────── ألوان موقع رتّل ─────────
private val HeroDark = Color(0xFF08170F)
private val HeroMid = Color(0xFF0F3D2C)
private val HeroEnd = Color(0xFF1C5A3F)
private val SiteGreen = Color(0xFF166A4A)
private val SiteGreenMid = Color(0xFF1F7A56)
private val SiteGreenLight = Color(0xFF3CB887)
private val SiteViolet = Color(0xFF5B4BB5)
private val SiteGold = Color(0xFFE8B84A)
private val SiteGoldDeep = Color(0xFFC99A2E)
private val SiteOnGold = Color(0xFF3B2A05)
private val SiteLine = Color(0xFFDCE6E0)

@Composable
fun WelcomeScreen(
  onNavigateToLogin: () -> Unit,
) {
  val context = LocalContext.current
  val verseWords = remember { listOf("وَلَقَدْ", "يَسَّرْنَا", "الْقُرْآنَ", "لِلذِّكْرِ", "فَهَلْ", "مِن", "مُّدَّكِرٍ") }
  var highlightedCount by remember { mutableIntStateOf(0) }
  val pageBg = MaterialTheme.colorScheme.background

  LaunchedEffect(Unit) {
    while (true) {
      for (i in 1..verseWords.size) {
        highlightedCount = i
        delay(650L)
      }
      delay(2200L)
      highlightedCount = 0
      delay(500L)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(pageBg)
      .verticalScroll(rememberScrollState()),
  ) {
    // Hero section
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .siteHeroBackdrop(pageBg),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_rattil_hero_1796547655834),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .matchParentSize()
          .alpha(0.12f),
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(modifier = Modifier.widthIn(max = 1040.dp)) {
          BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 720.dp
            if (isWide) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                HeroCopyColumn(
                  onNavigateToLogin = onNavigateToLogin,
                  modifier = Modifier.weight(1.1f),
                )
                MushafVerseCard(
                  words = verseWords,
                  highlightedCount = highlightedCount,
                  modifier = Modifier.weight(0.9f),
                )
              }
            } else {
              Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(24.dp),
              ) {
                HeroCopyColumn(onNavigateToLogin = onNavigateToLogin)
                MushafVerseCard(words = verseWords, highlightedCount = highlightedCount)
              }
            }
          }
        }
      }
    }

    // Main content body (يتداخل مع الموجة السفلية للهيرو مثل الموقع)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .pullUp(40.dp)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(start = 18.dp, end = 18.dp, bottom = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 1040.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
      ) {
        // 4 feature tiles
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val twoColumns = maxWidth < 700.dp
          val features = listOf(
            FeatureItem("حلقات منظّمة", "مواعيد واضحة لابنك", Icons.Filled.Groups, SiteGreen, Color(0xFFD8EFE3)),
            FeatureItem("متابعة الحضور", "اطمئنان على انتظامه", Icons.Filled.EventAvailable, SiteViolet, Color(0xFFE9E5FA)),
            FeatureItem("توثيق الحفظ", "سجل إنجاز لكل طالب", Icons.AutoMirrored.Filled.MenuBook, Color(0xFFBE3F58), Color(0xFFFDE4E8)),
            FeatureItem("مراجعة مستمرة", "تقدّم يظهر بوضوح", Icons.Filled.BarChart, Color(0xFFB7791F), Color(0xFFFDF0CF)),
          )
          if (twoColumns) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                FeatureTile(features[0], Modifier.weight(1f))
                FeatureTile(features[1], Modifier.weight(1f))
              }
              Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                FeatureTile(features[2], Modifier.weight(1f))
                FeatureTile(features[3], Modifier.weight(1f))
              }
            }
          } else {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
              features.forEach { FeatureTile(it, Modifier.weight(1f)) }
            }
          }
        }

        // Roles summary card
        Row(
          modifier = Modifier.height(IntrinsicSize.Min),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .width(5.dp)
              .fillMaxHeight()
              .clip(RoundedCornerShape(5.dp))
              .background(Brush.verticalGradient(listOf(SiteGold, SiteGreenLight))),
          )
          Column {
            Text(
              text = "أهلًا بكم… ولكلٍّ ما يحتاجه",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "للأهل طمأنينة، وللطالب إنجاز، وللزائر بابٌ مفتوح.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val isWide = maxWidth >= 720.dp
          val roles = listOf(
            Triple(
              "وليّ الأمر",
              "اطمئنان على ابنك ومعرفة بمسيرته مع القرآن.",
              listOf("معرفة موعد حلقة ابنك", "متابعة انتظامه في الحضور", "الاطّلاع على حفظه ومراجعته"),
            ),
            Triple(
              "الزائر",
              "تعرّف على المركز وحلقاته بكل سهولة.",
              listOf("التعرّف على المركز وحلقاته", "التواصل مع الإدارة لتسجيل طالب جديد", "متابعة أخبار المركز على فيسبوك"),
            ),
            Triple(
              "الطالب",
              "مسار تعلّمه واضح وإنجازه موثّق.",
              listOf("متابعة الحفظ والمراجعة", "معرفة مواعيد الحلقة", "متابعة سجل الحضور"),
            ),
          )
          if (isWide) {
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
              roles.forEachIndexed { i, (title, desc, bullets) ->
                RolePreviewCard(title, desc, bullets, roleStyles[i], Modifier.weight(1f))
              }
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
              roles.forEachIndexed { i, (title, desc, bullets) ->
                RolePreviewCard(title, desc, bullets, roleStyles[i], Modifier.fillMaxWidth())
              }
            }
          }
        }

        // Contact center card
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, SiteLine),
          elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        ) {
          Column {
            Box(
              modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                .background(Brush.horizontalGradient(listOf(SiteGold, SiteGreenLight))),
            )
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(SiteGreenMid, HeroMid))),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Filled.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    "هل لديك استفسار أو تودّ تسجيل ابنك؟",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                  )
                  Text(
                    "إدارة المركز بخدمتكم، تواصلوا معنا مباشرة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/970567252624"))
                    runCatching { context.startActivity(intent) }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = RattilSuccess),
                  modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("welcome_whatsapp_button"),
                ) {
                  Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("واتساب", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                  onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+970567252624"))
                    runCatching { context.startActivity(intent) }
                  },
                  modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("welcome_call_button"),
                ) {
                  Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("اتصال", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                  onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/profile.php?id=100064844764991"))
                    runCatching { context.startActivity(intent) }
                  },
                  modifier = Modifier
                    .height(46.dp)
                    .testTag("welcome_facebook_button"),
                ) {
                  Icon(Icons.Filled.Public, contentDescription = "صفحة المركز على فيسبوك", modifier = Modifier.size(18.dp))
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
private fun HeroCopyColumn(
  onNavigateToLogin: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      RattilLogoMark(sizeDp = 52)
      Text(
        text = "رَتِّل",
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
        fontWeight = FontWeight.ExtraBold,
      )
    }
    Spacer(modifier = Modifier.height(16.dp))
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = Color.White.copy(alpha = 0.12f),
      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PulseDot()
        Text(
          text = "منصة تجمعنا على كتاب الله",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = Color.White,
        )
      }
    }
    Spacer(modifier = Modifier.height(14.dp))
    Text(
      text = buildAnnotatedString {
        append("بالقرآن نرتقي… ")
        withStyle(
          SpanStyle(
            brush = Brush.horizontalGradient(listOf(Color(0xFFA7F3C8), Color(0xFFF3D98B))),
          ),
        ) {
          append("وبالإتقان نمضي")
        }
      },
      style = MaterialTheme.typography.displaySmall,
      fontWeight = FontWeight.Black,
      color = Color.White,
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = "رَتِّل هي منظومة مركز الجليل الأعلى لتنظيم الحلقات ومتابعة الحضور وتوثيق الحفظ والمراجعة، لتطمئنّ على مسيرة ابنك مع كتاب الله، ويتعرّف الزائر على المركز بسهولة.",
      style = MaterialTheme.typography.bodyLarge,
      color = Color.White.copy(alpha = 0.82f),
    )
    Spacer(modifier = Modifier.height(24.dp))
    Button(
      onClick = onNavigateToLogin,
      shape = RoundedCornerShape(999.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = Color.Transparent,
        contentColor = SiteOnGold,
      ),
      modifier = Modifier
        .height(52.dp)
        .goldButton()
        .testTag("welcome_login_button"),
    ) {
      Text("تسجيل الدخول", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
      Spacer(modifier = Modifier.width(8.dp))
      Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
    }
  }
}

@Composable
private fun PulseDot() {
  val transition = rememberInfiniteTransition(label = "pulse")
  val p by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
    label = "pulse_p",
  )
  Box(
    modifier = Modifier
      .size(8.dp)
      .drawBehind {
        drawCircle(
          color = SiteGold.copy(alpha = 0.6f * (1f - p)),
          radius = 4.dp.toPx() + 6.dp.toPx() * p,
        )
      }
      .clip(CircleShape)
      .background(SiteGold),
  )
}

@Composable
private fun MushafVerseCard(
  words: List<String>,
  highlightedCount: Int,
  modifier: Modifier = Modifier,
) {
  val progress by animateFloatAsState(
    targetValue = highlightedCount / words.size.toFloat(),
    animationSpec = tween(600),
    label = "verse_progress",
  )
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(26.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
  ) {
    // إطار ذهبي داخلي مثل بطاقة المصحف في الموقع
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .drawBehind {
          val inset = 10.dp.toPx()
          drawRoundRect(
            color = SiteGold.copy(alpha = 0.4f),
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2, size.height - inset * 2),
            cornerRadius = CornerRadius(18.dp.toPx()),
            style = Stroke(width = 1.dp.toPx()),
          )
        },
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
          fontFamily = AmiriQuranFontFamily,
          fontSize = 20.sp,
          color = SiteGold,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Center,
        ) {
          Text(
            text = buildAnnotatedString {
              words.forEachIndexed { index, word ->
                val isLit = index < highlightedCount
                withStyle(
                  if (isLit) {
                    SpanStyle(
                      color = Color.White,
                      shadow = Shadow(color = SiteGold.copy(alpha = 0.55f), blurRadius = 22f),
                    )
                  } else {
                    SpanStyle(color = Color.White.copy(alpha = 0.38f))
                  },
                ) {
                  append(word)
                }
                if (index < words.lastIndex) append(" ")
              }
              withStyle(SpanStyle(color = SiteGold)) {
                append(" ﴿١٧﴾")
              }
            },
            fontFamily = AmiriQuranFontFamily,
            fontSize = 24.sp,
            lineHeight = 46.sp,
            textAlign = TextAlign.Center,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "سورة القمر",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = Color.White.copy(alpha = 0.7f),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.14f)),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth(progress)
              .fillMaxHeight()
              .clip(RoundedCornerShape(4.dp))
              .background(Brush.horizontalGradient(listOf(SiteGold, SiteGreenLight))),
          )
        }
      }
    }
  }
}

private data class FeatureItem(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val fg: Color,
  val bg: Color,
)

@Composable
private fun FeatureTile(item: FeatureItem, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, SiteLine),
    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      IconBadge(item.icon, item.fg, item.bg)
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        item.title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        item.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun IconBadge(icon: ImageVector, fg: Color, bg: Color, modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .size(54.dp)
      .clip(RoundedCornerShape(16.dp))
      .background(bg),
    contentAlignment = Alignment.Center,
  ) {
    Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(26.dp))
  }
}

private data class RoleStyle(
  val icon: ImageVector,
  val fg: Color,
  val bg: Color,
  val accent: List<Color>,
)

private val roleStyles = listOf(
  RoleStyle(Icons.Filled.Groups, SiteGreen, Color(0xFFD8EFE3), listOf(SiteGreen, SiteGreenMid)),
  RoleStyle(Icons.Filled.Public, SiteViolet, Color(0xFFE9E5FA), listOf(SiteGreenMid, SiteViolet)),
  RoleStyle(Icons.Filled.School, Color(0xFFB7791F), Color(0xFFFDF0CF), listOf(SiteGoldDeep, SiteGreen)),
)

@Composable
private fun RolePreviewCard(
  title: String,
  description: String,
  bullets: List<String>,
  style: RoleStyle,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, SiteLine),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp)
          .background(Brush.horizontalGradient(style.accent)),
      )
      Column(modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 14.dp)) {
        IconBadge(style.icon, style.fg, style.bg)
        Spacer(modifier = Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(12.dp))
        bullets.forEach { b ->
          DashedDivider()
          Row(
            modifier = Modifier.padding(vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Color(0xFFD8EFE3)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Filled.Check, contentDescription = null, tint = SiteGreen, modifier = Modifier.size(11.dp))
            }
            Text(
              text = b,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

// ───────── أدوات الرسم المشتركة (مطابقة لموقع رتّل) ─────────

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

// زر ذهبي بتدرج وظل مثل .rt-btn-gold
private fun Modifier.goldButton(): Modifier = this
  .shadow(10.dp, RoundedCornerShape(999.dp), ambientColor = SiteGoldDeep, spotColor = SiteGoldDeep)
  .background(
    Brush.linearGradient(listOf(Color(0xFFF3CF72), SiteGoldDeep)),
    RoundedCornerShape(999.dp),
  )

// يرفع المحتوى فوق الموجة السفلية للهيرو (margin-top سالب)
private fun Modifier.pullUp(amount: Dp): Modifier = this.layout { measurable, constraints ->
  val placeable = measurable.measure(constraints)
  val shift = amount.roundToPx()
  layout(placeable.width, (placeable.height - shift).coerceAtLeast(0)) {
    placeable.place(0, -shift)
  }
}

// خلفية الهيرو: تدرج 135° + كتل ضوئية + نقش المربعات والمعيّنات الذهبي + موجة سفلية
private fun Modifier.siteHeroBackdrop(waveColor: Color): Modifier = this.drawBehind {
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
  blob(Offset(size.width * 0.95f, 0f), 190.dp.toPx(), SiteGreenLight.copy(alpha = 0.42f))
  blob(Offset(size.width * 0.05f, size.height), 210.dp.toPx(), SiteGreenMid.copy(alpha = 0.5f))
  blob(Offset(size.width * 0.45f, size.height * 0.45f), 120.dp.toPx(), SiteGold.copy(alpha = 0.14f))
  drawSitePattern()

  val h = 48.dp.toPx()
  val wave = Path().apply {
    moveTo(0f, size.height - h * 0.55f)
    cubicTo(
      size.width * 0.25f, size.height - h * 1.15f,
      size.width * 0.55f, size.height - h * 0.10f,
      size.width, size.height - h * 0.70f,
    )
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
  }
  drawPath(wave, waveColor)
}

private fun DrawScope.drawSitePattern() {
  val cell = 40.dp.toPx()
  val half = cell / 2f
  val dia = cell * 0.707f
  val stroke = Stroke(width = 1.dp.toPx())
  val cx0 = size.width * 0.5f
  val cy0 = size.height * 0.4f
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