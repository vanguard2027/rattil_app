package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.QuranCatalog
import com.example.ui.theme.RattilError
import com.example.ui.theme.RattilErrorBg
import com.example.ui.theme.RattilGold
import com.example.ui.theme.RattilGoldContainer
import com.example.ui.theme.RattilGoldDeep
import com.example.ui.theme.RattilGoldSoft
import com.example.ui.theme.RattilInfo
import com.example.ui.theme.RattilInfoBg
import com.example.ui.theme.RattilOnGold
import com.example.ui.theme.RattilOutline
import com.example.ui.theme.RattilForest
import com.example.ui.theme.RattilForestDeep
import com.example.ui.theme.RattilSuccess
import com.example.ui.theme.RattilSuccessBg
import com.example.ui.theme.RattilSpacing
import com.example.ui.theme.RattilWarning
import com.example.ui.theme.RattilWarningBg

data class NavTabItem(
  val key: String,
  val label: String,
  val icon: ImageVector,
  val badgeCount: Int = 0,
)

enum class PillTone { SUCCESS, ERROR, WARNING, INFO, NEUTRAL }

@Composable
fun RattilLogoMark(modifier: Modifier = Modifier, sizeDp: Int = 44) {
  Surface(
    modifier = modifier.size(sizeDp.dp),
    shape = RoundedCornerShape(14.dp),
    color = RattilGold,
    shadowElevation = 4.dp,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Brush.linearGradient(listOf(RattilGoldSoft, RattilGoldDeep))),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.MenuBook,
        contentDescription = stringResource(R.string.cd_rattil_logo),
        tint = RattilOnGold,
        modifier = Modifier.size((sizeDp * 0.58f).dp),
      )
    }
  }
}

@Composable
fun RattilHeroBanner(
  eyebrow: String,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  trailingContent: (@Composable () -> Unit)? = null,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = RattilForestDeep),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_rattil_hero_1796547655834),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .matchParentSize()
          .alpha(0.24f),
      )
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            Brush.horizontalGradient(
              listOf(
                RattilForestDeep.copy(alpha = 0.92f),
                RattilForest.copy(alpha = 0.78f),
              )
            )
          )
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = RattilGold.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, RattilGold.copy(alpha = 0.4f)),
          ) {
            Text(
              text = eyebrow,
              style = MaterialTheme.typography.labelMedium,
              color = RattilGoldSoft,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.82f),
          )
        }
        if (trailingContent != null) {
          Spacer(modifier = Modifier.width(12.dp))
          trailingContent()
        }
      }
    }
  }
}

