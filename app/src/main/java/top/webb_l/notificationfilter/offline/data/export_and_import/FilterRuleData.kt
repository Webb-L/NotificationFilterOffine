package top.webb_l.notificationfilter.offline.data.export_and_import

import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.model.rules.actions.RuleActionSettingsModel

data class FilterRuleData(
    val rule: RuleModel,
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
    val actionSettings: List<RuleActionSettingsModel>,
    val config: String,
)