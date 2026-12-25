package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.SwipeLeft
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.NormalModeState
import com.example.ui.components.SectionCard

/**
 * Minimal, instant notification sender shown by default on app launch.
 * Typing into Title and Message and tapping Test posts a new high-importance notification
 * with an auto-incrementing ID so repeated taps stack cleanly.
 */
@Composable
fun NormalModePage(
  state: NormalModeState,
  hasPermission: Boolean,
  activeCount: Int,
  onTitleChange: (String) -> Unit,
  onMessageChange: (String) -> Unit,
  onClearText: () -> Unit,
  onTestClick: () -> Unit,
  onClearAllClick: () -> Unit,
  onRequestPermission: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxSize()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 18.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    AnimatedVisibility(visible = !hasPermission) {
      PermissionWarningCard(
        onGrantClick = onRequestPermission,
        onSettingsClick = onOpenSettings,
      )
    }

    SectionCard(
      title = "Quick Notification",
      icon = Icons.Default.Bolt,
      badge = "ID #${state.nextNotificationId}",
    ) {
      Text(
        text = "Type a title and message below, then tap Test to send a notification immediately.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      OutlinedTextField(
        value = state.title,
        onValueChange = onTitleChange,
        label = { Text("Title") },
        placeholder = { Text("Test Notification") },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Next,
          ),
        modifier = Modifier.fillMaxWidth().testTag("normal_title_input"),
      )

      OutlinedTextField(
        value = state.message,
        onValueChange = onMessageChange,
        label = { Text("Message") },
        placeholder = { Text("Enter notification text…") },
        minLines = 4,
        maxLines = 7,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Default,
          ),
        modifier = Modifier.fillMaxWidth().testTag("normal_message_input"),
      )

      Spacer(modifier = Modifier.height(4.dp))

      Button(
        onClick = onTestClick,
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("normal_test_button"),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 20.dp),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Send,
          contentDescription = null,
          modifier = Modifier.size(19.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.btn_test),
          style = MaterialTheme.typography.titleMedium,
        )
      }

      if (state.title.isNotEmpty() || state.message.isNotEmpty() || activeCount > 0) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (state.title.isNotEmpty() || state.message.isNotEmpty()) {
            TextButton(
              onClick = onClearText,
              modifier = Modifier.testTag("normal_clear_text_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Clear,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("Clear text")
            }
          }
          Spacer(modifier = Modifier.weight(1f))
          if (activeCount > 0) {
            OutlinedButton(
              onClick = onClearAllClick,
              modifier = Modifier.testTag("normal_clear_all_button"),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.DeleteSweep,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Clear All ($activeCount)")
            }
          }
        }
      }
    }

    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Default.SwipeLeft,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Swipe left or tap God Mode below for channels, styles, progress bars, flags, and actions.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Extra breathing room so scroll clears the floating pill cleanly
    Spacer(modifier = Modifier.height(12.dp))
  }
}
