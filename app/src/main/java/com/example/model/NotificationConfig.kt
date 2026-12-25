package com.example.model

import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import com.example.R

enum class ChannelOption(
  val id: String,
  val label: String,
  val importanceLabel: String,
  val description: String,
) {
  HIGH(
    id = "high_importance",
    label = "High",
    importanceLabel = "IMPORTANCE_HIGH",
    description = "Heads-up peeking + sound",
  ),
  DEFAULT(
    id = "default_importance",
    label = "Default",
    importanceLabel = "IMPORTANCE_DEFAULT",
    description = "Standard shade + alert",
  ),
  LOW(
    id = "low_importance",
    label = "Low",
    importanceLabel = "IMPORTANCE_LOW",
    description = "Silent, no peeking",
  ),
}

enum class PriorityOption(val label: String, val value: Int) {
  MIN("MIN", NotificationCompat.PRIORITY_MIN),
  LOW("LOW", NotificationCompat.PRIORITY_LOW),
  DEFAULT("DEFAULT", NotificationCompat.PRIORITY_DEFAULT),
  HIGH("HIGH", NotificationCompat.PRIORITY_HIGH),
  MAX("MAX", NotificationCompat.PRIORITY_MAX),
}

enum class VisibilityOption(val label: String, val value: Int) {
  PUBLIC("Public", NotificationCompat.VISIBILITY_PUBLIC),
  PRIVATE("Private", NotificationCompat.VISIBILITY_PRIVATE),
  SECRET("Secret", NotificationCompat.VISIBILITY_SECRET),
}

enum class CategoryOption(val label: String, val value: String?) {
  NONE("None", null),
  MESSAGE("MESSAGE", NotificationCompat.CATEGORY_MESSAGE),
  ALARM("ALARM", NotificationCompat.CATEGORY_ALARM),
  CALL("CALL", NotificationCompat.CATEGORY_CALL),
  EMAIL("EMAIL", NotificationCompat.CATEGORY_EMAIL),
  EVENT("EVENT", NotificationCompat.CATEGORY_EVENT),
  PROGRESS("PROGRESS", NotificationCompat.CATEGORY_PROGRESS),
  REMINDER("REMINDER", NotificationCompat.CATEGORY_REMINDER),
  SERVICE("SERVICE", NotificationCompat.CATEGORY_SERVICE),
  SOCIAL("SOCIAL", NotificationCompat.CATEGORY_SOCIAL),
  STATUS("STATUS", NotificationCompat.CATEGORY_STATUS),
  SYSTEM("SYSTEM", NotificationCompat.CATEGORY_SYSTEM),
  TRANSPORT("TRANSPORT", NotificationCompat.CATEGORY_TRANSPORT),
}

enum class SmallIconOption(val label: String, @DrawableRes val resId: Int) {
  INFO("Info", R.drawable.ic_notif_info),
  EMAIL("Email", R.drawable.ic_notif_email),
  ALERT("Alert", R.drawable.ic_notif_alert),
  CHAT("Chat", R.drawable.ic_notif_chat),
  ALARM("Alarm", R.drawable.ic_notif_alarm),
  STAR("Star", R.drawable.ic_notif_star),
  SYNC("Sync", R.drawable.ic_notif_sync),
}

enum class AccentColorOption(val label: String, @ColorInt val colorInt: Int?) {
  NONE("Default", null),
  CYAN("Cyan", 0xFF0284C7.toInt()),
  EMERALD("Emerald", 0xFF059669.toInt()),
  AMBER("Amber", 0xFFD97706.toInt()),
  CORAL("Coral", 0xFFDC2626.toInt()),
  INDIGO("Indigo", 0xFF4F46E5.toInt()),
  ROSE("Rose", 0xFFE11D48.toInt()),
}

enum class TimestampPreset(val label: String, val offsetMinutes: Long) {
  NOW("Now", 0L),
  FIVE_MIN_AGO("5m ago", -5L),
  ONE_HOUR_AGO("1h ago", -60L),
  ONE_DAY_AGO("1d ago", -1440L),
  IN_ONE_HOUR("+1h", 60L),
}

enum class NotificationStyleOption(val label: String, val description: String) {
  STANDARD("Standard", "Title, text, subtext, and info only"),
  BIG_TEXT("BigTextStyle", "Expandable multi-line paragraph"),
  INBOX("InboxStyle", "Multiple distinct summary lines"),
  BIG_PICTURE("BigPictureStyle", "Generated accent banner bitmap"),
  MESSAGING("MessagingStyle", "Conversation with Person & messages"),
  PROGRESS("Progress", "Determinate or indeterminate bar"),
  MEDIA("MediaStyle", "Transport layout with artwork & controls"),
  CALL("CallStyle", "Incoming call style with caller Person"),
}

data class NotificationConfig(
  val notificationId: String = "1",
  val channel: ChannelOption = ChannelOption.HIGH,
  val smallIcon: SmallIconOption = SmallIconOption.INFO,
  val contentTitle: String = "Notification Debugger",
  val contentText: String = "Tap to reopen app or pull down to inspect expanded layout.",
  val subText: String = "debug@device",
  val contentInfo: String = "DEV",
  val tickerText: String = "Test notification posted",
  val badgeNumber: String = "",
  val includeLargeIcon: Boolean = true,
  val showWhen: Boolean = true,
  val timestampPreset: TimestampPreset = TimestampPreset.NOW,
  val customWhenOffsetMinutes: String = "",
  val priority: PriorityOption = PriorityOption.HIGH,
  val visibility: VisibilityOption = VisibilityOption.PUBLIC,
  val ongoing: Boolean = false,
  val autoCancel: Boolean = true,
  val onlyAlertOnce: Boolean = false,
  val accentColor: AccentColorOption = AccentColorOption.CYAN,
  val category: CategoryOption = CategoryOption.NONE,
  val groupKey: String = "",
  // Style selector & style-specific fields
  val style: NotificationStyleOption = NotificationStyleOption.STANDARD,
  val bigText: String =
    "This is an expanded BigTextStyle notification body. Use it to verify line wrapping, truncation thresholds, and summary text placement in the notification shade.",
  val bigContentTitle: String = "",
  val summaryText: String = "Expanded view",
  val inboxLine1: String = "Alice: Build #42 passed checks",
  val inboxLine2: String = "CI Bot: APK uploaded to artifacts",
  val inboxLine3: String = "Bob: Ready for device QA?",
  val inboxLine4: String = "",
  val inboxLine5: String = "",
  val conversationTitle: String = "Android Dev Team",
  val senderName: String = "Alex",
  val messageText: String = "Can you verify how MessagingStyle looks on One UI?",
  val secondMessageSender: String = "Sam",
  val secondMessageText: String = "Looks crisp with group avatars and timestamps!",
  val callerName: String = "Jordan Patel",
  // Progress indicator (used when style == PROGRESS or enabled on any style)
  val enableProgressOnOtherStyles: Boolean = false,
  val progressMax: String = "100",
  val progressCurrent: String = "64",
  val progressIndeterminate: Boolean = false,
  // Up to 3 notification action buttons
  val action1Title: String = "Acknowledge",
  val action2Title: String = "Inspect",
  val action3Title: String = "",
)

data class NormalModeState(
  val title: String = "",
  val message: String = "",
  val nextNotificationId: Int = 1001,
)

