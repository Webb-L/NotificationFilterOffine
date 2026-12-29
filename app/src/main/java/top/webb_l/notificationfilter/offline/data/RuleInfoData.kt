package top.webb_l.notificationfilter.offline.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.data.export_and_import.ExportImportRuleData
import top.webb_l.notificationfilter.offline.data.export_and_import.FilterRuleData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleActionSettingsData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleTestNotificationData
import top.webb_l.notificationfilter.offline.model.rules.RuleEventModel
import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.model.rules.RuleOtherConfigModel
import top.webb_l.notificationfilter.offline.model.rules.RuleOutputModel
import top.webb_l.notificationfilter.offline.model.rules.RuleRangeModel
import top.webb_l.notificationfilter.offline.model.rules.RuleTestNotificationModel
import top.webb_l.notificationfilter.offline.model.rules.actions.RuleActionSettingsModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleBarrageActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleBroadcastActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleClickButtonActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleClickNotificationActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleCopyActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleEasyShareActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleFixedActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleOpenAppActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleOpenWidgetActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RulePopupActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleRemoveActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleRingtoneActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleSaveActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleShareActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleShareToAppActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleStartShortcutActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleTipActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleToastActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleVibrationActionConfigModel

/**
 * 简单的规则信息。
 */
data class RuleSimpleInfo(
    val simple: RuleSimple,
    val actions: Collection<Short>
) {
    data class RuleSimple(
        val rUid: String,
        @ColumnInfo(name = "ruleName")
        val name: String,
        @ColumnInfo(name = "ruleDescription")
        val description: String,
        @ColumnInfo(name = "isUse")
        val isUse: Boolean,
        @ColumnInfo(name = "isFixed")
        val isFixed: Boolean,
        @ColumnInfo(name = "isLocking")
        val isLock: Boolean
    ) {
        suspend fun toRuleSimpleInfo() = RuleSimpleInfo(
            this,
            RuleEventData.localEvents(ruleDataBaseDao.ruleEventDao.queryRUidByEvent(rUid))
        )
    }
}

/**
 * 详细的规则信息
 */
data class RuleDetailedInfo(
    val detailed: RuleDetailed,
    val ranges: Collection<Short>,
    val events: Collection<Short>
) {
    data class RuleDetailed(
        val id: Long,
        val uuid: String,
        val rUid: String,
        val versionCode: Int,
        val price: Short,
        @ColumnInfo(name = "ruleName")
        val name: String,
        @ColumnInfo(name = "ruleDescription")
        val description: String,

        @ColumnInfo(name = "ruleChannelType")
        val channelType: Int,
        @ColumnInfo(name = "ruleChannel")
        val channel: String = "",

        @ColumnInfo(name = "ruleMatchType")
        val matchType: Int,

        @ColumnInfo(name = "ruleNotificationType")
        val notificationType: Int,
        @ColumnInfo(name = "ruleNotification")
        val notification: String = "",

        @ColumnInfo(name = "ruleTitleType")
        val titleType: Int,
        @ColumnInfo(name = "ruleTitle")
        val title: String = "",

        @ColumnInfo(name = "ruleSubTitleType")
        val subtitleType: Int,
        @ColumnInfo(name = "ruleSubTitle")
        val subtitle: String = "",

        @ColumnInfo(name = "ruleContentType")
        val contentType: Int,
        @ColumnInfo(name = "ruleContent")
        val content: String = "",

        @ColumnInfo(name = "ruleButtonType")
        val buttonType: Int,
        @ColumnInfo(name = "ruleButton")
        val button: String = "",

        val isUse: Boolean,
        val isFixed: Boolean,
        @ColumnInfo(name = "isLocking")
        val isLock: Boolean,
        var isUpload: Boolean,
        val isAutoUpgrade: Boolean,
    ) {
        suspend fun toRuleDetailedInfo() = RuleDetailedInfo(
            this,
            ruleDataBaseDao.ruleRangeDao.queryRUidByRangeList(rUid),
            RuleEventData.localEvents(ruleDataBaseDao.ruleEventDao.queryRUidByEvent(rUid)),
        )
    }

    /**
     * 输出模式
     */
    fun ruleMode(index: Int): String {
        if (index >= RuleRangeData.modes.size) {
            return ""
        }
        return RuleRangeData.modes[index]
    }

    companion object {
        fun createNull() = RuleDetailedInfo(
            RuleDetailed(
                id = 0,
                uuid = "",
                rUid = "",
                versionCode = 0,
                price = 0,
                name = "",
                description = "",
                channelType = 0,
                channel = "",
                matchType = 0,
                notificationType = 0,
                notification = "",
                titleType = 0,
                title = "",
                subtitleType = 0,
                subtitle = "",
                contentType = 0,
                content = "",
                buttonType = 0,
                button = "",
                isUse = true,
                isFixed = false,
                isLock = false,
                isUpload = false,
                isAutoUpgrade = false,
            ),
            listOf(),
            listOf()
        )
    }
}

