package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.NotificationConfig
import com.example.ui.components.FloatingModePill
import com.example.viewmodel.DebuggerUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationDebuggerScreen(
  uiState: DebuggerUiState,
  snackbarHostState: SnackbarHostState,
  onPageChanged: (Int) -> Unit,
  onNormalTitleChange: (String) -> Unit,
  onNormalMessageChange: (String) -> Unit,
  onClearNormalText: () -> Unit,
  onPostNormalNotification: () -> Unit,
  onGodConfigChange: (NotificationConfig) -> Unit,
  onPostGodNotification: () -> Unit,
  onRequestPermission: () -> Unit,
  onOpenAppNotificationSettings: () -> Unit,
  onClearAll: () -> Unit,
  onResetGodDefaults: () -> Unit,
) {
  val pagerState = rememberPagerState(initialPage = uiState.activePage, pageCount = { 2 })
  val scope = rememberCoroutineScope()

  LaunchedEffect(pagerState.currentPage) {
    onPageChanged(pagerState.currentPage)
  }

  val isGodMode = pagerState.currentPage == DebuggerUiState.PAGE_GOD_MODE
  val pagerProgress = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                buildString {
                  append(if (isGodMode) "God Mode" else "Normal")
                  append(" · ")
                  append(
                    if (uiState.activeCount == 1) "1 active"
                    else "${uiState.activeCount} active"
                  )
                },
              style = MaterialTheme.typography.labelSmall,
              color =
                if (uiState.activeCount > 0) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        actions = {
          AnimatedVisibility(visible = isGodMode, enter = fadeIn(), exit = fadeOut()) {
            IconButton(
              onClick = onResetGodDefaults,
              modifier = Modifier.testTag("reset_defaults_button"),
            ) {
              Icon(
                imageVector = Icons.Default.RestartAlt,
                contentDescription = stringResource(R.string.btn_reset_defaults),
              )
            }
          }
          IconButton(
            onClick = onOpenAppNotificationSettings,
            modifier = Modifier.testTag("open_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Settings,
              contentDescription = "System notification settings",
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
          ),
      )
    },
    bottomBar = {
      Column(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        AnimatedVisibility(
          visible = isGodMode,
          enter = expandVertically() + fadeIn(),
          exit = shrinkVertically() + fadeOut(),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 6.dp,
          ) {
            Column {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                OutlinedButton(
                  onClick = onClearAll,
                  modifier = Modifier.weight(0.42f).height(48.dp).testTag("clear_all_button"),
                  contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = stringResource(R.string.btn_clear_all),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Button(
                  onClick = onPostGodNotification,
                  modifier = Modifier.weight(0.58f).height(48.dp).testTag("post_notification_button"),
                  contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = stringResource(R.string.btn_post_notification),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        Box(
          modifier =
            Modifier.fillMaxWidth()
              .background(
                if (isGodMode) MaterialTheme.colorScheme.surface else Color.Transparent
              )
              .padding(horizontal = 24.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          FloatingModePill(
            pagerProgress = pagerProgress,
            onSelectPage = { targetPage ->
              onPageChanged(targetPage)
              scope.launch { pagerState.animateScrollToPage(targetPage) }
            },
          )
        }
      }
    },
  ) { innerPadding ->
    HorizontalPager(
      state = pagerState,
      modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("mode_horizontal_pager"),
      beyondViewportPageCount = 1,
    ) { page ->
      when (page) {
        DebuggerUiState.PAGE_NORMAL -> {
          NormalModePage(
            state = uiState.normalState,
            hasPermission = uiState.hasPermission,
            activeCount = uiState.activeCount,
            onTitleChange = onNormalTitleChange,
            onMessageChange = onNormalMessageChange,
            onClearText = onClearNormalText,
            onTestClick = onPostNormalNotification,
            onClearAllClick = onClearAll,
            onRequestPermission = onRequestPermission,
            onOpenSettings = onOpenAppNotificationSettings,
          )
        }

        else -> {
          GodModePage(
            config = uiState.godConfig,
            hasPermission = uiState.hasPermission,
            onConfigChange = onGodConfigChange,
            onRequestPermission = onRequestPermission,
            onOpenAppNotificationSettings = onOpenAppNotificationSettings,
          )
        }
      }
    }
  }
}

@Composable
internal fun PermissionWarningCard(
  onGrantClick: () -> Unit,
  onSettingsClick: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.errorContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Default.NotificationsOff,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onErrorContainer,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.perm_banner_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
          )
          Text(
            text = stringResource(R.string.perm_banner_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
          )
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = onGrantClick,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.testTag("grant_permission_button"),
        ) {
          Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.perm_grant_action))
        }
        OutlinedButton(onClick = onSettingsClick) {
          Text(stringResource(R.string.perm_rationale_settings))
        }
      }
    }
  }
}
