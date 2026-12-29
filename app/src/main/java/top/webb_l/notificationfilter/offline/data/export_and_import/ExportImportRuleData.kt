package top.webb_l.notificationfilter.offline.data.export_and_import

import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleInfoData
import top.webb_l.notificationfilter.offline.model.rules.RuleEventModel
import top.webb_l.notificationfilter.offline.model.rules.RuleOtherConfigModel
import top.webb_l.notificationfilter.offline.model.rules.RuleRangeModel
import top.webb_l.notificationfilter.offline.model.rules.RuleTestNotificationModel
import top.webb_l.notificationfilter.offline.model.rules.actions.RuleActionSettingsModel

data class ExportImportRuleData(
    val rule: RuleData,
    val range: List<Short>,
    val event: List<Short>,
    val output: RuleOutputData,
    val remove: RuleRemoveData?,
    var share: RuleShareData?,
    val click: RuleClickData?,
    var fixed: RuleFixedData?,
    var tip: RuleTipData?,
    var copy: RuleCopyData?,
    val button: RuleButtonData?,
    val page: RulePageData?,
    val broadcast: RuleBroadcastData?,
    val barrage: RuleBarrageData?,
    val ringtone: RuleRingtoneData?,
    val vibration: RuleVibrationData?,
    val app: RuleAppData?,
    val popup: RulePopupData?,
    val easy: RuleEasyData?,
    val shortcut: RuleShortcutData?,
    val save: RuleSaveData?,
    val toast: RuleToastData?,
    val openWidget: RuleOpenWidgetData?,
    val testNotificationList: List<RuleTestNotificationData>,
    val actionSettings: List<RuleActionSettingsData>,
    val config: String,
) {
    var packageIds: List<Int> = listOf()
    var packageGroupIds: List<Long> = listOf()

    /**
     * ExportImportRuleData To RuleInfoData
     * @return RuleInfoData
     */
    suspend fun toRuleInfoData(): RuleInfoData {
        return RuleInfoData(
            rule.toModel(),
            RuleRangeModel.toModels(rule.rUid, range),
            RuleEventModel.toModels(rule.rUid, RuleEventData.localEvents(event)),
            output.toModel(rule.rUid),
            remove?.toModel(rule.rUid),
            share?.toModel(rule.rUid),
            click?.toModel(rule.rUid),
            fixed?.toModel(rule.rUid),
            tip?.toModel(rule.rUid),
            copy?.toModel(rule.rUid),
            button?.toModel(rule.rUid),
            page?.toModel(rule.rUid),
            broadcast?.toModel(rule.rUid),
            barrage?.toModel(rule.rUid),
            ringtone?.toModel(rule.rUid),
            vibration?.toModel(rule.rUid),
            app?.toModel(rule.rUid),
            popup?.toModel(rule.rUid),
            easy?.toModel(rule.rUid),
            shortcut?.toModel(rule.rUid),
            save?.toModel(rule.rUid),
            toast?.toModel(rule.rUid),
            openWidget?.toModel(rule.rUid),
            RuleTestNotificationModel.toModels(rule.rUid, testNotificationList),
            RuleActionSettingsModel.toModels(rule.rUid, actionSettings.filter { it.event in RuleEventData.eventList }),
            RuleOtherConfigModel.toModel(rule.rUid, config),
        )
    }
}