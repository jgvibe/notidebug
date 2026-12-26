package com.example.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class HelpTopic(
  val title: String,
  val body: String,
)

@Composable
fun HelpIconButton(
  topic: HelpTopic,
  onClick: (HelpTopic) -> Unit,
  modifier: Modifier = Modifier,
) {
  IconButton(
    onClick = { onClick(topic) },
    modifier = modifier.size(36.dp),
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
      contentDescription = "Explain ${topic.title}",
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(18.dp),
    )
  }
}

@Composable
fun HelpDialog(
  topic: HelpTopic,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(topic.title) },
    text = { Text(topic.body) },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Got it")
      }
    },
  )
}

object GodModeHelp {
  val posting =
    HelpTopic(
      title = "Posting",
      body =
        "Notification ID decides whether this is a new notification or an update. Posting the same ID again replaces the existing one. Channel is what this phone actually uses for sound and heads-up. High peeks and plays sound. Default alerts without peeking. Low is silent.",
    )
  val id =
    HelpTopic(
      title = "Notification ID",
      body =
        "Each ID is one slot. Same ID updates that slot. A new ID stacks another notification. If the ID is blank, this app posts as ID 1.",
    )
  val channel =
    HelpTopic(
      title = "Channel",
      body =
        "On this Galaxy S25 Ultra, the channel controls interruption. The old Priority spinner was removed because Android 8+ ignores it.",
    )
  val text =
    HelpTopic(
      title = "Text",
      body =
        "Title and body are the two lines you see in the shade. Subtext appears in the header next to the app name. Content Info and Ticker were removed because this phone does not show them.",
    )
  val look =
    HelpTopic(
      title = "Look",
      body =
        "Small icon is the status-bar icon. Accent color tints the notification. Large icon is the square tile on the right. Timestamp can be hidden or shifted into the past or future.",
    )
  val style =
    HelpTopic(
      title = "Expanded style",
      body =
        "This changes the layout after you expand the notification. Standard is title and body only. BigText, Inbox, BigPicture, Messaging, Progress, Media, and Call each add their own extra fields.",
    )
  val behavior =
    HelpTopic(
      title = "Behavior",
      body =
        "Visibility controls lock-screen content. Number can change the Samsung icon badge while the notification is posted. Category and group key hint how the system should rank or bundle it. Ongoing resists swipe-away. Auto cancel dismisses on tap. Only alert once silences updates to the same ID.",
    )
  val number =
    HelpTopic(
      title = "Number",
      body =
        "This phone’s launcher can show a badge count. Number overrides that count while this notification stays posted. Leave it blank to let Samsung count notifications normally.",
    )
  val visibility =
    HelpTopic(
      title = "Lock screen",
      body =
        "Public shows the full notification on the lock screen. Private hides sensitive text. Secret hides the notification from the lock screen.",
    )
  val actions =
    HelpTopic(
      title = "Actions",
      body =
        "Up to three buttons. Tapping one shows a Toast. Call style ignores these and uses Decline and Answer. Media style adds Prev, Pause, and Next if you leave the titles empty.",
    )
}
