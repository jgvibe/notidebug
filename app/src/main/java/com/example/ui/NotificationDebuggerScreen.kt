package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CategoryOption
import com.example.model.ChannelOption
import com.example.model.NotificationConfig
import com.example.model.NotificationStyleOption
import com.example.model.PriorityOption
import com.example.model.TimestampPreset
import com.example.model.VisibilityOption
import com.example.ui.components.AccentColorPicker
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FloatingModePill
import com.example.ui.components.LabeledCheckboxRow
import com.example.ui.components.SectionCard
import com.example.ui.components.SmallIconPicker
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

  // Keep ViewModel's activePage synced whenever user swipes or settles on a page.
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
        // God Mode docked action strip appears smoothly above the floating nav pill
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

        // Floating thumb-reach segmented nav pill ("Normal" | "God Mode")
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
          GodModeContent(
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
private fun GodModeContent(
  config: NotificationConfig,
  hasPermission: Boolean,
  onConfigChange: (NotificationConfig) -> Unit,
  onRequestPermission: () -> Unit,
  onOpenAppNotificationSettings: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxSize()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Permission warning banner when POST_NOTIFICATIONS is denied
    AnimatedVisibility(visible = !hasPermission) {
      PermissionWarningCard(
        onGrantClick = onRequestPermission,
        onSettingsClick = onOpenAppNotificationSettings,
      )
    }

    // Live header summary strip so developers can glance at ID/Channel/Style/Preview
    LivePreviewCard(config = config)

    // 1. Channel, ID & Routing
    SectionCard(
      title = "Channel & Routing",
      icon = Icons.Default.Tune,
      badge = "API 26+",
    ) {
      // Notification ID with quick -/+ buttons for testing update vs new notification
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = config.notificationId,
          onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() }.take(7)
            onConfigChange(config.copy(notificationId = filtered))
          },
          label = { Text("Notification ID") },
          singleLine = true,
          supportingText = {
            Text(
              text = "Same ID updates existing notification",
              style = MaterialTheme.typography.labelSmall,
            )
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f).testTag("notification_id_input"),
        )
        FilledTonalIconButton(
          onClick = {
            val current = config.notificationId.toIntOrNull() ?: 1
            val next = (current - 1).coerceAtLeast(1)
            onConfigChange(config.copy(notificationId = next.toString()))
          },
          modifier = Modifier.padding(bottom = 18.dp).testTag("id_decrement_button"),
        ) {
          Icon(Icons.Default.Remove, contentDescription = "Decrement ID")
        }
        FilledTonalIconButton(
          onClick = {
            val current = config.notificationId.toIntOrNull() ?: 0
            onConfigChange(config.copy(notificationId = (current + 1).toString()))
          },
          modifier = Modifier.padding(bottom = 18.dp).testTag("id_increment_button"),
        ) {
          Icon(Icons.Default.Add, contentDescription = "Increment ID")
        }
      }

      DropdownSelector(
        label = "Notification Channel",
        selected = config.channel,
        options = ChannelOption.entries,
        optionLabel = { "${it.label} (${it.id})" },
        optionSubtitle = { "${it.importanceLabel} — ${it.description}" },
        onSelect = { onConfigChange(config.copy(channel = it)) },
        supportingText = "On Android 8+, channel importance overrides builder priority.",
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        DropdownSelector(
          label = "Priority (pre-O)",
          selected = config.priority,
          options = PriorityOption.entries,
          optionLabel = { it.label },
          onSelect = { onConfigChange(config.copy(priority = it)) },
          modifier = Modifier.weight(1f),
        )
        DropdownSelector(
          label = "Visibility",
          selected = config.visibility,
          options = VisibilityOption.entries,
          optionLabel = { it.label },
          onSelect = { onConfigChange(config.copy(visibility = it)) },
          modifier = Modifier.weight(1f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        DropdownSelector(
          label = "Category",
          selected = config.category,
          options = CategoryOption.entries,
          optionLabel = { it.label },
          onSelect = { onConfigChange(config.copy(category = it)) },
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = config.groupKey,
          onValueChange = { onConfigChange(config.copy(groupKey = it)) },
          label = { Text("Group Key") },
          placeholder = { Text("optional") },
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("group_key_input"),
        )
      }
    }

    // 2. Core Visual Elements
    SectionCard(
      title = "Core Visual Elements",
      icon = Icons.Default.ViewAgenda,
      badge = "Builder",
    ) {
      SmallIconPicker(
        selected = config.smallIcon,
        onSelect = { onConfigChange(config.copy(smallIcon = it)) },
      )

      OutlinedTextField(
        value = config.contentTitle,
        onValueChange = { onConfigChange(config.copy(contentTitle = it)) },
        label = { Text("Content Title (setContentTitle)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("content_title_input"),
      )

      OutlinedTextField(
        value = config.contentText,
        onValueChange = { onConfigChange(config.copy(contentText = it)) },
        label = { Text("Content Text (setContentText)") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("content_text_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = config.subText,
          onValueChange = { onConfigChange(config.copy(subText = it)) },
          label = { Text("Sub Text") },
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("sub_text_input"),
        )
        OutlinedTextField(
          value = config.contentInfo,
          onValueChange = { onConfigChange(config.copy(contentInfo = it)) },
          label = { Text("Content Info") },
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("content_info_input"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = config.tickerText,
          onValueChange = { onConfigChange(config.copy(tickerText = it)) },
          label = { Text("Ticker Text") },
          singleLine = true,
          modifier = Modifier.weight(1.4f).testTag("ticker_text_input"),
        )
        OutlinedTextField(
          value = config.badgeNumber,
          onValueChange = { raw ->
            onConfigChange(config.copy(badgeNumber = raw.filter { it.isDigit() }.take(4)))
          },
          label = { Text("Number") },
          placeholder = { Text("badge") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(0.6f).testTag("badge_number_input"),
        )
      }

      AccentColorPicker(
        selected = config.accentColor,
        onSelect = { onConfigChange(config.copy(accentColor = it)) },
      )

      LabeledCheckboxRow(
        checked = config.includeLargeIcon,
        onCheckedChange = { onConfigChange(config.copy(includeLargeIcon = it)) },
        title = "Include Large Icon",
        subtitle = "setLargeIcon(bitmap) — generates accent initial tile",
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      LabeledCheckboxRow(
        checked = config.showWhen,
        onCheckedChange = { onConfigChange(config.copy(showWhen = it)) },
        title = "Show Timestamp",
        subtitle = "setShowWhen(true) + setWhen(long)",
      )

      AnimatedVisibility(visible = config.showWhen) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TimestampPreset.entries.forEach { preset ->
              FilterChip(
                selected =
                  config.customWhenOffsetMinutes.isBlank() && config.timestampPreset == preset,
                onClick = {
                  onConfigChange(
                    config.copy(timestampPreset = preset, customWhenOffsetMinutes = "")
                  )
                },
                label = { Text(preset.label) },
              )
            }
          }
          OutlinedTextField(
            value = config.customWhenOffsetMinutes,
            onValueChange = { raw ->
              val cleaned =
                raw.filterIndexed { index, ch -> ch.isDigit() || (index == 0 && ch == '-') }
                  .take(6)
              onConfigChange(config.copy(customWhenOffsetMinutes = cleaned))
            },
            label = { Text("Custom offset in minutes (optional)") },
            placeholder = { Text("e.g. -30 for 30m ago") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    // 3. Expanded Style & Dynamic Style Fields
    SectionCard(
      title = "Notification Style",
      icon = Icons.Default.Style,
      badge = config.style.label,
    ) {
      DropdownSelector(
        label = "Expanded View Style",
        selected = config.style,
        options = NotificationStyleOption.entries,
        optionLabel = { it.label },
        optionSubtitle = { it.description },
        onSelect = { onConfigChange(config.copy(style = it)) },
      )

      when (config.style) {
        NotificationStyleOption.STANDARD -> {
          Text(
            text = "Standard layout renders title, text, subtext, and info without an extra Style object.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        NotificationStyleOption.BIG_TEXT -> {
          OutlinedTextField(
            value = config.bigText,
            onValueChange = { onConfigChange(config.copy(bigText = it)) },
            label = { Text("Big Text (bigText)") },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth().testTag("big_text_input"),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = config.bigContentTitle,
              onValueChange = { onConfigChange(config.copy(bigContentTitle = it)) },
              label = { Text("Big Title") },
              placeholder = { Text("optional") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = config.summaryText,
              onValueChange = { onConfigChange(config.copy(summaryText = it)) },
              label = { Text("Summary") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
        }

        NotificationStyleOption.INBOX -> {
          val lines =
            listOf(
              Triple("Line 1", config.inboxLine1) { v: String ->
                onConfigChange(config.copy(inboxLine1 = v))
              },
              Triple("Line 2", config.inboxLine2) { v: String ->
                onConfigChange(config.copy(inboxLine2 = v))
              },
              Triple("Line 3", config.inboxLine3) { v: String ->
                onConfigChange(config.copy(inboxLine3 = v))
              },
              Triple("Line 4 (optional)", config.inboxLine4) { v: String ->
                onConfigChange(config.copy(inboxLine4 = v))
              },
              Triple("Line 5 (optional)", config.inboxLine5) { v: String ->
                onConfigChange(config.copy(inboxLine5 = v))
              },
            )
          lines.forEachIndexed { idx, (label, value, onUpdate) ->
            OutlinedTextField(
              value = value,
              onValueChange = onUpdate,
              label = { Text(label) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("inbox_line_${idx + 1}_input"),
            )
          }
          OutlinedTextField(
            value = config.summaryText,
            onValueChange = { onConfigChange(config.copy(summaryText = it)) },
            label = { Text("Summary Text") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        NotificationStyleOption.BIG_PICTURE -> {
          Text(
            text = "Generates a styled wide banner Bitmap using your accent color and title.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = config.bigContentTitle,
            onValueChange = { onConfigChange(config.copy(bigContentTitle = it)) },
            label = { Text("Big Content Title (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = config.summaryText,
            onValueChange = { onConfigChange(config.copy(summaryText = it)) },
            label = { Text("Summary / Banner Subtitle") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        NotificationStyleOption.MESSAGING -> {
          OutlinedTextField(
            value = config.conversationTitle,
            onValueChange = { onConfigChange(config.copy(conversationTitle = it)) },
            label = { Text("Conversation Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("conversation_title_input"),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = config.senderName,
              onValueChange = { onConfigChange(config.copy(senderName = it)) },
              label = { Text("Sender 1 (Person)") },
              singleLine = true,
              modifier = Modifier.weight(0.42f).testTag("sender_name_input"),
            )
            OutlinedTextField(
              value = config.messageText,
              onValueChange = { onConfigChange(config.copy(messageText = it)) },
              label = { Text("Message 1") },
              modifier = Modifier.weight(0.58f).testTag("message_text_input"),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = config.secondMessageSender,
              onValueChange = { onConfigChange(config.copy(secondMessageSender = it)) },
              label = { Text("Sender 2") },
              singleLine = true,
              modifier = Modifier.weight(0.42f),
            )
            OutlinedTextField(
              value = config.secondMessageText,
              onValueChange = { onConfigChange(config.copy(secondMessageText = it)) },
              label = { Text("Message 2 (opt)") },
              modifier = Modifier.weight(0.58f),
            )
          }
        }

        NotificationStyleOption.PROGRESS -> {
          ProgressFieldsSection(config = config, onConfigChange = onConfigChange)
        }

        NotificationStyleOption.MEDIA -> {
          Text(
            text =
              "Basic media notification using CATEGORY_TRANSPORT, generated album tile, and Prev/Pause/Next actions when custom actions are empty.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        NotificationStyleOption.CALL -> {
          OutlinedTextField(
            value = config.callerName,
            onValueChange = { onConfigChange(config.copy(callerName = it)) },
            label = { Text("Caller Name (Person)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("caller_name_input"),
          )
          Text(
            text =
              "Uses NotificationCompat.CallStyle.forIncomingCall() with wired Decline and Answer broadcast actions.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Allow adding a progress bar on any non-Progress style too
      if (config.style != NotificationStyleOption.PROGRESS) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LabeledCheckboxRow(
          checked = config.enableProgressOnOtherStyles,
          onCheckedChange = { onConfigChange(config.copy(enableProgressOnOtherStyles = it)) },
          title = "Attach Progress Bar",
          subtitle = "Also call setProgress(max, progress, indeterminate)",
        )
        AnimatedVisibility(visible = config.enableProgressOnOtherStyles) {
          ProgressFieldsSection(config = config, onConfigChange = onConfigChange)
        }
      }
    }

    // 4. Behavior Flags
    SectionCard(
      title = "Behavior Flags",
      icon = Icons.Default.Visibility,
      badge = "Flags",
    ) {
      LabeledCheckboxRow(
        checked = config.ongoing,
        onCheckedChange = { onConfigChange(config.copy(ongoing = it)) },
        title = "Ongoing",
        subtitle = "setOngoing(true) — cannot be swiped away (note API 34+ dismissal rules)",
      )
      LabeledCheckboxRow(
        checked = config.autoCancel,
        onCheckedChange = { onConfigChange(config.copy(autoCancel = it)) },
        title = "Auto Cancel",
        subtitle = "setAutoCancel(true) — dismiss automatically when tapped",
      )
      LabeledCheckboxRow(
        checked = config.onlyAlertOnce,
        onCheckedChange = { onConfigChange(config.copy(onlyAlertOnce = it)) },
        title = "Only Alert Once",
        subtitle = "setOnlyAlertOnce(true) — suppress sound/vibration on updates",
      )
    }

    // 5. Actions (up to 3)
    SectionCard(
      title = "Actions",
      icon = Icons.Default.SmartButton,
      badge = "max 3",
    ) {
      if (config.style == NotificationStyleOption.CALL) {
        Text(
          text = "CallStyle automatically provides Decline and Answer action buttons.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        Text(
          text = "Non-empty titles add buttons wired to a BroadcastReceiver that shows a Toast.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = config.action1Title,
          onValueChange = { onConfigChange(config.copy(action1Title = it)) },
          label = { Text("Action Title 1") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("action_1_input"),
        )
        OutlinedTextField(
          value = config.action2Title,
          onValueChange = { onConfigChange(config.copy(action2Title = it)) },
          label = { Text("Action Title 2") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("action_2_input"),
        )
        OutlinedTextField(
          value = config.action3Title,
          onValueChange = { onConfigChange(config.copy(action3Title = it)) },
          label = { Text("Action Title 3 (optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("action_3_input"),
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
  }
}

@Composable
private fun ProgressFieldsSection(
  config: NotificationConfig,
  onConfigChange: (NotificationConfig) -> Unit,
) {
  val max = (config.progressMax.toIntOrNull() ?: 100).coerceAtLeast(1)
  val current = (config.progressCurrent.toIntOrNull() ?: 0).coerceIn(0, max)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedTextField(
        value = config.progressMax,
        onValueChange = { raw ->
          onConfigChange(config.copy(progressMax = raw.filter { it.isDigit() }.take(5)))
        },
        label = { Text("Max") },
        enabled = !config.progressIndeterminate,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1f).testTag("progress_max_input"),
      )
      OutlinedTextField(
        value = config.progressCurrent,
        onValueChange = { raw ->
          onConfigChange(config.copy(progressCurrent = raw.filter { it.isDigit() }.take(5)))
        },
        label = { Text("Current") },
        enabled = !config.progressIndeterminate,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(1f).testTag("progress_current_input"),
      )
    }

    LabeledCheckboxRow(
      checked = config.progressIndeterminate,
      onCheckedChange = { onConfigChange(config.copy(progressIndeterminate = it)) },
      title = "Indeterminate Progress",
      subtitle = "When checked, max and current values are ignored",
    )

    if (config.progressIndeterminate) {
      LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape))
    } else {
      LinearProgressIndicator(
        progress = { current.toFloat() / max.toFloat() },
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
      )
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

@Composable
private fun LivePreviewCard(config: NotificationConfig) {
  val accent = config.accentColor.colorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            painter = painterResource(config.smallIcon.resId),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text =
              buildString {
                append("Notification Debugger")
                if (config.subText.isNotBlank()) append(" • ${config.subText}")
                if (config.showWhen) append(" • ${config.timestampPreset.label}")
              },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = accent.copy(alpha = 0.16f),
        ) {
          Text(
            text = "ID ${config.notificationId.ifBlank { "1" }}",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = config.contentTitle.ifBlank { "(No title)" },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = config.contentText.ifBlank { "(No body text)" },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (config.includeLargeIcon || config.style == NotificationStyleOption.MEDIA) {
          Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(accent),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = config.contentTitle.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "N",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Default.NotificationsActive,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(12.dp),
        )
        Text(
          text =
            "${config.channel.id} · ${config.style.label} · ${config.visibility.label}" +
              if (config.ongoing) " · ongoing" else "",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
