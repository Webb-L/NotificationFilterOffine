package top.webb_l.notificationfilter.offline.utils.rule.action

import android.app.Notification

interface ClickPendingIntent {
    fun clickPendingIntent(notification: Notification) {
        val contentIntent = notification.contentIntent
        if (contentIntent != null) {
            contentIntent.send()
            return
        }
        val fullScreenIntent = notification.fullScreenIntent
        if (fullScreenIntent != null) {
            fullScreenIntent.send()
            return
        }
        val deleteIntent = notification.deleteIntent
        if (deleteIntent != null) {
            deleteIntent.send()
            return
        }
    }
}