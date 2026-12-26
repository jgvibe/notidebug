package com.example.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.content.ContextCompat
import androidx.media.app.NotificationCompat as MediaNotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.model.ChannelOption
import com.example.model.NotificationConfig
import com.example.model.NotificationStyleOption

/**
 * Receives custom notification action taps and surfaces immediate feedback via Toast.
 */
class NotificationActionReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val actionTitle = intent.getStringExtra(EXTRA_ACTION_TITLE) ?: "Action"
    val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
    val message =
      if (notificationId >= 0) {
        "Action \"$actionTitle\" triggered (ID $notificationId)"
      } else {
        "Action \"$actionTitle\" triggered"
      }
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
  }

  companion object {
    const val EXTRA_ACTION_TITLE = "extra_action_title"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
  }
}

sealed interface PostResult {
  data class Success(val id: Int, val channelId: String, val styleLabel: String) : PostResult
  data object PermissionDenied : PostResult
  data class Error(val message: String) : PostResult
}

object NotificationHelper {

  /**
   * Registers all three notification channels on app launch.
   * On Android 8.0+ (API 26+), channel importance controls peeking, sound, and interruption
   * behavior and overrides builder priority.
   */
  fun createNotificationChannels(context: Context) {
    val manager = context.getSystemService(NotificationManager::class.java) ?: return

    val channels =
      listOf(
        NotificationChannel(
            ChannelOption.HIGH.id,
            context.getString(R.string.channel_high_name),
            NotificationManager.IMPORTANCE_HIGH,
          )
          .apply { description = context.getString(R.string.channel_high_desc) },
        NotificationChannel(
            ChannelOption.DEFAULT.id,
            context.getString(R.string.channel_default_name),
            NotificationManager.IMPORTANCE_DEFAULT,
          )
          .apply { description = context.getString(R.string.channel_default_desc) },
        NotificationChannel(
            ChannelOption.LOW.id,
            context.getString(R.string.channel_low_name),
            NotificationManager.IMPORTANCE_LOW,
          )
          .apply { description = context.getString(R.string.channel_low_desc) },
      )

    manager.createNotificationChannels(channels)
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun buildAndPostNotification(context: Context, config: NotificationConfig): PostResult {
    if (!hasNotificationPermission(context)) {
      return PostResult.PermissionDenied
    }

    val notificationId = config.notificationId.trim().toIntOrNull() ?: 1
    return try {
      val notification = buildNotification(context, config, notificationId)
      val manager = NotificationManagerCompat.from(context)
      if (!manager.areNotificationsEnabled()) {
        return PostResult.PermissionDenied
      }
      manager.notify(notificationId, notification)
      PostResult.Success(
        id = notificationId,
        channelId = config.channel.id,
        styleLabel = config.style.label,
      )
    } catch (securityException: SecurityException) {
      PostResult.PermissionDenied
    } catch (e: Exception) {
      PostResult.Error(e.localizedMessage ?: "Failed to post notification")
    }
  }

  /**
   * Posts a clean, high-importance notification for Normal mode with a unique stacking ID.
   */
  fun postQuickNotification(
    context: Context,
    title: String,
    message: String,
    notificationId: Int,
  ): PostResult {
    if (!hasNotificationPermission(context)) {
      return PostResult.PermissionDenied
    }

    val resolvedTitle = title.trim().ifBlank { "Test Notification" }
    val resolvedMessage = message.trim().ifBlank { null }

    return try {
      val manager = NotificationManagerCompat.from(context)
      if (!manager.areNotificationsEnabled()) {
        return PostResult.PermissionDenied
      }

      val builder =
        NotificationCompat.Builder(context, ChannelOption.HIGH.id)
          .setSmallIcon(R.drawable.ic_notif_info)
          .setContentTitle(resolvedTitle)
          .setContentText(resolvedMessage)
          .setPriority(NotificationCompat.PRIORITY_HIGH)
          .setAutoCancel(true)
          .setShowWhen(true)
          .setWhen(System.currentTimeMillis())
          .setContentIntent(createContentIntent(context, notificationId))

      if (resolvedMessage != null && resolvedMessage.length > 48) {
        builder.setStyle(NotificationCompat.BigTextStyle().bigText(resolvedMessage))
      }

      manager.notify(notificationId, builder.build())
      PostResult.Success(
        id = notificationId,
        channelId = ChannelOption.HIGH.id,
        styleLabel = "Normal",
      )
    } catch (securityException: SecurityException) {
      PostResult.PermissionDenied
    } catch (e: Exception) {
      PostResult.Error(e.localizedMessage ?: "Failed to post notification")
    }
  }

  /** Android 8+ ignores builder priority; keep it aligned with the chosen channel. */
  private fun channelPriority(channel: ChannelOption): Int {
    return when (channel) {
      ChannelOption.HIGH -> NotificationCompat.PRIORITY_HIGH
      ChannelOption.DEFAULT -> NotificationCompat.PRIORITY_DEFAULT
      ChannelOption.LOW -> NotificationCompat.PRIORITY_LOW
    }
  }

  fun clearAllNotifications(context: Context) {
    NotificationManagerCompat.from(context).cancelAll()
  }

  fun getActiveNotificationCount(context: Context): Int {
    val manager = context.getSystemService(NotificationManager::class.java) ?: return 0
    return manager.activeNotifications.size
  }

  /**
   * Constructs a complete NotificationCompat.Builder from the current form configuration.
   */
  private fun buildNotification(
    context: Context,
    config: NotificationConfig,
    notificationId: Int,
  ): Notification {
    // 1. Initialize builder with the selected NotificationChannel ID.
    val builder =
      NotificationCompat.Builder(context, config.channel.id)
        .setSmallIcon(config.smallIcon.resId)
        .setContentTitle(config.contentTitle.ifBlank { null })
        .setContentText(config.contentText.ifBlank { null })
        .setSubText(config.subText.ifBlank { null })
        .setPriority(channelPriority(config.channel))
        .setVisibility(config.visibility.value)
        .setOngoing(config.ongoing)
        .setAutoCancel(config.autoCancel)
        .setOnlyAlertOnce(config.onlyAlertOnce)
        .setContentIntent(createContentIntent(context, notificationId))

    // 2. Timestamp / When configuration.
    val customMinutes = config.customWhenOffsetMinutes.trim().toLongOrNull()
    val offsetMinutes = customMinutes ?: config.timestampPreset.offsetMinutes
    builder.setWhen(System.currentTimeMillis() + offsetMinutes * 60_000L)
    builder.setShowWhen(config.showWhen)

    // 3. Optional badge number, accent color, category, and group key.
    config.badgeNumber.trim().toIntOrNull()?.takeIf { it >= 0 }?.let { builder.setNumber(it) }
    config.accentColor.colorInt?.let { builder.setColor(it) }

    val effectiveCategory =
      config.category.value
        ?: when (config.style) {
          NotificationStyleOption.MEDIA -> NotificationCompat.CATEGORY_TRANSPORT
          NotificationStyleOption.CALL -> NotificationCompat.CATEGORY_CALL
          NotificationStyleOption.PROGRESS -> NotificationCompat.CATEGORY_PROGRESS
          NotificationStyleOption.MESSAGING -> NotificationCompat.CATEGORY_MESSAGE
          else -> null
        }
    effectiveCategory?.let { builder.setCategory(it) }

    if (config.groupKey.isNotBlank()) {
      builder.setGroup(config.groupKey.trim())
    }

    // 4. Optional generated Large Icon bitmap (also forced nicely for MediaStyle).
    val accentColor = config.accentColor.colorInt ?: 0xFF0284C7.toInt()
    if (config.includeLargeIcon || config.style == NotificationStyleOption.MEDIA) {
      builder.setLargeIcon(generateLargeIconBitmap(config.contentTitle, accentColor))
    }

    // 5. Apply progress bar when Progress style is active or user toggled it on.
    if (config.style == NotificationStyleOption.PROGRESS || config.enableProgressOnOtherStyles) {
      val max = (config.progressMax.trim().toIntOrNull() ?: 100).coerceAtLeast(1)
      val current = (config.progressCurrent.trim().toIntOrNull() ?: 0).coerceIn(0, max)
      builder.setProgress(max, current, config.progressIndeterminate)
    }

    // 6. Apply selected NotificationCompat expanded style.
    applyStyle(context, builder, config, notificationId, accentColor)

    // 7. Add up to three custom action buttons (skip when CallStyle manages its own actions).
    var mediaActionCount = 0
    if (config.style != NotificationStyleOption.CALL) {
      val actions =
        listOf(config.action1Title, config.action2Title, config.action3Title)
          .map { it.trim() }
          .filter { it.isNotEmpty() }

      actions.forEachIndexed { index, title ->
        val actionIntent = createActionIntent(context, notificationId, index, title)
        builder.addAction(config.smallIcon.resId, title, actionIntent)
      }
      mediaActionCount = actions.size

      // Provide quick transport controls for basic MediaStyle demonstration if no custom actions.
      if (config.style == NotificationStyleOption.MEDIA && actions.isEmpty()) {
        builder.addAction(
          android.R.drawable.ic_media_previous,
          "Prev",
          createActionIntent(context, notificationId, 10, "Prev"),
        )
        builder.addAction(
          android.R.drawable.ic_media_pause,
          "Pause",
          createActionIntent(context, notificationId, 11, "Pause"),
        )
        builder.addAction(
          android.R.drawable.ic_media_next,
          "Next",
          createActionIntent(context, notificationId, 12, "Next"),
        )
        mediaActionCount = 3
      }
    }

    // 8. MediaStyle must be applied after actions exist so compact-view indices are valid.
    if (config.style == NotificationStyleOption.MEDIA) {
      val mediaStyle = MediaNotificationCompat.MediaStyle()
      if (mediaActionCount > 0) {
        val compact = (0 until minOf(3, mediaActionCount)).toList().toIntArray()
        mediaStyle.setShowActionsInCompactView(*compact)
      }
      builder.setStyle(mediaStyle)
    }

    // 9. CallStyle is demoted on current Android unless it has a full-screen intent
    // (or a phone-call foreground service). This debugger uses the full-screen intent path.
    if (config.style == NotificationStyleOption.CALL) {
      builder.setOngoing(true)
      builder.setFullScreenIntent(createContentIntent(context, notificationId), true)
    }

    return builder.build()
  }

  private fun applyStyle(
    context: Context,
    builder: NotificationCompat.Builder,
    config: NotificationConfig,
    notificationId: Int,
    accentColor: Int,
  ) {
    when (config.style) {
      NotificationStyleOption.STANDARD,
      NotificationStyleOption.PROGRESS,
      NotificationStyleOption.MEDIA -> {
        // Standard/Progress use core fields. MediaStyle is applied after actions are added.
      }

      NotificationStyleOption.BIG_TEXT -> {
        val style =
          NotificationCompat.BigTextStyle()
            .bigText(config.bigText.ifBlank { config.contentText })
        if (config.bigContentTitle.isNotBlank()) {
          style.setBigContentTitle(config.bigContentTitle)
        }
        if (config.summaryText.isNotBlank()) {
          style.setSummaryText(config.summaryText)
        }
        builder.setStyle(style)
      }

      NotificationStyleOption.INBOX -> {
        val style = NotificationCompat.InboxStyle()
        if (config.bigContentTitle.isNotBlank()) {
          style.setBigContentTitle(config.bigContentTitle)
        }
        listOf(
            config.inboxLine1,
            config.inboxLine2,
            config.inboxLine3,
            config.inboxLine4,
            config.inboxLine5,
          )
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .forEach { style.addLine(it) }
        if (config.summaryText.isNotBlank()) {
          style.setSummaryText(config.summaryText)
        }
        builder.setStyle(style)
      }

      NotificationStyleOption.BIG_PICTURE -> {
        val banner =
          generateBigPictureBitmap(
            title = config.bigContentTitle.ifBlank { config.contentTitle.ifBlank { "BigPicture" } },
            subtitle = config.summaryText.ifBlank { config.channel.id },
            accentColor = accentColor,
          )
        val style = NotificationCompat.BigPictureStyle().bigPicture(banner)
        if (config.bigContentTitle.isNotBlank()) {
          style.setBigContentTitle(config.bigContentTitle)
        }
        if (config.summaryText.isNotBlank()) {
          style.setSummaryText(config.summaryText)
        }
        builder.setStyle(style)
      }

      NotificationStyleOption.MESSAGING -> {
        // MessagingStyle requires a Person with a non-empty name.
        val me = Person.Builder().setName("You").build()
        val sender = Person.Builder().setName(config.senderName.ifBlank { "Developer" }).build()
        val now = System.currentTimeMillis()
        val style = NotificationCompat.MessagingStyle(me)
        if (config.conversationTitle.isNotBlank()) {
          style.setConversationTitle(config.conversationTitle)
          style.setGroupConversation(true)
        }
        style.addMessage(
          config.messageText.ifBlank { config.contentText.ifBlank { "Hello from debugger!" } },
          now - 60_000L,
          sender,
        )
        if (config.secondMessageText.isNotBlank()) {
          val secondSender =
            Person.Builder().setName(config.secondMessageSender.ifBlank { "Teammate" }).build()
          style.addMessage(config.secondMessageText, now, secondSender)
        }
        builder.setStyle(style)
      }

      NotificationStyleOption.CALL -> {
        val caller = Person.Builder().setName(config.callerName.ifBlank { "Incoming Caller" }).build()
        val declineIntent = createActionIntent(context, notificationId, 20, "Decline Call")
        val answerIntent = createActionIntent(context, notificationId, 21, "Answer Call")
        val callStyle =
          NotificationCompat.CallStyle.forIncomingCall(caller, declineIntent, answerIntent)
        builder.setStyle(callStyle)
        builder.setContentText("Incoming call…")
      }
    }
  }

  /** Creates a PendingIntent that reopens MainActivity when the user taps the notification. */
  private fun createContentIntent(context: Context, notificationId: Int): PendingIntent {
    val intent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
      }
    return PendingIntent.getActivity(
      context,
      notificationId * 100,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  /** Creates a broadcast PendingIntent for action buttons that triggers a Toast. */
  private fun createActionIntent(
    context: Context,
    notificationId: Int,
    actionIndex: Int,
    title: String,
  ): PendingIntent {
    val intent =
      Intent(context, NotificationActionReceiver::class.java).apply {
        putExtra(NotificationActionReceiver.EXTRA_ACTION_TITLE, title)
        putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
      }
    val requestCode = notificationId * 100 + actionIndex + 1
    return PendingIntent.getBroadcast(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  /** Generates a crisp rounded-square large icon bitmap from the accent color and initial letter. */
  private fun generateLargeIconBitmap(title: String, accentColor: Int): Bitmap {
    val size = 192
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val bgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          LinearGradient(
            0f,
            0f,
            size.toFloat(),
            size.toFloat(),
            accentColor,
            darkenColor(accentColor, 0.65f),
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), 42f, 42f, bgPaint)

    val initial = title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "N"
    val textPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textSize = 96f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    val textY = size / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(initial, size / 2f, textY, textPaint)
    return bitmap
  }

  /** Generates a sleek wide banner bitmap for BigPictureStyle notifications. */
  private fun generateBigPictureBitmap(title: String, subtitle: String, accentColor: Int): Bitmap {
    val width = 960
    val height = 420
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val bgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          LinearGradient(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            0xFF0F172A.toInt(),
            darkenColor(accentColor, 0.85f),
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // Subtle geometric accent stripe and rings
    val circlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = (accentColor and 0x00FFFFFF) or 0x44000000
      }
    canvas.drawCircle(width * 0.86f, height * 0.25f, 160f, circlePaint)
    canvas.drawCircle(width * 0.78f, height * 0.88f, 110f, circlePaint)

    val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
    canvas.drawRoundRect(RectF(56f, 64f, 290f, 108f), 22f, 22f, pillPaint)

    val pillText =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textSize = 24f
        typeface = Typeface.MONOSPACE
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText("BIG PICTURE", 173f, 94f, pillText)

    val titlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF8FAFC.toInt()
        textSize = 54f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    canvas.drawText(title.take(26), 56f, 240f, titlePaint)

    val subPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFCBD5E1.toInt()
        textSize = 30f
        typeface = Typeface.MONOSPACE
      }
    canvas.drawText(subtitle.take(38), 56f, 295f, subPaint)

    return bitmap
  }

  private fun darkenColor(color: Int, factor: Float): Int {
    val a = (color ushr 24) and 0xFF
    val r = (((color ushr 16) and 0xFF) * factor).toInt().coerceIn(0, 255)
    val g = (((color ushr 8) and 0xFF) * factor).toInt().coerceIn(0, 255)
    val b = ((color and 0xFF) * factor).toInt().coerceIn(0, 255)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
  }
}
