package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.Context
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleVibrationData

class RuleVibrationActionUtils(private val context: Context) : RuleSaveErrorUtils {
    suspend fun runAction(
        rUid: String,
        notificationId: Long,
        vibration: RuleVibrationData
    ) {
        try {
            MyApplication.vibratorUtils.cancel()
            val group = mutableListOf<Long>()
            vibration.times.split(" ").forEach { time ->
                if (time.isNotEmpty() && Regex("\\d+").matches(time)) {
                    group.add(Regex("\\d+").matchEntire(time)?.value?.toLong() ?: 0)
                }
            }
            if (group.isNotEmpty()) {
                val groupTemp = mutableListOf<Long>()
                groupTemp.addAll(group)
                repeat(vibration.count - 1) {
                    group.addAll(groupTemp)
                }
                groupTemp.clear()
                MyApplication.vibratorUtils.setVibrate(group.toLongArray())
                group.clear()
            }
        } catch (e: Exception) {
            saveErrorMessage(rUid, notificationId, RuleErrorTypeData.DANGER, e.toString())
        }
    }

    suspend fun testAction(
        vibration: RuleVibrationData
    ) {
        try {
            MyApplication.vibratorUtils.cancel()
            val group = mutableListOf<Long>()
            vibration.times.split(" ").forEach { time ->
                if (time.isNotEmpty() && Regex("\\d+").matches(time)) {
                    group.add(Regex("\\d+").matchEntire(time)?.value?.toLong() ?: 0)
                }
            }
            if (group.isNotEmpty()) {
                val groupTemp = mutableListOf<Long>()
                groupTemp.addAll(group)
                repeat(vibration.count - 1) {
                    group.addAll(groupTemp)
                }
                groupTemp.clear()
                MyApplication.vibratorUtils.setVibrate(group.toLongArray())
                group.clear()
            }
        } catch (_: Exception) {
        }
    }
}