@Entity(tableName = "ruleInfo")
data class RuleInfoData(
    val rule: RuleModel,
    var ranges: List<RuleRangeModel>,
    var event: List<RuleEventModel>,
    val output: RuleOutputModel,
    var remove: RuleRemoveActionConfigModel?,
    var share: RuleShareActionConfigModel?,
    var click: RuleClickNotificationActionConfigModel?,
    var fixed: RuleFixedActionConfigModel?,
    var tip: RuleTipActionConfigModel?,
    var copy: RuleCopyActionConfigModel?,
    var button: RuleClickButtonActionConfigModel?,
    var page: RuleOpenAppActionConfigModel?,
    var broadcast: RuleBroadcastActionConfigModel?,
    var barrage: RuleBarrageActionConfigModel?,
    var ringtone: RuleRingtoneActionConfigModel?,
    var vibration: RuleVibrationActionConfigModel?,
    var app: RuleShareToAppActionConfigModel?,
    var popup: RulePopupActionConfigModel?,
    var easy: RuleEasyShareActionConfigModel?,
    var shortcut: RuleStartShortcutActionConfigModel?,
    var save: RuleSaveActionConfigModel?,
    var toast: RuleToastActionConfigModel?,
    var openWidget: RuleOpenWidgetActionConfigModel?,
    val testNotification: List<RuleTestNotificationModel>,
    val actionSettings: List<RuleActionSettingsModel>,
    val config: RuleOtherConfigModel,
) {
    /**
     * 输出模式
     */
    fun ruleMode(index: Int): String {
        if (index >= RuleRangeData.modes.size) {
            return ""
        }
        return RuleRangeData.modes[index]
    }

    /**
     * toExportImportRuleData
     * @return ExportImportRuleData
     */
    suspend fun toExportImportRuleData(): ExportImportRuleData =
        ExportImportRuleData(
            rule = RuleData(
                rUid = rule.rUid,
                uuid = rule.uuid,
                versionCode = rule.versionCode,
                price = rule.price,
                ruleName = rule.ruleName,
                ruleDescription = rule.ruleDescription,
                ruleChannelType = rule.ruleChannelType,
                ruleChannel = rule.ruleChannel,
                ruleMatchType = rule.ruleMatchType,
                ruleNotificationType = rule.ruleNotificationType,
                ruleNotification = rule.ruleNotification,
                ruleTitleType = rule.ruleTitleType,
                ruleTitle = rule.ruleTitle,
                ruleSubTitleType = rule.ruleSubTitleType,
                ruleSubTitle = rule.ruleSubTitle,
                ruleContentType = rule.ruleContentType,
                ruleContent = rule.ruleContent,
                ruleButtonType = rule.ruleButtonType,
                ruleButton = rule.ruleButton,
                delayRun = rule.delayRun,
                isFixed = rule.isFixed,
                isUse = rule.isUse,
                runRandomCount = rule.runRandomCount,
                runRandomCountFail = rule.runRandomCountFail,
                runDateRanges = rule.runDateRanges,
                runTimeRanges = rule.runTimeRanges,
            ),
            range = mutableListOf<Short>().apply {
                for (rangeModel in ranges) {
                    add(rangeModel.range)
                }
            },
            event = mutableListOf<Short>().apply {
                for (eventModel in event) {
                    add(eventModel.event)
                }
            },
            output = RuleOutputData(
                titleVariable = output.titleVariable,
                subtitleVariable = output.subtitleVariable,
                contentVariable = output.contentVariable,
            ),
            remove = remove?.toData(),
            share = share?.toData(),
            click = click?.toData(),
            fixed = fixed?.toData(),
            tip = tip?.toData(),
            copy = copy?.toData(),
            button = button?.toData(),
            page = page?.toData(),
            broadcast = broadcast?.toData(),
            barrage = barrage?.toData(),
            ringtone = ringtone?.toData(),
            vibration = vibration?.toData(),
            app = app?.toData(),
            popup = popup?.toData(),
            easy = easy?.toData(),
            shortcut = shortcut?.toData(),
            save = save?.toData(),
            toast = toast?.toData(),
            openWidget = openWidget?.toData(),
            testNotificationList = mutableListOf<RuleTestNotificationData>().apply {
                for (testNotificationModel in testNotification) {
                    try {
                        add(
                            RuleTestNotificationData(
                                title = testNotificationModel.title,
                                subtitle = testNotificationModel.subtitle,
                                content = testNotificationModel.content,
                                channel = testNotificationModel.channel,
                                buttonGroup = testNotificationModel.buttons,
                                packageData = packageDataBaseDao.packageDao.findIdByNotification(
                                    testNotificationModel.packageId
                                ).toPackageData()
                            )
                        )
                    } catch (_: Exception) {
                    }
                }
            },
            actionSettings = mutableListOf<RuleActionSettingsData>().apply {
                for (actionSetting in actionSettings) {
                    add(
                        RuleActionSettingsData(
                            event = actionSetting.event,
                            delay = actionSetting.delay,
                            runRandomCount = actionSetting.runRandomCount,
                            runRandomCountFail = actionSetting.runRandomCountFail,
                            failedExec = actionSetting.isFailedExec,
                            runDateRanges = actionSetting.runDateRanges,
                            runTimeRanges = actionSetting.runTimeRanges,
                            screenType = actionSetting.screenType.split(", ").map { it.toInt() }
                        )
                    )
                }
            },
            config = config.config
        )

    /**
     * toFilterRuleData
     * @return FilterRuleData
     */
    fun toFilterRuleData(): FilterRuleData =
        FilterRuleData(
            rule = rule,
            range = mutableListOf<Short>().apply {
                for (rangeModel in ranges) {
                    add(rangeModel.range)
                }
            },
            event = mutableListOf<Short>().apply {
                for (eventModel in event) {
                    add(eventModel.event)
                }
            },
            output = RuleOutputData(
                titleVariable = output.titleVariable,
                subtitleVariable = output.subtitleVariable,
                contentVariable = output.contentVariable,
            ),
            remove = remove?.toData(),
            share = share?.toData(),
            click = click?.toData(),
            fixed = fixed?.toData(),
            tip = tip?.toData(),
            copy = copy?.toData(),
            button = button?.toData(),
            page = page?.toData(),
            broadcast = broadcast?.toData(),
            barrage = barrage?.toData(),
            ringtone = ringtone?.toData(),
            vibration = vibration?.toData(),
            app = app?.toData(),
            popup = popup?.toData(),
            easy = easy?.toData(),
            shortcut = shortcut?.toData(),
            save = save?.toData(),
            toast = toast?.toData(),
            openWidget = openWidget?.toData(),
            actionSettings = actionSettings,
            config = config.config
        ).apply {

        }
}
