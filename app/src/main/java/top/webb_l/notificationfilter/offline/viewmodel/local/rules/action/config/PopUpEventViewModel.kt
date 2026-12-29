package top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config

import android.service.notification.StatusBarNotification

data class PopUpEventViewModel(
    val title: String,
    val subtitle: String,
    val content: String,
    val packageName: String,
    val statusBarNotification: StatusBarNotification
)