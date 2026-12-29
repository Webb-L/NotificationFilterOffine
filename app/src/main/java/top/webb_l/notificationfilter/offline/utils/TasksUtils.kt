package top.webb_l.notificationfilter.offline.utils

import android.annotation.SuppressLint
import android.text.TextUtils
import kotlinx.coroutines.delay
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.taskDataBaseDao
import top.webb_l.notificationfilter.offline.model.tasks.TaskModel
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import java.text.SimpleDateFormat
import java.time.LocalDateTime

object TasksUtils {
    /**
     * 执行解除规则任务。
     * @param tasks List<TaskModel>
     */
    @SuppressLint("SimpleDateFormat")
    suspend fun execUnUseRule(tasks: List<TaskModel>) {
        for (task in tasks) {
            if (checkDateTime(task)) {
                ruleDataBaseDao.ruleDao.updateUseState(task.rUIds, true)
            }
        }
    }

    /**
     * 执行添加规则任务。
     * @param tasks List<TaskModel>
     */
    @SuppressLint("SimpleDateFormat")
    suspend fun execAddRule(tasks: List<TaskModel>) {
        for (task in tasks) {
            val packageGroupModel =
                packageDataBaseDao.packageGroupDao.queryPackageGroupById(task.packageGroupId)
            if (packageGroupModel.getRuIds().contains(task.rUIds)) continue
            if (checkDateTime(task)) {
                packageGroupModel.addRule(task.rUIds)
                packageDataBaseDao.packageGroupDao.update(packageGroupModel)
            }
        }
    }

    /**
     * 检测日期和时间
     * @param task TaskModel
     * @return Boolean
     */
    @SuppressLint("SimpleDateFormat")
    private suspend fun checkDateTime(task: TaskModel): Boolean {
        var isLiftRule = false

        // 检测执行日期
        if (task.runDateRanges.isNotEmpty()) {
            if (
                !task.runDateRanges.split(", ")
                    .map { it.toInt() }
                    .contains(LocalDateTime.now().dayOfWeek.value - 1)
            ) return isLiftRule
        }

        // 判断规则是否存在执行时间段，如果有就判断是否在这个时间段。
        val runTimeRanges = task.runTimeRanges
        if (runTimeRanges.isNotEmpty()) {
            val timeRegex =
                Regex("(20|21|22|23|[0-1]\\d):([0-5]\\d)-(20|21|22|23|[0-1]\\d):([0-5]\\d)")
            for (matchResult in timeRegex.findAll(runTimeRanges)) {
                val runTimeRange = matchResult.value
                if (TextUtils.isEmpty(runTimeRange)) continue
                val time = runTimeRange.split("-")
                val startTime =
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                        .parse("1970-01-01 ${time[0]}:00")?.time
                        ?: 0

                val endTime =
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                        .parse("1970-01-01 ${time[1]}:00")?.time ?: 0

                val now = LocalDateTime.now()
                val nowTime =
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                        .parse("1970-01-01 ${now.hour}:${now.minute}:00")?.time ?: 0

                if (startTime <= nowTime && nowTime <= endTime) {
                    isLiftRule = true
                    break
                }

            }
        }

        delay(task.delay * 1_000L)
        return isLiftRule
    }

    suspend fun exec(task: TaskModel) {
        // Older versions stored automatic update tasks at indices 6 and 7.
        if (task.operate !in 0..5) return
        var isExec = checkDateTime(task)

        task.runCount--
        if (task.runCount <= 0) {
            task.runCount = task.count
            isExec = true
        }
        taskDataBaseDao.taskDao.update(task)

        if (isExec) {
            when (task.operate) {
                1 -> ruleDataBaseDao.ruleDao.updateUseState(task.rUIds, false)
                2 -> ruleDataBaseDao.ruleDao.updateFixedState(task.rUIds, true)
                3 -> ruleDataBaseDao.ruleDao.updateFixedState(task.rUIds, false)
                4 -> ruleDataBaseDao.ruleDao.updateLockState(task.rUIds, true)
                5 -> ruleDataBaseDao.ruleDao.updateLockState(task.rUIds, false)
            }
        }
    }

    /**
     * 执行播报通知模式
     * @param tasks List<TaskModel>
     */
    suspend fun execBroadcastMode(tasks: List<TaskModel>) {
        for (task in tasks) {
            if (checkDateTime(task)) {
                FilterNotificationListenerService.setRuleBroadcastMode(
                    when (task.operate) {
                        0 -> true
                        else -> false
                    }
                )
            }
        }
    }
}