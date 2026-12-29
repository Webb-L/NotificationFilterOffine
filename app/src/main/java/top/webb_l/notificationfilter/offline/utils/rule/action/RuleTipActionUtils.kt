package top.webb_l.notificationfilter.offline.utils.rule.action

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.graphics.drawable.toBitmap
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.reductionNotificationUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleTipData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.service.OpenOtherAppNotificationService
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotificationData
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleTipActionUtils(private val context: Context) {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared

    fun runAction(
        packageName: String,
        notification: Notification,
        notificationId: Long,
        sbnId: Int,
        output: RuleOutputData,
        tip: RuleTipData?,
        notificationInfo: SimpleStatusBarNotification,
    ) {
        val config = tip ?: RuleTipData()
        // 根据配置创建用户能点击的通知。
        val clickState = sharedPreference.getBoolean("tip_notification_click_state", true)
        val showIconState = sharedPreference.getBoolean("tip_notification_icon_show_state", true)
        FilterNotificationListenerService.tipNotification++
        val intent = Intent(context, OpenOtherAppNotificationService::class.java)
        intent.putExtra("channel", config.channel)
        intent.putExtra("channelId", notificationId.toInt())
        intent.putExtra("notificationId", notificationId)
        intent.putExtra("type", 1)
        intent.putExtra("clickState", clickState)

        val activity =
            PendingIntent.getService(
                context,
                notificationId.toInt(),
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        FilterNotificationListenerService.tipNotification += 1

        val titleOutput = OutputMatchNotification.outputTexts(
            notificationInfo,
            output,
            config.title,
            packageName
        )

        val subtitleOutput = OutputMatchNotification.outputTexts(
            notificationInfo,
            output,
            config.subtitle,
            packageName
        )

        val contentOutput = OutputMatchNotification.outputTexts(
            notificationInfo,
            output,
            config.content,
            packageName
        )

        reductionNotificationUtils.apply {
            val builder = createBaseFixedNotification(
                titleOutput,
                subtitleOutput,
                contentOutput,
                R.drawable.ic_baseline_vertical_align_top,
                contentIntent = activity,
                fullScreenIntent = activity,
            )
            builder.setOngoing(false)
            val largeIcon = notification.getLargeIcon()
            if (showIconState) {
                if (largeIcon != null) {
                    builder.setLargeIcon(largeIcon.loadDrawable(context)?.toBitmap())
                } else {
                    val application = ApplicationUtils(context, packageName)
                    val logo = application.getLogo()
                    builder.setLargeIcon(logo.toBitmap())
                }
            }
            try {
                for (action in notification.actions) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        builder.addAction(action.getIcon().resId, action.title, action.actionIntent)
                    }
                }
            } catch (_: NullPointerException) {
            }
            builder.setChannelId(config.channel)
            sendNotification(builder, sbnId)
        }
    }

    fun testAction(
        tip: RuleTipData,
        notificationInfo: RuleActionTestNotificationData,
    ) {
        // 根据配置创建用户能点击的通知。
        val clickState = sharedPreference.getBoolean("tip_notification_click_state", true)
        val showIconState = sharedPreference.getBoolean("tip_notification_icon_show_state", true)
        FilterNotificationListenerService.tipNotification++
        val intent = Intent(context, OpenOtherAppNotificationService::class.java)
        intent.putExtra("channel", tip.channel)
        intent.putExtra("channelId", notificationInfo.statusBarNotification.id)
        intent.putExtra("notificationId", notificationInfo.statusBarNotification.id)
        intent.putExtra("type", 0)
        intent.putExtra("clickState", clickState)

        val activity =
            PendingIntent.getService(
                context,
                notificationInfo.statusBarNotification.id,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        FilterNotificationListenerService.tipNotification += 1

        reductionNotificationUtils.apply {
            val builder = createBaseFixedNotification(
                notificationInfo.title,
                notificationInfo.subtitle,
                notificationInfo.content,
                R.drawable.ic_baseline_vertical_align_top,
                contentIntent = activity,
                fullScreenIntent = activity,
            )
            builder.setOngoing(false)
            val largeIcon = notificationInfo.statusBarNotification.notification.getLargeIcon()
            if (showIconState) {
                if (largeIcon != null) {
                    builder.setLargeIcon(largeIcon.loadDrawable(context)?.toBitmap())
                } else {
                    val application = ApplicationUtils(context, notificationInfo.packageName)
                    val logo = application.getLogo()
                    builder.setLargeIcon(logo.toBitmap())
                }
            }
            try {
                for (action in notificationInfo.statusBarNotification.notification.actions) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        builder.addAction(action.getIcon().resId, action.title, action.actionIntent)
                    }
                }
            } catch (_: NullPointerException) {
            }
            builder.setChannelId(tip.channel)
            sendNotification(builder, notificationInfo.statusBarNotification.id)
        }
    }
}