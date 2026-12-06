package me.algosketch.timelog.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import me.algosketch.timelog.R
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/** 앱이 백그라운드에 있는 동안 기록 중임을 알리는 진행 중(ongoing) 알림을 관리한다. */
@Singleton
class RecordingNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val notificationManager = NotificationManagerCompat.from(context)

    /**
     * 잠금 화면에 표시되도록 기본 중요도 채널을 쓴다. 낮은 중요도(무음) 알림은 대부분의 기기에서
     * 잠금 화면에 숨겨지기 때문이다. 대신 소리·진동은 끈다.
     * 채널 중요도는 만든 뒤 바꿀 수 없으므로 새 ID로 만들고, 예전 무음 채널은 지운다.
     */
    fun createChannel() {
        notificationManager.deleteNotificationChannel(LEGACY_CHANNEL_ID)
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.recording_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        notificationManager.createNotificationChannel(channel)
    }

    /** 경과 시간은 시스템 크로노미터가 [startedAt] 기준으로 직접 갱신한다. */
    fun show(typeName: String, startedAt: LocalDateTime) {
        if (!hasPermission()) return

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            context.packageManager.getLaunchIntentForPackage(context.packageName),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, RecordingStopReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        // 잠금 화면에서도 기기 잠금을 풀지 않고 바로 정지할 수 있게 한다.
        val stopAction = NotificationCompat.Action.Builder(
            0,
            context.getString(R.string.recording_notification_stop),
            stopIntent,
        ).setAuthenticationRequired(false).build()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(typeName)
            .setContentText(context.getString(R.string.recording_notification_text))
            .setWhen(startedAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setOngoing(true)
            // setSilent(true)는 알림을 "무음 알림"으로 분류해 잠금 화면에서 숨겨지므로 쓰지 않는다.
            // 소리·진동은 채널에서 끄고, 갱신할 때 다시 울리지 않게만 한다.
            .setOnlyAlertOnce(true)
            // Android 16+ 실시간 업데이트(Live Updates): 잠금 화면·Now Bar·상태 표시줄 칩에 경과 시간을 띄운다.
            // 잠금 화면 알림 목록을 숨기는 설정이어도 이 영역에는 표시된다. 낮은 버전에서는 무시된다.
            .setRequestPromotedOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            // 잠금 화면에서도 타입 이름과 경과 시간을 가리지 않고 보여준다.
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentIntent)
            .addAction(stopAction)
            .build()
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun cancel() {
        notificationManager.cancel(NOTIFICATION_ID)
    }

    private fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    companion object {
        const val CHANNEL_ID = "recording_lockscreen"
        // IMPORTANCE_LOW로 만들었던 예전 채널. 잠금 화면에 숨겨져 #46에서 교체했다.
        private const val LEGACY_CHANNEL_ID = "recording"
        const val NOTIFICATION_ID = 1
    }
}
