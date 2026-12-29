package top.webb_l.notificationfilter.offline.model.rules.actions

import android.content.res.Configuration
import android.util.Log
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.myContext
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleActionSettingsData
import top.webb_l.notificationfilter.offline.extensions.toSaveString
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleActionSettingViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.ActionSettingsViewModel

@Entity(tableName = "ruleActionSettings")
data class RuleActionSettingsModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // event
    @Expose
    @ColumnInfo(name = "event", typeAffinity = ColumnInfo.INTEGER)
    val event: Short,
    // 延迟运行
    @Expose
    @ColumnInfo(name = "delay", typeAffinity = ColumnInfo.INTEGER)
    var delay: Int,
    // 随机执行次数
    @Expose
    @ColumnInfo(name = "runRandomCount", typeAffinity = ColumnInfo.INTEGER)
    var runRandomCount: Int = 0,
    // 当前随机执行次数
    @Expose
    @ColumnInfo(name = "runCount", typeAffinity = ColumnInfo.INTEGER)
    var runCount: Int = 0,
    // 随机执行错误次数
    @Expose
    @ColumnInfo(name = "runRandomCountFail", typeAffinity = ColumnInfo.INTEGER)
    var runRandomCountFail: Int = 0,
    // 当前随机执行次数
    @Expose
    @ColumnInfo(name = "runCountFail", typeAffinity = ColumnInfo.TEXT)
    var runCountFail: String = "",
    // 失败后再执行。
    @Expose
    @ColumnInfo(name = "isFailedExec", typeAffinity = ColumnInfo.INTEGER)
    var isFailedExec: Boolean = false,
    // 允许执行日期段
    @Expose
    @ColumnInfo(name = "runDateRanges", typeAffinity = ColumnInfo.TEXT)
    var runDateRanges: String = "0, 1, 2, 3, 4, 5, 6",
    // 允许执行时间段
    @Expose
    @ColumnInfo(name = "runTimeRanges", typeAffinity = ColumnInfo.TEXT)
    var runTimeRanges: String = "",
    // 屏幕方向
    @ColumnInfo(name = "screenType", typeAffinity = ColumnInfo.TEXT)
    var screenType: String = "0, 1, 2, 3, 4",
) {
    fun toViewModel() = RuleActionSettingViewModel(event).apply {
        updateDelayExec(delay.toFloat())

        screenType.clear()
        screenType.addAll(this@RuleActionSettingsModel.screenType.split(", ").map { it.toInt() })

        updateExecCount(runRandomCount.toFloat())
        updateExecFailureCount(runRandomCountFail.toFloat())
        updateExecFailureExecNext(isFailedExec)
        execDate.clear()
        execDate.addAll(runDateRanges.split(", ").map { it.toInt() })
        updateExecTimes(runTimeRanges)
    }


    /**
     * 检查屏幕状态。
     * @return Boolean
     */
    fun checkScreenType(): Boolean {
        val screenMode = screenType
            .split(", ")
            .map { it.toInt() }

        var isUseScreenOrientation = false
        if (screenMode.contains(3) || screenMode.contains(4)) {
            isUseScreenOrientation = true
        }

        val nowScreenType = mutableListOf<Int>().apply {
            // 息屏状态
            if (MyApplication.blackStatus) add(0)
            // 锁屏状态
            if (MyApplication.lockStatus) add(1)
            // 解锁状态
            if (MyApplication.unlockStatus) add(2)
        }

        val screenStatus = screenMode.any { nowScreenType.contains(it) }
        // 没有使用横\竖屏
        if (screenStatus && !isUseScreenOrientation) return true

        if (screenStatus && isUseScreenOrientation && myContext.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            return true
        }
        return screenStatus && isUseScreenOrientation && myContext.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    }

    companion object {
        fun toModuleList(rUid: String, list: List<ActionSettingsViewModel>) =
            mutableListOf<RuleActionSettingsModel>().apply {
                for (actionSettingsViewModel in list) {
                    add(
                        RuleActionSettingsModel(
                            rUid = rUid,
                            event = actionSettingsViewModel.actionValue,
                            delay = actionSettingsViewModel.delay.value.toInt(),
                            runRandomCount = actionSettingsViewModel.runRandomCount.value.toInt(),
                            runCount = actionSettingsViewModel.runRandomCount.value.toInt(),
                            runRandomCountFail = actionSettingsViewModel.runRandomCountFail.value.toInt(),
                            runCountFail = buildFailCount(
                                actionSettingsViewModel.runRandomCountFail.value.toInt(),
                                actionSettingsViewModel.runRandomCount.value.toInt()
                            ),
                            isFailedExec = actionSettingsViewModel.isFailedExec.value,
                            runDateRanges = actionSettingsViewModel.runDateRanges,
                            runTimeRanges = actionSettingsViewModel.runTimeRanges,
                            screenType = actionSettingsViewModel.screenType.toList().toSaveString()
                        )
                    )
                }
            }

        fun buildFailCount(runRandomCountFail: Int, runRandomCount: Int): String {
            val runCountFail = mutableSetOf<Int>()
            repeat(runRandomCountFail) {
                runCountFail.add((0..runRandomCount).random())
            }
            val runCountFailString = runCountFail.toString()
            return runCountFailString.substring(
                1,
                runCountFailString.length - 1
            )
        }

        /**
         * List<RuleActionSettingsData> To MutableList<RuleActionSettingsModel>
         * @param rUid String
         * @param actionSettings List<RuleActionSettingsData>
         * @return MutableList<RuleActionSettingsModel>
         */
        fun toModels(
            rUid: String,
            actionSettings: List<RuleActionSettingsData>
        ): MutableList<RuleActionSettingsModel> =
            mutableListOf<RuleActionSettingsModel>().apply {
                for (actionSetting in actionSettings) {
                    Log.e("TAG", "toModels: $actionSetting")
                    add(
                        RuleActionSettingsModel(
                            rUid = rUid,
                            event = actionSetting.event,
                            delay = actionSetting.delay,
                            runRandomCount = actionSetting.runRandomCount,
                            runCount = actionSetting.runRandomCount,
                            runRandomCountFail = actionSetting.runRandomCountFail,
                            runCountFail = buildFailCount(
                                actionSetting.runRandomCountFail,
                                actionSetting.runRandomCount
                            ),
                            runDateRanges = try {
                                actionSetting.runDateRanges.ifEmpty { "" }
                            } catch (_: Exception) {
                                ""
                            },
                            runTimeRanges = try {
                                actionSetting.runTimeRanges.ifEmpty { "" }
                            } catch (_: Exception) {
                                ""
                            },
                            screenType = try {
                                actionSetting.screenType.toList().toSaveString()
                            } catch (e: Exception) {
                                "0, 1, 2, 3, 4"
                            }
                        )
                    )
                }
            }
    }
}
