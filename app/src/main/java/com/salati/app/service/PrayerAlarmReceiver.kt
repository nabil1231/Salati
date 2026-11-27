package com.salati.app.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.salati.app.MainActivity
import com.salati.app.R
import com.salati.app.model.PrayerTimeItem

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerNameFr = intent.getStringExtra("PRAYER_NAME_FR") ?: "Prière"
        val prayerNameAr = intent.getStringExtra("PRAYER_NAME_AR") ?: "الصلاة"

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "salati_adhan_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Alertes Horaires de Prière",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications pour les cinq prières quotidiennes"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingOpen = PendingIntent.getActivity(
            context,
            prayerNameFr.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("Heure de $prayerNameFr ($prayerNameAr)")
            .setContentText("Allahu Akbar — Il est l'heure d'accomplir la prière de $prayerNameFr.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(defaultSound)
            .setAutoCancel(true)
            .setContentIntent(pendingOpen)
            .build()

        notificationManager.notify(prayerNameFr.hashCode(), notification)
    }

    companion object {
        fun schedulePrayerAlarms(
            context: Context,
            prayers: List<PrayerTimeItem>,
            enabledKeys: Set<String>
        ) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val now = System.currentTimeMillis()

            for (prayer in prayers) {
                if (!prayer.isPrayer) continue
                val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    putExtra("PRAYER_NAME_FR", prayer.nameFr)
                    putExtra("PRAYER_NAME_AR", prayer.nameAr)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    prayer.key.hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                if (enabledKeys.contains(prayer.key) && prayer.timestampMillis > now) {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                            !alarmManager.canScheduleExactAlarms()
                        ) {
                            alarmManager.setAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                prayer.timestampMillis,
                                pendingIntent
                            )
                        } else {
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                prayer.timestampMillis,
                                pendingIntent
                            )
                        }
                    } catch (_: SecurityException) {
                        alarmManager.set(
                            AlarmManager.RTC_WAKEUP,
                            prayer.timestampMillis,
                            pendingIntent
                        )
                    }
                } else {
                    alarmManager.cancel(pendingIntent)
                }
            }
        }
    }
}
