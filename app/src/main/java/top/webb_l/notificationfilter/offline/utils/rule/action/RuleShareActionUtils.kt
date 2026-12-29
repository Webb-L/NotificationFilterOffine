package top.webb_l.notificationfilter.offline.utils.rule.action

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.reductionNotificationUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.export_and_import.FilterRuleData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleShareData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.service.OpenOtherAppNotificationService
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotificationData
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleShareActionUtils(
    private val context: Context,
    private val service: FilterNotificationListenerService?
) {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared

    // 通知id，延迟时间
    val delayRemove = mutableMapOf<Int, Int>()

    // 通知id，类型
    val followType = mutableMapOf<Int, Follow>()

    data class Follow(var key: String, val type: Int)

    init {
        MainScope().launch {
            repeat(Int.MAX_VALUE) {
                delay(sharedPreference.getInt("continued_share_notification_delay", 2) * 1000L)
                followType.forEach { (notificationId, follow) ->
                    if (follow.type == 1 && follow.key.isNotEmpty() && service != null) {
                        val statusBarNotifications = service.activeNotifications ?: arrayOf()
                        statusBarNotifications.forEachIndexed { index, statusBarNotification ->

                            val notification = statusBarNotification.notification
                            if (
                                statusBarNotification.id == notificationId &&
                                notification.channelId != "notification_channel_share_notification"
                            ) {
                                val extras = notification.extras
                                reductionNotificationUtils.createShareNotification(
                                    extras.getCharSequence(Notification.EXTRA_TITLE, "").toString(),
                                    extras.getCharSequence(Notification.EXTRA_SUB_TEXT, "")
                                        .toString(),
                                    extras.getCharSequence(Notification.EXTRA_TEXT, "").toString(),
                                    R.drawable.ic_baseline_ios_share,
                                    largeIcon = try {
                                        notification.getLargeIcon()
                                            .loadDrawable(context)
                                    } catch (_: Exception) {
                                        null
                                    },
                                    channelId = "share_notification",
                                    notificationId = notificationId
                                )
                                return@forEach
                            }
                            // 父通知已经消失。
                            if (index == statusBarNotifications.size - 1) followType.remove(
                                notificationId
                            )
                        }
                        service.cancelNotification(follow.key)
                    }
                }
            }
        }
    }

    fun runAction(
        packageName: String,
        notificationId: Long,
        notificationInfo: SimpleStatusBarNotification,
        ruleData: FilterRuleData,
        largeIcon: Icon?,
    ) {
        val notificationInfoId = notificationInfo.notificationId
        val share = ruleData.share ?: RuleShareData()
        if (share.type == 0) delayRemove[notificationInfoId] = share.second
        if (share.type == 1) followType[notificationInfoId] = Follow("", share.followType)

        FilterNotificationListenerService.shareNotification++
        val intent = Intent(context, OpenOtherAppNotificationService::class.java).apply {
            putExtra("channel", "share_notification")
            putExtra("channelId", notificationId.toInt())
            putExtra("notificationId", notificationId)
            putExtra("type", 0)
            putExtra("clickState", true)
        }
        val activity =
            PendingIntent.getService(
                context,
                notificationInfoId,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

        val outputTitle = OutputMatchNotification.outputTexts(
            notificationInfo,
            ruleData.output,
            share.title,
            packageName,
        )

        val outputSubTitle = OutputMatchNotification.outputTexts(
            notificationInfo,
            ruleData.output,
            share.subtitle,
            packageName,
        )

        val outputContent = OutputMatchNotification.outputTexts(
            notificationInfo,
            ruleData.output,
            share.content,
            packageName,
        )

        reductionNotificationUtils.createShareNotification(
            if (notificationInfo.title.isEmpty()) "" else outputTitle,
            if (notificationInfo.subtitle.isEmpty()) "" else outputSubTitle,
            if (notificationInfo.content.isEmpty()) "" else outputContent,
            R.drawable.ic_baseline_ios_share,
            largeIcon = largeIcon?.loadDrawable(context),
            channelId = "share_notification",
            notificationId = notificationInfoId,
            contentIntent = activity,
            fullScreenIntent = activity,
        )
    }


    fun testAction(
        notificationInfo: RuleActionTestNotificationData,
        share: RuleShareData,
    ) {
        val notificationId = notificationInfo.statusBarNotification.id
        if (share.type == 0) delayRemove[notificationId] = share.second
        if (share.type == 1) followType[notificationId] = Follow("", share.followType)

        reductionNotificationUtils.createShareNotification(
            notificationInfo.title.ifEmpty { "" },
            notificationInfo.subtitle.ifEmpty { "" },
            notificationInfo.content.ifEmpty { "" },
            R.drawable.ic_baseline_ios_share,
            channelId = "share_notification",
            notificationId = notificationId
        )
    }
}