package top.webb_l.notificationfilter.offline.data

import top.webb_l.notificationfilter.offline.data.export_and_import.RuleBarrageData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification

/**
 * 用于保存锁屏时的弹幕通知数据
 */
data class TempBarrage(
    val rUid: String,
    val barrage: RuleBarrageData,
    val output: RuleOutputData,
    val notificationId: Long,
    val packageName: String,
    val notificationInfo: SimpleStatusBarNotification,
)
