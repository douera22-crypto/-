package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {
  const val CHANNEL_TASKS_ID = "al_mudeer_tasks_channel"
  const val CHANNEL_REMINDERS_ID = "al_mudeer_reminders_channel"
  const val CHANNEL_ADVISOR_ID = "al_mudeer_advisor_channel"

  fun createNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

      val taskChannel = NotificationChannel(
        CHANNEL_TASKS_ID,
        "تنبيهات المهام التنفيذية",
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "إشعارات تذكير بالمهام والمواعيد الهامة"
        enableVibration(true)
      }

      val reminderChannel = NotificationChannel(
        CHANNEL_REMINDERS_ID,
        "تذكيرات وتأكيدات المدير",
        NotificationManager.IMPORTANCE_DEFAULT
      ).apply {
        description = "تذكيرات الإنجاز ومتابعة الأهداف والديون"
      }

      val advisorChannel = NotificationChannel(
        CHANNEL_ADVISOR_ID,
        "اقتراحات المستشار التنفيذي",
        NotificationManager.IMPORTANCE_DEFAULT
      ).apply {
        description = "اقتراحات ذكية ونصائح إدارية يومية"
      }

      notificationManager.createNotificationChannels(
        listOf(taskChannel, reminderChannel, advisorChannel)
      )
    }
  }

  fun sendTaskReminderNotification(
    context: Context,
    taskId: Int,
    title: String,
    timeText: String,
    requireConfirmation: Boolean = false
  ) {
    createNotificationChannels(context)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ActivityCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
      ) {
        return
      }
    }

    val intent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      taskId,
      intent,
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    val contentMessage = if (requireConfirmation) {
      "🕒 موعد المهمة: $timeText | 🛡️ تتطلب تأكيد الإنجاز الإداري"
    } else {
      "🕒 موعد المهمة: $timeText | حان وقت التنفيذ والمتابعة"
    }

    val builder = NotificationCompat.Builder(context, CHANNEL_TASKS_ID)
      .setSmallIcon(R.drawable.ic_almudeer_logo)
      .setContentTitle("📌 تذكير المدير: $title")
      .setContentText(contentMessage)
      .setStyle(NotificationCompat.BigTextStyle().bigText("$contentMessage\n\nتطبيق المدير - إدارتك الذكية للمهام والمالية والمشاريع."))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setContentIntent(pendingIntent)
      .setAutoCancel(true)

    try {
      NotificationManagerCompat.from(context).notify(taskId.coerceAtLeast(1001), builder.build())
    } catch (_: SecurityException) {
      // Handled if permission revoked
    }
  }

  fun sendExecutiveAlertNotification(
    context: Context,
    title: String,
    message: String
  ) {
    createNotificationChannels(context)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ActivityCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
      ) {
        return
      }
    }

    val intent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      (System.currentTimeMillis() % 10000).toInt(),
      intent,
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    val builder = NotificationCompat.Builder(context, CHANNEL_REMINDERS_ID)
      .setSmallIcon(R.drawable.ic_almudeer_logo)
      .setContentTitle("👑 المدير: $title")
      .setContentText(message)
      .setStyle(NotificationCompat.BigTextStyle().bigText(message))
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setContentIntent(pendingIntent)
      .setAutoCancel(true)

    try {
      NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % 10000).toInt(), builder.build())
    } catch (_: SecurityException) {
      // Handled
    }
  }
}
