package top.webb_l.notificationfilter.offline.service

import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.widget.Toast
import androidx.core.app.NotificationCompat
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationManager
import top.webb_l.notificationfilter.offline.R

class OpenOtherAppNotificationService : Service() {

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channel = intent?.getStringExtra("channel") ?: ""
        val channelId = intent?.getIntExtra("channelId", 0) ?: 0
        val notificationId = intent?.getLongExtra("notificationId", 0) ?: 0
        val type = intent?.getIntExtra("type", 0) ?: 0
        val openState = intent?.getBooleanExtra("clickState", true) ?: true
        if (notificationId == 0.toLong() || channelId == 0) {
            return flags
        }
        when (type) {
            0 -> {
                /**
                 * 修改通知信息
                 */
                val builder = NotificationCompat.Builder(applicationContext, channel)
                builder.setOngoing(false)
                builder.setSmallIcon(R.drawable.ic_baseline_vertical_align_top)
                notificationManager.notify(channelId, builder.build())
            }
        }
        /**
         * 取消通知并关闭页面。
         */
        notificationManager.cancel(channelId)
        /**
         * 跳转到相应的通知页
         */
        val sbn =
            FilterNotificationListenerService.notificationIntent[notificationId]
        if (sbn != null) {
            try {
                if (openState) {
                    sbn.notification.contentIntent.send()
                }
            } catch (e: PendingIntent.CanceledException) {
                Toast.makeText(this, getString(R.string.open_failure), Toast.LENGTH_SHORT)
                    .show()
                FilterNotificationListenerService.notificationIntent.remove(
                    notificationId,
                    sbn
                )
            }
        }
        return flags
    }
}