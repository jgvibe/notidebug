package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CategoryOption
import com.example.model.ChannelOption
import com.example.model.NotificationConfig
import com.example.model.NotificationStyleOption
import com.example.model.TimestampPreset
import com.example.model.VisibilityOption
import com.example.ui.components.AccentColorPicker
import com.example.ui.components.DropdownSelector
import com.example.ui.components.GodModeHelp
import com.example.ui.components.HelpDialog
import com.example.ui.components.HelpIconButton
import com.example.ui.components.HelpTopic
import com.example.ui.components.LabeledCheckboxRow
import com.example.ui.components.SectionCard
import com.example.ui.components.SmallIconPicker

@Composable
fun GodModePage(
  config: NotificationConfig,
  hasPermission: Boolean,
  onConfigChange: (NotificationConfig) -> Unit,
  onRequestPermission: () -> Unit,
  onOpenAppNotificationSettings: () -> Unit,
) {
  var helpTopic by remember { mutableStateOf<HelpTopic?>(null) }
  val showHelp: (HelpTopic) -> Unit = { helpTopic = it }

  helpTopic?.let { topic ->
    HelpDialog(topic = topic, onDismiss = { helpTopic = null })
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    AnimatedVisibility(visible = !hasPermission) {
      PermissionWarningCard(
        onGrantClick = onRequestPermission,
        onSettingsClick = onOpenAppNotificationSettings,
      )
    }

    LivePreviewCard(config = config)

    SectionCard(
      title = "Posting",
      icon = Icons.Default.Tune,
      helpTopic = GodModeHelp.posting,
      onHelp = showHelp,
    ) {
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
          supportingText = { Text("Same ID updates the existing notification") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f).testTag("notification_id_input"),
        )
        HelpIconButton(topic = GodModeHelp.id, onClick = showHelp)
        FilledTonalIconButton(
          onClick = {
            val current = config.notificationId.toIntOrNull() ?: 1
            onConfigChange(config.copy(notificationId = (current - 1).coerceAtLeast(1).toString()))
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

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        DropdownSelector(
          label = "Channel",
          selected = config.channel,
          options = ChannelOption.entries,
          optionLabel = { it.label },
          optionSubtitle = { it.description },
          onSelect = { onConfigChange(config.copy(channel = it)) },
          supportingText = "This phone uses the channel for sound and heads-up.",
          modifier = Modifier.weight(1f),
        )
        HelpIconButton(topic = GodModeHelp.channel, onClick = showHelp)
      }
    }

    SectionCard(
      title = "Text",
      icon = Icons.Default.ViewAgenda,
      helpTopic = GodModeHelp.text,
      onHelp = showHelp,
    ) {
      OutlinedTextField(
        value = config.contentTitle,
        onValueChange = { onConfigChange(config.copy(contentTitle = it)) },
        label = { Text("Title") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("content_title_input"),
      )
      OutlinedTextField(
        value = config.contentText,
        onValueChange = { onConfigChange(config.copy(contentText = it)) },
        label = { Text("Body") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("content_text_input"),
      )
      OutlinedTextField(
        value = config.subText,
        onValueChange = { onConfigChange(config.copy(subText = it)) },
        label = { Text("Subtext") },
        supportingText = { Text("Shown in the shade header next to the app name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("sub_text_input"),
      )
    }

    SectionCard(
      title = "Look",
      icon = Icons.Default.Visibility,
      helpTopic = GodModeHelp.look,
      onHelp = showHelp,
    ) {
      SmallIconPicker(
        selected = config.smallIcon,
        onSelect = { onConfigChange(config.copy(smallIcon = it)) },
      )
      AccentColorPicker(
        selected = config.accentColor,
        onSelect = { onConfigChange(config.copy(accentColor = it)) },
      )
      LabeledCheckboxRow(
        checked = config.includeLargeIcon,
        onCheckedChange = { onConfigChange(config.copy(includeLargeIcon = it)) },
        title = "Large icon",
        subtitle = "Square tile on the right side of the notification",
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      LabeledCheckboxRow(
        checked = config.showWhen,
        onCheckedChange = { onConfigChange(config.copy(showWhen = it)) },
        title = "Show timestamp",
        subtitle = "Display the time in the shade header",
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
            label = { Text("Custom offset in minutes") },
            placeholder = { Text("e.g. -30 for 30 minutes ago") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    SectionCard(
      title = "Expanded style",
      icon = Icons.Default.Style,
      badge = config.style.label,
      helpTopic = GodModeHelp.style,
      onHelp = showHelp,
    ) {
      DropdownSelector(
        label = "Style",
        selected = config.style,
        options = NotificationStyleOption.entries,
        optionLabel = { it.label },
        optionSubtitle = { it.description },
        onSelect = { onConfigChange(config.copy(style = it)) },
      )

      when (config.style) {
        NotificationStyleOption.STANDARD -> {
          Text(
            text = "Standard layout shows title, body, and subtext.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        NotificationStyleOption.BIG_TEXT -> {
          OutlinedTextField(
            value = config.bigText,
            onValueChange = { onConfigChange(config.copy(bigText = it)) },
            label = { Text("Expanded text") },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth().testTag("big_text_input"),
          )
          OutlinedTextField(
            value = config.bigContentTitle,
            onValueChange = { onConfigChange(config.copy(bigContentTitle = it)) },
            label = { Text("Expanded title") },
            placeholder = { Text("optional") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = config.summaryText,
            onValueChange = { onConfigChange(config.copy(summaryText = it)) },
            label = { Text("Summary") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        NotificationStyleOption.INBOX -> {
          listOf(
            "Line 1" to config.inboxLine1,
            "Line 2" to config.inboxLine2,
            "Line 3" to config.inboxLine3,
            "Line 4 (optional)" to config.inboxLine4,
            "Line 5 (optional)" to config.inboxLine5,
          ).forEachIndexed { idx, (label, value) ->
            OutlinedTextField(
              value = value,
              onValueChange = { newValue ->
                onConfigChange(
                  when (idx) {
                    0 -> config.copy(inboxLine1 = newValue)
                    1 -> config.copy(inboxLine2 = newValue)
                    2 -> config.copy(inboxLine3 = newValue)
                    3 -> config.copy(inboxLine4 = newValue)
                    else -> config.copy(inboxLine5 = newValue)
                  }
                )
              },
              label = { Text(label) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("inbox_line_${idx + 1}_input"),
            )
          }
          OutlinedTextField(
            value = config.summaryText,
            onValueChange = { onConfigChange(config.copy(summaryText = it)) },
            label = { Text("Summary") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        NotificationStyleOption.BIG_PICTURE -> {
          Text(
            text = "Generates a wide banner from the title and accent color.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = config.bigContentTitle,
            onValueChange = { onConfigChange(config.copy(bigContentTitle = it)) },
            label = { Text("Banner title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = config.summaryText,
            onValueChange = { onConfigChange(config.copy(summaryText = it)) },
            label = { Text("Banner subtitle") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        NotificationStyleOption.MESSAGING -> {
          OutlinedTextField(
            value = config.conversationTitle,
            onValueChange = { onConfigChange(config.copy(conversationTitle = it)) },
            label = { Text("Conversation title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("conversation_title_input"),
          )
          OutlinedTextField(
            value = config.senderName,
            onValueChange = { onConfigChange(config.copy(senderName = it)) },
            label = { Text("Sender 1") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("sender_name_input"),
          )
          OutlinedTextField(
            value = config.messageText,
            onValueChange = { onConfigChange(config.copy(messageText = it)) },
            label = { Text("Message 1") },
            modifier = Modifier.fillMaxWidth().testTag("message_text_input"),
          )
          OutlinedTextField(
            value = config.secondMessageSender,
            onValueChange = { onConfigChange(config.copy(secondMessageSender = it)) },
            label = { Text("Sender 2") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = config.secondMessageText,
            onValueChange = { onConfigChange(config.copy(secondMessageText = it)) },
            label = { Text("Message 2 (optional)") },
            modifier = Modifier.fillMaxWidth(),
          )
        }
        NotificationStyleOption.PROGRESS -> {
          ProgressFieldsSection(config = config, onConfigChange = onConfigChange)
        }
        NotificationStyleOption.MEDIA -> {
          Text(
            text = "Media layout with album tile and Prev / Pause / Next if action titles are empty.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        NotificationStyleOption.CALL -> {
          OutlinedTextField(
            value = config.callerName,
            onValueChange = { onConfigChange(config.copy(callerName = it)) },
            label = { Text("Caller name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("caller_name_input"),
          )
          Text(
            text = "Incoming-call layout with Decline and Answer. This phone may still treat it as a test call, not a real one.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (config.style != NotificationStyleOption.PROGRESS) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LabeledCheckboxRow(
          checked = config.enableProgressOnOtherStyles,
          onCheckedChange = { onConfigChange(config.copy(enableProgressOnOtherStyles = it)) },
          title = "Also show a progress bar",
          subtitle = "Attach progress to this style",
        )
        AnimatedVisibility(visible = config.enableProgressOnOtherStyles) {
          ProgressFieldsSection(config = config, onConfigChange = onConfigChange)
        }
      }
    }

    SectionCard(
      title = "Behavior",
      icon = Icons.Default.Tune,
      helpTopic = GodModeHelp.behavior,
      onHelp = showHelp,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        DropdownSelector(
          label = "Lock screen",
          selected = config.visibility,
          options = VisibilityOption.entries,
          optionLabel = { it.label },
          onSelect = { onConfigChange(config.copy(visibility = it)) },
          modifier = Modifier.weight(1f),
        )
        HelpIconButton(topic = GodModeHelp.visibility, onClick = showHelp)
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = config.badgeNumber,
          onValueChange = { raw ->
            onConfigChange(config.copy(badgeNumber = raw.filter { it.isDigit() }.take(4)))
          },
          label = { Text("Number") },
          placeholder = { Text("badge") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f).testTag("badge_number_input"),
        )
        HelpIconButton(topic = GodModeHelp.number, onClick = showHelp)
      }
      DropdownSelector(
        label = "Category",
        selected = config.category,
        options = CategoryOption.entries,
        optionLabel = { it.label },
        onSelect = { onConfigChange(config.copy(category = it)) },
      )
      OutlinedTextField(
        value = config.groupKey,
        onValueChange = { onConfigChange(config.copy(groupKey = it)) },
        label = { Text("Group key") },
        placeholder = { Text("optional") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("group_key_input"),
      )
      LabeledCheckboxRow(
        checked = config.ongoing,
        onCheckedChange = { onConfigChange(config.copy(ongoing = it)) },
        title = "Ongoing",
        subtitle = "Harder to swipe away",
      )
      LabeledCheckboxRow(
        checked = config.autoCancel,
        onCheckedChange = { onConfigChange(config.copy(autoCancel = it)) },
        title = "Auto cancel",
        subtitle = "Dismiss when tapped",
      )
      LabeledCheckboxRow(
        checked = config.onlyAlertOnce,
        onCheckedChange = { onConfigChange(config.copy(onlyAlertOnce = it)) },
        title = "Only alert once",
        subtitle = "No sound or vibration when updating the same ID",
      )
    }

    SectionCard(
      title = "Actions",
      icon = Icons.Default.SmartButton,
      badge = "max 3",
      helpTopic = GodModeHelp.actions,
      onHelp = showHelp,
    ) {
      if (config.style == NotificationStyleOption.CALL) {
        Text(
          text = "Call style supplies Decline and Answer automatically.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        Text(
          text = "Non-empty titles add buttons that show a Toast when tapped.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = config.action1Title,
          onValueChange = { onConfigChange(config.copy(action1Title = it)) },
          label = { Text("Action 1") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("action_1_input"),
        )
        OutlinedTextField(
          value = config.action2Title,
          onValueChange = { onConfigChange(config.copy(action2Title = it)) },
          label = { Text("Action 2") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("action_2_input"),
        )
        OutlinedTextField(
          value = config.action3Title,
          onValueChange = { onConfigChange(config.copy(action3Title = it)) },
          label = { Text("Action 3 (optional)") },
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
      title = "Indeterminate progress",
      subtitle = "Looping bar; max and current are ignored",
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
            "${config.channel.label} · ${config.style.label} · ${config.visibility.label}" +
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
