package top.webb_l.notificationfilter.offline.data.export_and_import

import top.webb_l.notificationfilter.offline.data.RuleRangeData
import top.webb_l.notificationfilter.offline.model.rules.RuleModel

data class RuleData(
    val rUid: String,
    val uuid: String,
    var versionCode: Int = 0,
    var price: Short = 0,
    var ruleName: String,
    var ruleDescription: String,
    var ruleChannelType: Int,
    var ruleChannel: String,
    var ruleMatchType: Int,
    var ruleNotificationType: Int,
    var ruleNotification: String,
    var ruleTitleType: Int,
    var ruleTitle: String,
    var ruleSubTitleType: Int,
    var ruleSubTitle: String,
    var ruleContentType: Int,
    var ruleContent: String,
    var ruleButtonType: Int,
    var ruleButton: String,
    var isFixed: Boolean,
    var isUse: Boolean,
    val delayRun: Int = 0,
    val runRandomCount: Int,
    val runRandomCountFail: Int,
    val runDateRanges: String,
    val runTimeRanges: String,
) {
    /**
     * RuleData to RuleModel
     * @return RuleModel
     */
    fun toModel(): RuleModel = RuleModel(
        rUid = rUid,
        uuid = uuid,
        versionCode = versionCode,
        ruleName = ruleName,
        ruleDescription = ruleDescription,
        ruleChannelType = ruleChannelType,
        ruleChannel = try {
            ruleChannel.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        ruleMatchType = ruleMatchType,
        ruleNotificationType = ruleNotificationType,
        ruleNotification = try {
            ruleNotification.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        ruleTitleType = ruleTitleType,
        ruleTitle = try {
            ruleTitle.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        ruleSubTitleType = ruleSubTitleType,
        ruleSubTitle = try {
            ruleSubTitle.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        ruleContentType = ruleContentType,
        ruleContent = try {
            ruleContent.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        ruleButtonType = ruleButtonType,
        ruleButton = try {
            ruleButton.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        delayRun = delayRun,
        runRandomCount = runRandomCount,
        runRandomCountFail = runRandomCountFail,
        runDateRanges = try {
            runDateRanges.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        runTimeRanges = try {
            runTimeRanges.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
    )

    /**
     * 输出模式
     */
    fun ruleMode(index: Int): String {
        if (index >= RuleRangeData.modes.size) {
            return ""
        }
        return RuleRangeData.modes[index]
    }
}
