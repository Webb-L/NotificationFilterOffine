package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.Context
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.RepeatNotification
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.FilterRuleData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleRemoveData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.utils.RuleMatchUtils


class RuleRemoveActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val repeatNotifications = mutableMapOf<RepeatNotification, Long>()

    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared
    private val mainScope = MainScope()

    suspend fun runAction(
        ruleData: FilterRuleData,
        notificationId: Long,
        service: FilterNotificationListenerService,
        notificationInfo: SimpleStatusBarNotification,
        sbn: StatusBarNotification
    ) {
        val remove = ruleData.remove ?: RuleRemoveData()
        try {
            var isRemove = !remove.repeat
            if (remove.repeat) {
                val repeatNotification = RepeatNotification(
                    ruleData.rule.rUid,
                    RuleMatchUtils.resultMatchData(
                        ruleData,
                        notificationInfo.title,
                        notificationInfo.subtitle,
                        notificationInfo.content,
                        listOf()
                    )
                )
                // 判断是否存在
                val containsKey = repeatNotifications.containsKey(repeatNotification)
                // 不存在就添加数据。
                if (!containsKey)
                    repeatNotifications[repeatNotification] = System.currentTimeMillis()
                // 判断时间是否合理。
                if (containsKey) {
                    val time = repeatNotifications[repeatNotification] ?: 0L
                    if (System.currentTimeMillis() <= time + (((remove.repeatHour * 3600) + (remove.repeatMinute * 60)) * 1000L))
                        isRemove = true
                    else {
                        if (repeatNotifications.containsKey(repeatNotification))
                            isRemove = true
                        repeatNotifications.remove(repeatNotification)
                    }
                }
            }
            if (isRemove) {
                delay(((remove.hour * 3600) + (remove.minute * 60) + remove.second) * 1000L)
                if (sbn.isOngoing && remove.fixed) {
                    service.snoozeNotification(sbn.key, 31536000000)
                } else {
                    service.cancelNotification(sbn.key)
                }
            }

            // 移除之前的通知
            if (remove.before) {
                for (activeNotification in service.activeNotifications) {
                    val key = sbn.key.split("|")
                    if (activeNotification.key.contains("${key[0]}|${key[1]}|")) {
                        service.cancelNotification(activeNotification.key)
                    }
                }
            }
        } catch (e: Exception) {
            saveErrorMessage(
                ruleData.rule.rUid,
                notificationId,
                RuleErrorTypeData.DANGER,
                e.toString()
            )
        }
    }

    suspend fun testAction(
        remove: RuleRemoveData,
        service: FilterNotificationListenerService.Companion,
        isOngoing: Boolean,
        notificationKey: String
    ) {
        delay(((remove.hour * 3600) + (remove.minute * 60) + remove.second) * 1000L)
        if (isOngoing) {
            service.snoozeNotification(notificationKey, 31536000000)
        } else {
            service.cancelNotification(notificationKey)
        }

        // 移除之前的通知
        if (remove.before) {
            for (activeNotification in service.activeNotifications ?: emptyArray()) {
                val key = notificationKey.split("|")
                if (activeNotification.key.contains("${key[0]}|${key[1]}|")) {
                    service.cancelNotification(activeNotification.key)
                }
            }
        }
    }
}