@Composable
fun RattilStatCard(
  title: String,
  value: String,
  icon: ImageVector,
  accentColor: Color,
  accentBackground: Color,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
) {
  val isDarkPalette = MaterialTheme.colorScheme.background == com.example.ui.theme.RattilDarkBackground
  val resolvedAccent = if (isDarkPalette) MaterialTheme.colorScheme.primary else accentColor
  val resolvedAccentBackground = if (isDarkPalette) MaterialTheme.colorScheme.surfaceVariant else accentBackground
  Card(
    modifier = modifier
      .fillMaxWidth()
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        modifier = Modifier.size(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = resolvedAccentBackground,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = resolvedAccent,
            modifier = Modifier.size(24.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = value,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = title,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun RattilSectionCard(
  title: String? = null,
  modifier: Modifier = Modifier,
  trailingAction: (@Composable RowScope.() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.padding(RattilSpacing.md)) {
      if (title != null || trailingAction != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          if (title != null) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
          if (trailingAction != null) {
            Row(verticalAlignment = Alignment.CenterVertically, content = trailingAction)
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
      content()
    }
  }
}

@Composable
fun RattilStatusPill(
  text: String,
  tone: PillTone,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val (fg, bg) = when (tone) {
    PillTone.SUCCESS -> colors.onPrimaryContainer to colors.primaryContainer
    PillTone.ERROR -> colors.onErrorContainer to colors.errorContainer
    PillTone.WARNING -> colors.onSecondaryContainer to colors.secondaryContainer
    PillTone.INFO -> colors.onTertiaryContainer to colors.tertiaryContainer
    PillTone.NEUTRAL -> colors.onSurfaceVariant to colors.surfaceVariant
  }
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = bg,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = fg,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun RattilSearchField(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
) {
  RattilTextField(
    value = value,
    onValueChange = onValueChange,
    placeholder = { Text(placeholder) },
    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
    singleLine = true,
    shape = RoundedCornerShape(16.dp),
    modifier = modifier.fillMaxWidth(),
  )
}

@Composable
fun StageFilterRow(
  selectedStage: String?,
  onSelectStage: (String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FilterChip(
      selected = selectedStage == null,
      onClick = { onSelectStage(null) },
      label = { Text("الكل") },
      colors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
      ),
    )
    QuranCatalog.educationStages.forEach { (key, label) ->
      FilterChip(
        selected = selectedStage == key,
        onClick = { onSelectStage(if (selectedStage == key) null else key) },
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
          selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> RattilDropdownField(
  label: String,
  selectedLabel: String,
  options: List<Pair<T, String>>,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  var expanded by remember { mutableStateOf(false) }

  ExposedDropdownMenuBox(
    expanded = expanded && enabled,
    onExpandedChange = { if (enabled) expanded = !expanded },
    modifier = modifier.fillMaxWidth(),
  ) {
    RattilTextField(
      value = selectedLabel,
      onValueChange = {},
      readOnly = true,
      enabled = enabled,
      label = { Text(label) },
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        .fillMaxWidth(),
    )
    ExposedDropdownMenu(
      expanded = expanded && enabled,
      onDismissRequest = { expanded = false },
    ) {
      options.forEach { (value, text) ->
        DropdownMenuItem(
          text = { Text(text) },
          onClick = {
            onSelect(value)
            expanded = false
          },
        )
      }
    }
  }
}

@Composable
fun RattilFeedbackBanner(
  message: String,
  isError: Boolean,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  onRetry: (() -> Unit)? = null,
) {
  val colors = MaterialTheme.colorScheme
  val bannerColor = if (isError) colors.errorContainer else colors.primaryContainer
  val bannerContentColor = if (isError) colors.onErrorContainer else colors.onPrimaryContainer
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = bannerColor,
    border = BorderStroke(1.dp, bannerContentColor.copy(alpha = 0.28f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = if (isError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle,
        contentDescription = null,
        tint = bannerContentColor,
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = bannerContentColor,
        modifier = Modifier.weight(1f),
      )
      if (onRetry != null) {
        TextButton(onClick = onRetry, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
          Text("إعادة المحاولة", color = bannerContentColor)
        }
      }
      Text(
        text = "إغلاق",
        style = MaterialTheme.typography.labelMedium,
        color = bannerContentColor,
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .clickable(onClick = onDismiss)
          .padding(horizontal = 8.dp, vertical = 4.dp),
      )
    }
  }
}

@Composable
fun RattilLoadingView(
  message: String = "جارٍ تحميل البيانات...",
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(32.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun RattilErrorView(
  message: String,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = true,
    enter = fadeIn(tween(180)) + expandVertically(animationSpec = tween(180)),
    modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
  ) {
    RattilSectionCard {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        modifier = Modifier.size(56.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.errorContainer,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(14.dp))
      RattilPrimaryButton(
        onClick = onRetry,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("إعادة المحاولة")
      }
    }
  }
}
}

@Composable
fun RattilEmptyView(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  AnimatedVisibility(
    visible = true,
    enter = fadeIn(tween(180)) + expandVertically(animationSpec = tween(180)),
    modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
  ) {
    RattilSectionCard {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        modifier = Modifier.size(56.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Inbox,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(modifier = Modifier.height(14.dp))
        RattilSecondaryButton(onClick = onAction) {
          Text(actionLabel)
        }
      }
    }
  }
}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RattilAdaptivePortalScaffold(
  title: String,
  roleSubtitle: String,
  tabs: List<NavTabItem>,
  selectedTabKey: String,
  onSelectTab: (String) -> Unit,
  onRefresh: () -> Unit,
  onLogout: () -> Unit,
  profileName: String = "حسابي",
  onOpenProfile: (() -> Unit)? = null,
  onOpenNotifications: (() -> Unit)? = null,
  notificationCount: Int = 0,
  isRefreshing: Boolean = false,
  bannerMessage: String? = null,
  bannerIsError: Boolean = false,
  onDismissBanner: () -> Unit = {},
  floatingActionButton: (@Composable () -> Unit)? = null,
  content: @Composable (String, PaddingValues) -> Unit,
) {
  var profileMenuExpanded by remember { mutableStateOf(false) }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useRail) {
        NavigationRail(
          containerColor = RattilForestDeep,
          contentColor = Color.White,
          header = {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(vertical = 12.dp),
            ) {
              RattilLogoMark(sizeDp = 42)
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "رَتِّل",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
              )
            }
          },
          modifier = Modifier.fillMaxHeight(),
        ) {
          Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            tabs.forEach { tab ->
              val selected = tab.key == selectedTabKey
              NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab.key) },
                icon = {
                  if (tab.badgeCount > 0) {
                    BadgedBox(badge = { Badge { Text(if (tab.badgeCount > 99) "99+" else tab.badgeCount.toString()) } }) {
                      Icon(tab.icon, contentDescription = tab.label)
                    }
                  } else {
                    Icon(tab.icon, contentDescription = tab.label)
                  }
                },
                label = { Text(tab.label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = RattilOnGold,
                  selectedTextColor = RattilGoldSoft,
                  indicatorColor = RattilGold,
                  unselectedIconColor = Color.White.copy(alpha = 0.72f),
                  unselectedTextColor = Color.White.copy(alpha = 0.72f),
                ),
                modifier = Modifier.testTag("rail_tab_${tab.key}"),
              )
            }
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = floatingActionButton ?: {},
        topBar = {
          TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface,
              titleContentColor = MaterialTheme.colorScheme.onSurface,
            ),
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                if (!useRail) {
                  RattilLogoMark(sizeDp = 36)
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                  Text(
                    text = roleSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            },
            actions = {
              IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("topbar_refresh_button"),
              ) {
                if (isRefreshing) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                  )
                } else {
                  Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh),
                  )
                }
              }
              if (onOpenNotifications != null) {
                IconButton(
                  onClick = onOpenNotifications,
                  modifier = Modifier.testTag("topbar_notifications_button"),
                ) {
                  BadgedBox(
                    badge = {
                      if (notificationCount > 0) {
                        Badge { Text(if (notificationCount > 99) "99+" else notificationCount.toString()) }
                      }
                    },
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Notifications,
                      contentDescription = "الإشعارات",
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }
              Box {
                IconButton(
                  onClick = { profileMenuExpanded = true },
                  modifier = Modifier.testTag("topbar_profile_button"),
                ) {
                  Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(36.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = profileName.firstOrNull()?.uppercase() ?: "ر",
                        style = MaterialTheme.typography.labelLarge,
                        color = RattilOnGold,
                      )
                    }
                  }
                }
                DropdownMenu(
                  expanded = profileMenuExpanded,
                  onDismissRequest = { profileMenuExpanded = false },
                ) {
                  DropdownMenuItem(
                    text = {
                      Column {
                        Text(profileName, style = MaterialTheme.typography.titleSmall)
                        Text(
                          roleSubtitle,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    },
                    onClick = { profileMenuExpanded = false },
                    enabled = false,
                    modifier = Modifier.testTag("profile_menu_identity"),
                  )
                  if (onOpenProfile != null) {
                    DropdownMenuItem(
                      text = { Text("البيانات الشخصية") },
                      leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                      onClick = {
                        profileMenuExpanded = false
                        onOpenProfile()
                      },
                      modifier = Modifier.testTag("profile_menu_open"),
                    )
                  }
                  DropdownMenuItem(
                    text = { Text("تسجيل الخروج", color = RattilError) },
                    leadingIcon = {
                      Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = RattilError)
                    },
                    onClick = {
                      profileMenuExpanded = false
                      onLogout()
                    },
                    modifier = Modifier.testTag("profile_menu_logout"),
                  )
                }
              }
            },
          )
        },
        bottomBar = {
          if (!useRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 4.dp,
              modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
            ) {
              tabs.forEach { tab ->
                val selected = tab.key == selectedTabKey
                NavigationBarItem(
                  selected = selected,
                  onClick = { onSelectTab(tab.key) },
                  icon = {
                    if (tab.badgeCount > 0) {
                      BadgedBox(badge = { Badge { Text(if (tab.badgeCount > 99) "99+" else tab.badgeCount.toString()) } }) {
                        Icon(tab.icon, contentDescription = tab.label)
                      }
                    } else {
                      Icon(tab.icon, contentDescription = tab.label)
                    }
                  },
                  label = {
                    Text(
                      text = tab.label,
                      style = if (tabs.size >= 5) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                      maxLines = 1,
                      softWrap = false,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                  modifier = Modifier.testTag("bottom_tab_${tab.key}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          AnimatedVisibility(
            visible = !bannerMessage.isNullOrBlank(),
            enter = fadeIn(tween(180)) + expandVertically(animationSpec = tween(180)),
            exit = fadeOut(tween(120)) + shrinkVertically(animationSpec = tween(120)),
          ) {
            RattilFeedbackBanner(
              message = bannerMessage.orEmpty(),
              isError = bannerIsError,
              onDismiss = onDismissBanner,
              onRetry = if (bannerIsError) onRefresh else null,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
          }
          Box(
            modifier = Modifier
              .fillMaxSize()
              .weight(1f),
            contentAlignment = Alignment.TopCenter,
          ) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp),
            ) {
              AnimatedContent(
                targetState = selectedTabKey,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(100)) },
                label = "portal_tab_content",
              ) { screenKey ->
                content(screenKey, PaddingValues(0.dp))
              }
            }
          }
        }
      }
    }
  }
}
