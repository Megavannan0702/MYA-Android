package com.mya.attendance.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mya.attendance.MainActivity
import com.mya.attendance.R
import com.mya.attendance.data.local.SessionStore
import com.mya.attendance.data.model.StaffReminderResponse
import com.mya.attendance.data.remote.MyaApiService
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * Native 9:00 AM IST staff reminder notification (Mon-Sat).
 * Mirrors the web app's reminder_due() logic so staff get a helpful phone alert
 * even when the app is closed.
 */
class AttendanceReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = SessionStore(applicationContext)
        val user = store.currentUser ?: return Result.success()
        if (user.role != "staff") return Result.success()

        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val now = Calendar.getInstance(ist)
        if (now.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) return Result.success()
        if (now.get(Calendar.HOUR_OF_DAY) < 9) return Result.success()

        val shouldNotify = if (store.demoMode || store.serverUrl.isBlank()) {
            true
        } else {
            try {
                MyaApiService().get<StaffReminderResponse>(
                    store.serverUrl, "/api/staff/reminder", store.token
                ).due
            } catch (_: Exception) {
                false
            }
        }

        if (shouldNotify) {
            showReminderNotification(applicationContext)
        }
        return Result.success()
    }

    private fun showReminderNotification(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Attendance Reminder")
            .setContentText("Today's attendance is not marked yet. Tap to open MYA.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "mya_attendance_reminder"
        private const val NOTIFICATION_ID = 9001
        private const val WORK_NAME = "mya_daily_9am_reminder"

        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Attendance Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Daily 9:00 AM reminder for staff to mark attendance"
                }
                context.getSystemService(NotificationManager::class.java)
                    ?.createNotificationChannel(channel)
            }
        }

        fun scheduleDaily(context: Context) {
            val ist = TimeZone.getTimeZone("Asia/Kolkata")
            val now = Calendar.getInstance(ist)
            val target = Calendar.getInstance(ist).apply {
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
            }
            val delayMs = (target.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
            val request = PeriodicWorkRequestBuilder<AttendanceReminderWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
