package top.webb_l.notificationfilter.offline.data.export_and_import

import top.webb_l.notificationfilter.offline.extensions.toSaveString
import top.webb_l.notificationfilter.offline.model.rules.actions.RuleActionSettingsModel

data class RuleActionSettingsData(
    val event: Short,
    val delay: Int,
    val runRandomCount: Int,
    val runRandomCountFail: Int,
    val failedExec: Boolean,
    val runDateRanges: String,
    val runTimeRanges: String,
    val screenType: List<Int>
) {
    fun toModel(rUid: String) = RuleActionSettingsModel(
        rUid = rUid,
        event = event,
        delay = delay,
        runRandomCount = runRandomCount,
        runCount = runRandomCount,
        runRandomCountFail = runRandomCountFail,
        runCountFail = RuleActionSettingsModel.buildFailCount(
            runRandomCountFail,
            runRandomCount
        ),
        isFailedExec = failedExec,
        runDateRanges = runDateRanges,
        runTimeRanges = runTimeRanges,
        screenType = screenType.toList().toSaveString()
    )
}
