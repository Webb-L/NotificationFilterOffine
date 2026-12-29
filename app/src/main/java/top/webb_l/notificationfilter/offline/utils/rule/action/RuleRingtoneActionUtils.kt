package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.Context
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleRingtoneData
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService

class RuleRingtoneActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared

    suspend fun runAction(
        rUid: String,
        notificationId: Long,
        ringtone: RuleRingtoneData
    ) {
        try {
            FilterNotificationListenerService.playRingtoneBinder.setDataSource(ringtone)
        } catch (e: Exception) {
            saveErrorMessage(rUid, notificationId, RuleErrorTypeData.DANGER, e.toString())
        }
    }

    suspend fun testAction(
        ringtone: RuleRingtoneData
    ) {
        FilterNotificationListenerService.playRingtoneBinder.setDataSource(ringtone)
    }
}