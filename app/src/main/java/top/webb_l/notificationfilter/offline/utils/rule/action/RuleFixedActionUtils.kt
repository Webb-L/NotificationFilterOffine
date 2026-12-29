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
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleFixedData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.service.OpenOtherAppNotificationService
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotificationData
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleFixedActionUtils(private val context: Context) {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared

    fun runAction(
        packageName: String,
        notification: Notification,
        notificationId: Long,
        sbnId: Int,
        output: RuleOutputData,
        fixed: RuleFixedData?,
        notificationInfo: SimpleStatusBarNotification,
    ) {
        val config = fixed ?: RuleFixedData()
        // 根据配置创建用户能点击的通知。
        val clickState = sharedPreference.getBoolean("fixed_notification_click_state", true)
        val showIconState = sharedPreference.getBoolean("fixed_notification_icon_show_state", true)
        FilterNotificationListenerService.fixedNotification++
        val intent = Intent(context, OpenOtherAppNotificationService::class.java).apply {
            putExtra("channel", config.channel)
            putExtra("channelId", notificationId.toInt())
            putExtra("notificationId", notificationId)
            putExtra("type", 0)
            putExtra("clickState", clickState)
        }

        val activity =
            PendingIntent.getService(
                context,
                notificationId.toInt(),
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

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
        fixed: RuleFixedData,
        notificationInfo: RuleActionTestNotificationData,
    ) {
        // 根据配置创建用户能点击的通知。
        val clickState = sharedPreference.getBoolean("fixed_notification_click_state", true)
        val showIconState = sharedPreference.getBoolean("fixed_notification_icon_show_state", true)
        FilterNotificationListenerService.fixedNotification++
        val intent = Intent(context, OpenOtherAppNotificationService::class.java)
        intent.putExtra("channel", fixed.channel)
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


        reductionNotificationUtils.apply {
            val builder = createBaseFixedNotification(
                notificationInfo.title,
                notificationInfo.subtitle,
                notificationInfo.content,
                R.drawable.ic_baseline_vertical_align_top,
                contentIntent = activity,
                fullScreenIntent = activity,
            )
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
            builder.setChannelId(fixed.channel)
            sendNotification(builder, notificationInfo.statusBarNotification.id)
        }
    }
}