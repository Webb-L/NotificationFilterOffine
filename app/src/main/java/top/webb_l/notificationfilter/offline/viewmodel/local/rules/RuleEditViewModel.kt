package top.webb_l.notificationfilter.offline.viewmodel.local.rules

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleInfoData
import top.webb_l.notificationfilter.offline.data.RuleRangeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleActionSettingsData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleAppData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleBarrageData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleBroadcastData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleButtonData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleClickData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleCopyData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleEasyData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleFixedData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOpenWidgetData
import top.webb_l.notificationfilter.offline.data.export_and_import.RulePageData
import top.webb_l.notificationfilter.offline.data.export_and_import.RulePopupData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleRemoveData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleRingtoneData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleSaveData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleShareData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleShortcutData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleTipData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleToastData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleVibrationData
import top.webb_l.notificationfilter.offline.extensions.toSaveString
import top.webb_l.notificationfilter.offline.model.rules.RuleConfig
import top.webb_l.notificationfilter.offline.model.rules.RuleEventModel
import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.model.rules.RuleOtherConfigModel
import top.webb_l.notificationfilter.offline.model.rules.RuleOutputModel
import top.webb_l.notificationfilter.offline.model.rules.RuleRangeModel
import top.webb_l.notificationfilter.offline.model.rules.RuleWithPackageModel
import top.webb_l.notificationfilter.offline.model.rules.actions.RuleActionSettingsModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleBarrageActionConfigModel
import top.webb_l.notificationfilter.offline.repository.local.RuleRepository
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.BarrageFontConfigViewModel
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.GenerateMatchRuleUtils
import java.util.UUID
import kotlin.math.roundToInt

class RuleEditViewModel(private val context: Context) : ViewModel() {
    var oldViewModel: String = ""
    val pageTitle = mutableStateOf("")
    var type = 0
    var isShowPageClose = true

    @SuppressLint("StaticFieldLeak")
    var rUid: String = ""
    var userId: String = MyApplication.uuid
    var info: RuleEditInfoViewModel = RuleEditInfoViewModel()
    var match: RuleEditMatchViewModel = RuleEditMatchViewModel()
    val actions: SnapshotStateList<Short> = mutableStateListOf()
    var ruleSettings: RuleActionSettingViewModel = RuleActionSettingViewModel()
    var variable: RuleEditVariableViewModel = RuleEditVariableViewModel()
    var action = RuleEditActionViewModel()
    val actionSettings = mutableStateListOf<RuleActionSettingViewModel>()
    var otherConfig = RuleConfig()

    data class RuleEditActionViewModel(
        var remove: String = "",
        var share: String = "",
        var click: String = "",
        var fixed: String = "",
        var tip: String = "",
        var copy: String = "",
        var button: String = "",
        var page: String = "",
        var broadcast: String = "",
        var barrage: String = "",
        var ringtone: String = "",
        var vibration: String = "",
        var app: String = "",
        var popup: String = "",
        var easy: String = "",
        var shortcut: String = "",
        var save: String = "",
        var toast: String = "",
        var openWidget: String = "",
    )

    fun bind(ruleInfoData: RuleInfoData) {
        rUid = ruleInfoData.rule.rUid
        userId = ruleInfoData.rule.uuid
        with(ruleInfoData.rule) {
            info.updateName(ruleName)
            info.updateDescription(ruleDescription)
            info.updatePrice(price.toFloat())

            match.updateChannelType(ruleChannelType)
            match.updateChannel(ruleChannel)
            match.updateNotificationType(ruleNotificationType)
            match.updateNotification(ruleNotification)

            match.updateMatchExpanded(ruleMatchType == 0 && ruleNotification.isNotEmpty() || ruleMatchType == 1)
            match.updateType(ruleMatchType)
            match.customRange.clear()
            match.customRange.addAll(ruleInfoData.ranges.map { it.range })
            match.updateTitleType(ruleTitleType)
            match.updateTitle(ruleTitle)
            match.updateSubTitleType(ruleSubTitleType)
            match.updateSubTitle(ruleSubTitle)
            match.updateContentType(ruleContentType)
            match.updateContent(ruleContent)
            match.updateButtonType(ruleButtonType)
            match.updateButton(ruleButton)

            ruleSettings.updateDelayExec(delayRun.toFloat())
            ruleSettings.updateExecCount(runRandomCount.toFloat())
            ruleSettings.updateExecFailureCount(runRandomCountFail.toFloat())
            ruleSettings.execDate.clear()
            ruleSettings.execDate.addAll(runDateRanges.split(", ").map { it.toInt() })
            ruleSettings.updateExecTimes(runTimeRanges)
        }

        actions.clear()
        actions.addAll(ruleInfoData.event.map { it.event })

        with(ruleInfoData.output) {
            variable.updateTitle(titleVariable)
            variable.updateSubTitle(subtitleVariable)
            variable.updateContent(contentVariable)
        }

        ruleInfoData.remove?.let {
            action.remove = Gson().toJson(it.toData())
        }
        ruleInfoData.share?.let {
            action.share = Gson().toJson(it.toData())
        }
        ruleInfoData.click?.let {
            action.click = Gson().toJson(it.toData())
        }
        ruleInfoData.fixed?.let {
            action.fixed = Gson().toJson(it.toData())
        }
        ruleInfoData.copy?.let {
            action.copy = Gson().toJson(it.toData())
        }
        ruleInfoData.button?.let {
            action.button = Gson().toJson(it.toData())
        }
        ruleInfoData.page?.let {
            action.page = Gson().toJson(it.toData())
        }
        ruleInfoData.broadcast?.let {
            action.broadcast = Gson().toJson(it.toData())
        }
        ruleInfoData.barrage?.let {
            action.barrage = Gson().toJson(it.toData())
        }
        ruleInfoData.ringtone?.let {
            action.ringtone = Gson().toJson(it.toData())
        }
        ruleInfoData.vibration?.let {
            action.vibration = Gson().toJson(it.toData())
        }
        ruleInfoData.app?.let {
            action.app = Gson().toJson(it.toData())
        }
        ruleInfoData.popup?.let {
            action.popup = Gson().toJson(it.toData())
        }
        ruleInfoData.easy?.let {
            action.easy = Gson().toJson(it.toData())
        }
        ruleInfoData.shortcut?.let {
            action.shortcut = Gson().toJson(it.toData())
        }
        ruleInfoData.save?.let {
            action.save = Gson().toJson(it.toData())
        }
        ruleInfoData.toast?.let {
            action.toast = Gson().toJson(it.toData())
        }
        ruleInfoData.openWidget?.let {
            action.openWidget = Gson().toJson(it.toData())
        }

        actionSettings.clear()
        actionSettings.addAll(ruleInfoData.actionSettings.map { it.toViewModel() })

        otherConfig = Gson().fromJson(ruleInfoData.config.config, RuleConfig::class.java)
    }

    suspend fun saveRule(): String {
        if (info.name.value.isEmpty() || info.description.value.isEmpty())
            return context.getString(R.string.rule_info) + context.getString(R.string.not_null)

        if (actions.contains(RuleEventData.CLICKED_NOTIFICATION_BUTTON) && action.button.isEmpty())
            return context.getString(R.string.auto_clicked_notification_button) + context.getString(
                R.string.not_null
            )

        if (actions.contains(RuleEventData.OPEN_PAGES) && action.page.isEmpty())
            return context.getString(R.string.open_page) + context.getString(R.string.not_null)

        if (actions.contains(RuleEventData.CUSTOM_RINGTONE) && action.ringtone.isEmpty())
            return context.getString(R.string.custom_ringtone) + context.getString(R.string.not_null)

        if (actions.contains(RuleEventData.CUSTOM_VIBRATION) && action.vibration.isEmpty())
            return context.getString(R.string.custom_vibration) + context.getString(R.string.not_null)

        if (actions.contains(RuleEventData.SHARE_TO_APP) && action.app.isEmpty())
            return context.getString(R.string.share_to_app) + context.getString(R.string.not_null)


        if (actions.contains(RuleEventData.EASY_SHARE) && action.easy.isEmpty())
            return context.getString(R.string.easy_sharing) + context.getString(R.string.not_null)

        if (actions.contains(RuleEventData.START_SHORTCUT) && action.shortcut.isEmpty())
            return context.getString(R.string.open_shortcut) + context.getString(R.string.not_null)

        if (actions.contains(RuleEventData.OPEN_WIDGET) && action.openWidget.isEmpty())
            return context.getString(R.string.open_widget_action) + context.getString(R.string.not_null)

        val ruleModel = if (type == 2) {
            ruleDataBaseDao.ruleDao.queryRuleByRUid(rUid)
        } else {
            rUid = UUID.randomUUID().toString()
            RuleModel(
                id = 0,
                rUid = rUid,
                ruleName = "",
                ruleDescription = "",
                uuid = userId,
            )
        }

        ruleModel.apply {
            ruleName = info.name.value
            ruleDescription = info.description.value
            ruleChannelType = match.channelType.value
            ruleChannel = GenerateMatchRuleUtils.generate(
                match.channelType.value,
                match.channel.value,
                match.channelNot.value
            )
            ruleMatchType = match.type.value
            ruleNotificationType = match.notificationType.value
            ruleNotification = GenerateMatchRuleUtils.generate(
                match.notificationType.value,
                match.notification.value,
                match.notificationNot.value
            )
            ruleTitleType = match.titleType.value
            ruleTitle = GenerateMatchRuleUtils.generate(
                match.titleType.value,
                match.title.value,
                match.titleNot.value
            )
            ruleSubTitleType = match.subtitleType.value
            ruleSubTitle = GenerateMatchRuleUtils.generate(
                match.subtitleType.value,
                match.subtitle.value,
                match.subtitleNot.value
            )
            ruleContentType = match.contentType.value
            ruleContent = GenerateMatchRuleUtils.generate(
                match.contentType.value,
                match.content.value,
                match.contentNot.value
            )
            ruleButtonType = match.buttonType.value
            ruleButton = GenerateMatchRuleUtils.generate(
                match.buttonType.value,
                match.button.value,
                match.buttonNot.value
            )
            delayRun = ruleSettings.delayExec.value.toInt()
            runRandomCount = ruleSettings.execCount.value.toInt()
            runCount = ruleSettings.execCount.value.toInt()
            runRandomCountFail = ruleSettings.execFailureCount.value.toInt()
            runCountFail = RuleActionSettingsModel.buildFailCount(
                ruleSettings.execFailureCount.value.toInt(),
                ruleSettings.execCount.value.toInt()
            )
            runDateRanges = ruleSettings.execDate.toList().toSaveString()
            runTimeRanges = ruleSettings.execTimes.value
            price = info.price.value.toInt().toShort()
        }

        if (ruleModel.uuid.isEmpty() || ruleModel.uuid == "null")
            ruleModel.uuid = MyApplication.uuid

        ruleDataBaseDao.ruleWithPackageDao.deleteByRUidAll(ruleModel.rUid)
        if (info.packageIds.value.isNotEmpty() || info.packageGroupIds.value.isNotEmpty()) {
            val packageGroupPackageIds = mutableSetOf<Int>()
            ruleDataBaseDao.ruleWithPackageDao.insert(mutableListOf<RuleWithPackageModel>().apply {
                for (packageGroupId in info.packageGroupIds.value) {
                    val packageIds =
                        packageDataBaseDao.packageGroupWithPackageDao.queryPackageIdsByPackageGroupId(
                            packageGroupId
                        )
                    packageGroupPackageIds.addAll(packageIds)
                    for (packageId in packageIds) {
                        add(
                            RuleWithPackageModel(
                                rUid = ruleModel.rUid,
                                type = info.packageType.value,
                                packageId = packageId,
                                packageGroupId = packageGroupId
                            )
                        )
                    }
                }
            })
            ruleDataBaseDao.ruleWithPackageDao.insert(mutableListOf<RuleWithPackageModel>().apply {
                for (packageId in info.packageIds.value) {
                    if (packageGroupPackageIds.contains(packageId)) continue
                    add(
                        RuleWithPackageModel(
                            rUid = ruleModel.rUid,
                            type = info.packageType.value,
                            packageId = packageId,
                            packageGroupId = 0
                        )
                    )
                }
            })

        } else {
            ruleDataBaseDao.ruleWithPackageDao.insert(
                RuleWithPackageModel(
                    rUid = ruleModel.rUid,
                    type = info.packageType.value,
                    packageId = 0,
                    packageGroupId = 0
                )
            )
        }

        val ruleInfoData = RuleInfoData(
            ruleModel,
            mutableListOf<RuleRangeModel>().apply {
                match.customRange.forEach {
                    add(RuleRangeModel(rUid = ruleModel.rUid, range = it))
                    if (size <= 0) {
                        add(RuleRangeModel(rUid = ruleModel.rUid, range = RuleRangeData.NONE))
                    }
                }
            },
            mutableListOf<RuleEventModel>().apply {
                actions.forEach { event ->
                    add(
                        RuleEventModel(
                            rUid = ruleModel.rUid,
                            event = event
                        )
                    )
                }
                if (size <= 0) {
                    add(
                        RuleEventModel(
                            rUid = ruleModel.rUid,
                            event = RuleEventData.NONE
                        )
                    )
                }
            },
            RuleOutputModel(
                rUid = ruleModel.rUid,
                titleVariable = variable.title.value,
                subtitleVariable = variable.subtitle.value,
                contentVariable = variable.content.value
            ),
            try {
                Gson().fromJson(action.remove, RuleRemoveData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.share, RuleShareData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.click, RuleClickData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.fixed, RuleFixedData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.tip, RuleTipData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.copy, RuleCopyData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.button, RuleButtonData::class.java)
                    .toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.page, RulePageData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.broadcast, RuleBroadcastData::class.java)
                    .toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.barrage, RuleBarrageData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.ringtone, RuleRingtoneData::class.java)
                    .toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.vibration, RuleVibrationData::class.java)
                    .toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.app, RuleAppData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.popup, RulePopupData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.easy, RuleEasyData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.shortcut, RuleShortcutData::class.java)
                    .toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.save, RuleSaveData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.toast, RuleToastData::class.java).toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            try {
                Gson().fromJson(action.openWidget, RuleOpenWidgetData::class.java)
                    .toModel(ruleModel.rUid)
            } catch (_: Exception) {
                null
            },
            mutableListOf(),
            mutableListOf<RuleActionSettingsModel>().apply {
                actionSettings.forEach {
                    add(it.toData().toModel(ruleModel.rUid))
                }
            },
            RuleOtherConfigModel(
                rUid = ruleModel.rUid,
                config = Gson().toJson(otherConfig)
            ),
        )
        Log.e("TAG", "saveRule: $ruleInfoData $type")
        if (type == 2) {
            RuleRepository.updateRule(ruleInfoData)
            return context.getString(R.string.rule_update_success)
        }

        type = 2
        pageTitle.value = context.getString(R.string.update_rule)
        RuleRepository.saveRule(ruleInfoData)
        return context.getString(R.string.rule_create_success)
    }
}

class RuleOpenWidgetActionViewModel : ViewModel() {
    // 显示类型
    private val _displayType: MutableStateFlow<Int> = MutableStateFlow(0)
    val displayType: StateFlow<Int> = _displayType
    fun updateDisplayType(text: Int) {
        _displayType.value = text
    }

    // 位置
    private val _locationType: MutableStateFlow<Int> = MutableStateFlow(5)
    val locationType: StateFlow<Int> = _locationType
    fun updateLocationType(text: Int) {
        _locationType.value = text
    }

    // 透明度
    private val _alpha: MutableStateFlow<Int> = MutableStateFlow(100)
    val alpha: StateFlow<Int> = _alpha
    fun updateAlpha(text: Int) {
        _alpha.value = text
    }

    // 宽度
    private val _width: MutableStateFlow<Int> = MutableStateFlow(300)
    val width: StateFlow<Int> = _width
    fun updateWidth(text: Int) {
        _width.value = text
    }

    // 高度
    private val _height: MutableStateFlow<Int> = MutableStateFlow(300)
    val height: StateFlow<Int> = _height
    fun updateHeight(text: Int) {
        _height.value = text
    }

    // X
    private val _x: MutableStateFlow<Int> = MutableStateFlow(0)
    val x: StateFlow<Int> = _x
    fun updateX(text: Int) {
        _x.value = text
    }

    // Y
    private val _y: MutableStateFlow<Int> = MutableStateFlow(0)
    val y: StateFlow<Int> = _y
    fun updateY(text: Int) {
        _y.value = text
    }

    // 组件id
    var widgetId: Int = 0

    var packageName: String = ""
    var className: String = ""

    fun toJson(): String {
        if (packageName.isEmpty() || className.isEmpty())
            return ""
        return Gson().toJson(toData())
    }

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleOpenWidgetData::class.java)
            updateDisplayType(ruleData.displayType)
            updateLocationType(ruleData.locationType)
            updateAlpha(ruleData.alpha)
            updateWidth(ruleData.width)
            updateHeight(ruleData.height)
            updateX(ruleData.x)
            updateY(ruleData.y)
            widgetId = ruleData.widgetId
            packageName = ruleData.packageName
            className = ruleData.className
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleOpenWidgetData(
        displayType = _displayType.value,
        locationType = _locationType.value,
        alpha = _alpha.value,
        width = _width.value,
        height = _height.value,
        x = _x.value,
        y = _y.value,
        widgetId = widgetId,
        packageName = packageName,
        className = className,
    )
}

class RuleToastActionViewModel : ViewModel() {
    // 标题
    private val _toast: MutableStateFlow<String> = MutableStateFlow("\$t_all \$s_all \$c_all")
    val toast: StateFlow<String> = _toast
    fun updateToast(text: String) {
        _toast.value = text
    }

    fun toJson(): String = Gson().toJson(toData())

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleToastData::class.java)
            updateToast(ruleData.text)
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleToastData(text = _toast.value)
}

class RuleSaveActionViewModel : ViewModel() {
    // 位置
    private val _location: MutableStateFlow<Int> = MutableStateFlow(0)
    val location: StateFlow<Int> = _location
    fun updateLocation(text: Int) {
        _location.value = text
    }

    // 配置
    private val _config: MutableStateFlow<String> = MutableStateFlow("")
    val config: StateFlow<String> = _config
    fun updateConfig(text: String) {
        _config.value = text
    }

    fun toJson(): String = Gson().toJson(toData())

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleSaveData::class.java)
            updateLocation(ruleData.location)
            updateConfig(ruleData.config)
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleSaveData(
        location = _location.value,
        config = _config.value
    )
}

class RuleShortcutActionViewModel : ViewModel() {
    // Label
    private val _label: MutableStateFlow<String> = MutableStateFlow("")
    val label: StateFlow<String> = _label
    fun updateLabel(value: String) {
        _label.value = value
    }

    // Action
    private val _action: MutableStateFlow<String> = MutableStateFlow("")
    val action: StateFlow<String> = _action
    fun updateAction(value: String) {
        _action.value = value
    }

    val categories = mutableSetOf<String>()

    // PackageName
    private val _packageName: MutableStateFlow<String> = MutableStateFlow("")
    val packageName: StateFlow<String> = _packageName
    fun updatePackageName(value: String) {
        _packageName.value = value
    }

    // Activity
    private val _activity: MutableStateFlow<String> = MutableStateFlow("")
    val activity: StateFlow<String> = _activity
    fun updateActivity(value: String) {
        _activity.value = value
    }

    // Data
    private val _uri: MutableStateFlow<String> = MutableStateFlow("")
    val uri: StateFlow<String> = _uri
    fun updateUri(value: String) {
        _uri.value = value
    }

    val flags = mutableSetOf<Int>()

    // type
    private val _type: MutableStateFlow<String> = MutableStateFlow("")
    val type: StateFlow<String> = _type
    fun updateType(value: String) {
        _type.value = value
    }

    // config
    private val _config: MutableStateFlow<String> = MutableStateFlow("")
    val config: StateFlow<String> = _config
    fun updateConfig(value: String) {
        _config.value = value
    }


    fun toJson(): String {
        if (_packageName.value.isEmpty() || _activity.value.isEmpty())
            return ""
        return Gson().toJson(toData())
    }

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleShortcutData::class.java)
            updateLabel(ruleData.label)
            updateAction(ruleData.action)
            categories.clear()
            categories.addAll(ruleData.categories)
            updateActivity(ruleData.activity)
            updateUri(ruleData.data)
            flags.clear()
            flags.addAll(ruleData.flags)
            updatePackageName(ruleData.packageName)
            updateType(ruleData.type)
            updateConfig(ruleData.config)
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleShortcutData(
        label = _label.value,
        action = _action.value,
        categories = categories,
        activity = _activity.value,
        data = _uri.value,
        flags = flags,
        packageName = _packageName.value,
        type = _type.value,
        config = _config.value
    )
}

class RuleEasyShareActionViewModel : ViewModel() {
    // Label
    private val _label: MutableStateFlow<String> = MutableStateFlow("")
    val label: StateFlow<String> = _label
    fun updateLabel(value: String) {
        _label.value = value
    }

    // PackageName
    private val _packageName: MutableStateFlow<String> = MutableStateFlow("")
    val packageName: StateFlow<String> = _packageName
    fun updatePackageName(value: String) {
        _packageName.value = value
    }

    // Activity
    private val _activity: MutableStateFlow<String> = MutableStateFlow("")
    val activity: StateFlow<String> = _activity
    fun updateActivity(value: String) {
        _activity.value = value
    }

    // Data
    private val _text: MutableStateFlow<String> = MutableStateFlow("")
    val text: StateFlow<String> = _text
    fun updateText(value: String) {
        _text.value = value
    }

    // config
    private val _config: MutableStateFlow<String> = MutableStateFlow("")
    val config: StateFlow<String> = _config
    fun updateConfig(value: String) {
        _config.value = value
    }


    fun toJson(): String {
        if (_packageName.value.isEmpty() || _activity.value.isEmpty())
            return ""
        return Gson().toJson(toData())
    }

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleEasyData::class.java)
            updateLabel(ruleData.label)
            updatePackageName(ruleData.packageName)
            updateActivity(ruleData.activity)
            Log.e("TAG", "bind: ${ruleData.activity}")
            updateText(ruleData.text)
            updateConfig(ruleData.config)
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleEasyData(
        label = _label.value,
        packageName = _packageName.value,
        activity = _activity.value,
        text = _text.value,
        config = _config.value
    )
}

class RulePopupActionViewModel : ViewModel() {
    // 标题
    private val _title: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputTitleVariable)
    val title: StateFlow<String> = _title
    fun updateTitle(text: String) {
        _title.value = text
    }

    // 副标题
    private val _subtitle: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputSubTitleVariable)
    val subtitle: StateFlow<String> = _subtitle
    fun updateSubTitle(text: String) {
        _subtitle.value = text
    }

    // 内容
    private val _content: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputContentVariable)
    val content: StateFlow<String> = _content
    fun updateContent(text: String) {
        _content.value = text
    }

    fun toJson(): String = Gson().toJson(toData())

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RulePopupData::class.java)
            updateTitle(ruleData.title)
            updateSubTitle(ruleData.subtitle)
            updateContent(ruleData.content)
        } catch (_: Exception) {
        }
    }

    fun toData() = RulePopupData(
        title = _title.value,
        subtitle = _subtitle.value,
        content = _content.value,
    )
}

class RuleAppActionViewModel : ViewModel() {
    // PackageName
    private val _packageName: MutableStateFlow<String> = MutableStateFlow("")
    val packageName: StateFlow<String> = _packageName
    fun updatePackageName(value: String) {
        _packageName.value = value
    }

    // Data
    private val _uri: MutableStateFlow<String> = MutableStateFlow("")
    val uri: StateFlow<String> = _uri
    fun updateUri(value: String) {
        _uri.value = value
    }

    // path
    private val _path: MutableStateFlow<String> = MutableStateFlow("")
    val path: StateFlow<String> = _path
    fun updatePath(value: String) {
        _path.value = value
    }

    // config
    private val _config: MutableStateFlow<String> = MutableStateFlow("")
    val config: StateFlow<String> = _config
    fun updateConfig(value: String) {
        _config.value = value
    }

    fun toJson(): String {
        if (_packageName.value.isEmpty())
            return ""
        return Gson().toJson(toData())
    }

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleAppData::class.java)
            updatePackageName(ruleData.packageName)
            updateUri(ruleData.uriAuthority)
            updatePath(ruleData.sharePath)
            updateConfig(ruleData.shareConfig)
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleAppData(
        packageName = _packageName.value,
        shareConfig = _config.value,
        uriAuthority = _uri.value,
        sharePath = _path.value
    )
}

class RuleVibrationActionViewModel : ViewModel() {
    // 震动场景
    val modes: SnapshotStateList<Int> = mutableStateListOf(0, 1, 2)

    // 自定义震动
    private val _vibration: MutableStateFlow<String> = MutableStateFlow("")
    val vibration: StateFlow<String> = _vibration
    fun updateVibration(value: String) {
        _vibration.value = value
    }

    // 震动次数
    private val _count: MutableStateFlow<Float> = MutableStateFlow(1F)
    val count: StateFlow<Float> = _count
    fun updateCount(value: Float) {
        _count.value = value
    }

    fun toJson(): String {
        if (_vibration.value.isEmpty())
            return ""
        return Gson().toJson(toData())
    }

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleVibrationData::class.java)
            modes.clear()
            modes.addAll(ruleData.scenes)
            updateVibration(ruleData.times)
            updateCount(ruleData.count.toFloat())
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleVibrationData(
        scenes = modes.toList(),
        times = _vibration.value,
        count = _count.value.roundToInt()
    )
}

class RuleRingtoneActionViewModel : ViewModel() {
    // 铃声场景
    val modes: SnapshotStateList<Int> = mutableStateListOf(0, 1, 2)

    // 自定义铃声
    private val _path: MutableStateFlow<String> = MutableStateFlow("")
    val path: StateFlow<String> = _path
    fun updatePath(value: String) {
        _path.value = value
    }

    // 播放次数
    private val _count: MutableStateFlow<Float> = MutableStateFlow(1F)
    val count: StateFlow<Float> = _count
    fun updateCount(value: Float) {
        _count.value = value
    }

    fun toJson(): String {
        if (_path.value.isEmpty())
            return ""
        return Gson().toJson(toData())
    }

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleRingtoneData::class.java)
            modes.clear()
            modes.addAll(ruleData.scenes)
            updatePath(ruleData.path)
            updateCount(ruleData.playCount.toFloat())
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleRingtoneData(
        scenes = modes.toList(),
        path = _path.value,
        playCount = _count.value.roundToInt()
    )
}

class RuleBarrageActionViewModel : ViewModel() {
    // 显示类型
    private val _type: MutableStateFlow<Int> = MutableStateFlow(0)
    val type: StateFlow<Int> = _type
    fun updateType(value: Int) {
        _type.value = value
    }

    // 位置
    private val _position: MutableStateFlow<Int> = MutableStateFlow(0)
    val position: StateFlow<Int> = _position
    fun updatePosition(value: Int) {
        _position.value = value
    }

    // 速度
    private val _speed: MutableStateFlow<Float> = MutableStateFlow(5F)
    val speed: StateFlow<Float> = _speed
    fun updateSpeed(value: Float) {
        _speed.value = value
    }

    // 速度
    private val _time: MutableStateFlow<Float> = MutableStateFlow(2F)
    val time: StateFlow<Float> = _time
    fun updateTime(value: Float) {
        _time.value = value
    }

    // 显示类型
    val displayType: SnapshotStateList<Int> = mutableStateListOf(0, 1, 2, 3)

    private val _title: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputTitleVariable)
    val title: StateFlow<String> = _title
    fun updateTitle(value: String) {
        _title.value = value
    }

    private val _subtitle: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputSubTitleVariable)
    val subtitle: StateFlow<String> = _subtitle
    fun updateSubTitle(value: String) {
        _subtitle.value = value
    }

    private val _content: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputContentVariable)
    val content: StateFlow<String> = _content
    fun updateContent(value: String) {
        _content.value = value
    }

    private val _backgroundColor: MutableStateFlow<String> =
        MutableStateFlow("#00000000")
    val backgroundColor: StateFlow<String> = _backgroundColor
    fun updateBackgroundColor(value: String) {
        _backgroundColor.value = value
    }

    val displayTextStyle: SnapshotStateList<BarrageFontConfigViewModel> = mutableStateListOf(
        BarrageFontConfigViewModel(1).apply {
            setSize(Typography.titleMedium.fontSize.value)
            val color = Typography.titleMedium.color
            setStartColor(String.format("#%06X", color.toArgb()))
            setEndColor(startColor.value)
        },
        BarrageFontConfigViewModel(2).apply {
            setSize(Typography.bodySmall.fontSize.value)
            val color = Typography.bodySmall.color
            setStartColor(String.format("#%06X", color.toArgb()))
            setEndColor(startColor.value)
        },
        BarrageFontConfigViewModel(3).apply {
            setSize(Typography.bodyMedium.fontSize.value)
            val color = Typography.bodyMedium.color
            setStartColor(String.format("#%06X", color.toArgb()))
            setEndColor(startColor.value)
        }
    )


    fun toJson(): String = Gson().toJson(toData())

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleBarrageData::class.java)
            updateType(ruleData.style.type)
            updatePosition(ruleData.position)
            updateSpeed(ruleData.speed.toFloat())
            updateTime(ruleData.time.toFloat())
            displayType.clear()
            displayType.addAll(ruleData.style.displayType)
            updateTitle(ruleData.title)
            updateSubTitle(ruleData.subtitle)
            updateContent(ruleData.content)
            updateBackgroundColor(ruleData.style.background.color)
            displayTextStyle.clear()
            ruleData.style.fontStyle.forEach {

            }
            displayTextStyle.addAll(ruleData.style.fontStyle.map {
                BarrageFontConfigViewModel(
                    it.displayType,
                ).apply {
                    setSize(it.size.toFloat())
                    setTypes(it.types)
                    setStartColor(it.startColor)
                    setEndColor(it.endColor)
                    setWeight(it.weight.toFloat())
                }
            })
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleBarrageData(
        position = _position.value,
        speed = _speed.value.toInt(),
        time = _time.value.toInt(),
        title = _title.value,
        subtitle = _subtitle.value,
        content = _content.value,
        style = RuleBarrageActionConfigModel.RuleBarrageStyle(
            type = _type.value,
            displayType = displayType.toList(),
            fontStyle = mutableListOf<RuleBarrageActionConfigModel.RuleBarrageStyle.RuleBarrageFontStyle>().apply {
                for (barrageFontConfig in displayTextStyle) {
                    add(
                        RuleBarrageActionConfigModel.RuleBarrageStyle.RuleBarrageFontStyle(
                            displayType = barrageFontConfig.typeIndex,
                            size = barrageFontConfig.size.value.toInt(),
                            weight = barrageFontConfig.weight.value.toInt(),
                            types = barrageFontConfig.types.value,
                            startColor = barrageFontConfig.startColor.value,
                            endColor = barrageFontConfig.endColor.value,
                        )
                    )
                }
            },
            background = RuleBarrageActionConfigModel.RuleBarrageStyle.RuleBarrageBackgroundStyle(
                color = _backgroundColor.value
            )
        )
    )
}

class RuleBroadcastActionViewModel : ViewModel() {
    // 播报场景
    val modes: SnapshotStateList<Int> = mutableStateListOf(0, 1, 2)

    // 自定义播报
    private val _text: MutableStateFlow<String> = MutableStateFlow("\$t_all \$s_all \$c_all")
    val text: StateFlow<String> = _text
    fun updateText(value: String) {
        _text.value = value
    }

    fun toJson(): String = Gson().toJson(toData())

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleBroadcastData::class.java)
            modes.clear()
            modes.addAll(ruleData.scenes)
            updateText(ruleData.text)
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleBroadcastData(
        scenes = modes.toList(),
        text = _text.value,
    )
}

class RulePageActionViewModel : ViewModel() {
    // Label
    private val _label: MutableStateFlow<String> = MutableStateFlow("")
    val label: StateFlow<String> = _label
    fun updateLabel(value: String) {
        _label.value = value
    }

    // PackageName
    private val _packageName: MutableStateFlow<String> = MutableStateFlow("")
    val packageName: StateFlow<String> = _packageName
    fun updatePackageName(value: String) {
        _packageName.value = value
    }

    // Activity
    private val _activity: MutableStateFlow<String> = MutableStateFlow("")
    val activity: StateFlow<String> = _activity
    fun updateActivity(value: String) {
        _activity.value = value
    }

    // Data
    private val _uri: MutableStateFlow<String> = MutableStateFlow("")
    val uri: StateFlow<String> = _uri
    fun updateUri(value: String) {
        _uri.value = value
    }

    // Action
    private val _action: MutableStateFlow<String> = MutableStateFlow(Intent.ACTION_VIEW)
    val action: StateFlow<String> = _action
    fun updateAction(value: String) {
        _action.value = value
    }

    // config
    private val _config: MutableStateFlow<String> = MutableStateFlow("")
    val config: StateFlow<String> = _config
    fun updateConfig(value: String) {
        _config.value = value
    }

    // Flags
    val flags: SnapshotStateList<Int> = mutableStateListOf(Intent.FLAG_ACTIVITY_NEW_TASK)

    // type
    private val _type: MutableStateFlow<String> = MutableStateFlow("")
    val type: StateFlow<String> = _type
    fun updateType(value: String) {
        _type.value = value
    }

    fun toJson(): String {
        if (_packageName.value.isEmpty() || _activity.value.isEmpty())
            return ""
        return Gson().toJson(toData())
    }

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RulePageData::class.java)
            updateLabel(ruleData.name)
            updatePackageName(ruleData.packageName)
            updateActivity(ruleData.activity)
            updateUri(ruleData.data)
            updateAction(ruleData.action)
            updateType(ruleData.type)
            flags.clear()
            flags.addAll(ruleData.flags)
            updateConfig(ruleData.config)
        } catch (_: Exception) {
        }
    }

    fun toData() = RulePageData(
        name = _label.value,
        packageName = _packageName.value,
        activity = _activity.value,
        data = _uri.value,
        action = _action.value,
        type = _type.value,
        flags = flags.toSet(),
        config = _config.value
    )
}

class RuleButtonActionViewModel : ViewModel() {
    // 点击按钮
    private val _clickButton: MutableStateFlow<String> = MutableStateFlow("")
    val clickButton: StateFlow<String> = _clickButton
    fun updateClickButton(value: String) {
        _clickButton.value = value
    }

    // 延迟点击
    private val _delayClick: MutableStateFlow<Float> = MutableStateFlow(0F)
    val delayClick: StateFlow<Float> = _delayClick
    fun updateDelayClick(value: Float) {
        _delayClick.value = value
    }

    // 提示
    private val _tip: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val tip: StateFlow<Boolean> = _tip
    fun updateTip(value: Boolean) {
        _tip.value = value
    }

    // 悬浮提示
    private val _floatTip: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val floatTip: StateFlow<Boolean> = _floatTip
    fun updateFloatTip(value: Boolean) {
        _floatTip.value = value
    }

    // 自定义提示
    private val _tipText: MutableStateFlow<String> = MutableStateFlow("\$button")
    val tipText: StateFlow<String> = _tipText
    fun updateTipText(value: String) {
        _tipText.value = value
    }

    fun toJson(): String {
        if (_clickButton.value.isEmpty())
            return ""
        return Gson().toJson(toData())
    }

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleButtonData::class.java)
            updateDelayClick(ruleData.time.toFloat())
            val buttonGroup = ruleData.buttonGroup.toString()
            updateClickButton(buttonGroup.substring(1, buttonGroup.length - 1))
            updateTip(ruleData.tip)
            updateFloatTip(ruleData.suspendedTip)
            updateTipText(ruleData.tipText)
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleButtonData(
        time = _delayClick.value.roundToInt(),
        buttonGroup = _clickButton.value.split(", "),
        tip = _tip.value,
        suspendedTip = _floatTip.value,
        tipText = _tipText.value
    )
}

class RuleCopyActionViewModel : ViewModel() {
    // 提示
    private val _tip: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val tip: StateFlow<Boolean> = _tip
    fun updateTip(value: Boolean) {
        _tip.value = value
    }

    // 自定义复制
    private val _copyText: MutableStateFlow<String> = MutableStateFlow("\$t_all \$s_all \$c_all")
    val copyText: StateFlow<String> = _copyText
    fun updateCopyText(value: String) {
        _copyText.value = value
    }

    fun toJson(): String = Gson().toJson(toData())

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleCopyData::class.java)
            updateTip(ruleData.tip)
            updateCopyText(ruleData.text)
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleCopyData(
        tip = _tip.value,
        text = _copyText.value
    )
}

class RuleReplaceActionViewModel : ViewModel() {
    // 标题
    private val _title: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputTitleVariable)
    val title: StateFlow<String> = _title
    fun updateTitle(text: String) {
        _title.value = text
    }

    // 副标题
    private val _subtitle: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputSubTitleVariable)
    val subtitle: StateFlow<String> = _subtitle
    fun updateSubTitle(text: String) {
        _subtitle.value = text
    }

    // 内容
    private val _content: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputContentVariable)
    val content: StateFlow<String> = _content
    fun updateContent(text: String) {
        _content.value = text
    }

    // 通知渠道
    private val _channel: MutableStateFlow<String> = MutableStateFlow("")
    val channel: StateFlow<String> = _channel
    fun updateChannel(text: String) {
        _channel.value = text
    }

    fun toJson(): String = Gson().toJson(toTipData())

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleData = Gson().fromJson(config, RuleTipData::class.java)
            updateTitle(ruleData.title)
            updateSubTitle(ruleData.subtitle)
            updateContent(ruleData.content)
            updateChannel(ruleData.channel)
        } catch (_: Exception) {
        }
    }

    fun toTipData() = RuleTipData(
        title = _title.value,
        subtitle = _subtitle.value,
        content = _content.value,
        channel = _channel.value,
    )

    fun toFixedData() = RuleFixedData(
        title = _title.value,
        subtitle = _subtitle.value,
        content = _content.value,
        channel = _channel.value,
    )
}

class RuleClickActionViewModel : ViewModel() {
    // 延迟点击
    private val _delayClick: MutableStateFlow<Float> = MutableStateFlow(0F)
    val delayClick: StateFlow<Float> = _delayClick
    fun updateDelayClick(value: Float) {
        _delayClick.value = value
    }

    // 提示
    private val _tip: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val tip: StateFlow<Boolean> = _tip
    fun updateTip(value: Boolean) {
        _tip.value = value
    }

    // 悬浮提示
    private val _floatTip: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val floatTip: StateFlow<Boolean> = _floatTip
    fun updateFloatTip(value: Boolean) {
        _floatTip.value = value
    }

    // 自定义提示
    private val _tipText: MutableStateFlow<String> = MutableStateFlow("\$app")
    val tipText: StateFlow<String> = _tipText
    fun updateTipText(value: String) {
        _tipText.value = value
    }

    fun toJson(): String = Gson().toJson(toData())

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleClickNotificationData =
                Gson().fromJson(config, RuleClickData::class.java)
            updateDelayClick(ruleClickNotificationData.time.toFloat())
            updateTip(ruleClickNotificationData.tip)
            updateFloatTip(ruleClickNotificationData.suspendedTip)
            updateTipText(ruleClickNotificationData.tipText)
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleClickData(
        time = _delayClick.value.roundToInt(),
        tip = _tip.value,
        suspendedTip = _floatTip.value,
        tipText = _tipText.value
    )
}

class RuleShareActionViewModel : ViewModel() {
    private val _type: MutableStateFlow<Int> = MutableStateFlow(1)
    val type: StateFlow<Int> = _type
    fun updateType(value: Int) {
        _type.value = value
    }

    // 延迟秒
    private val _second: MutableStateFlow<Float> = MutableStateFlow(5F)
    val second: StateFlow<Float> = _second
    fun updateSecond(value: Float) {
        _second.value = value
    }

    // 跟随通知类型
    private val _followType: MutableStateFlow<Int> = MutableStateFlow(0)
    val followType: StateFlow<Int> = _followType
    fun updateFollowType(value: Int) {
        _followType.value = value
    }


    private val _title: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputTitleVariable)
    val title: StateFlow<String> = _title
    fun updateTitle(value: String) {
        _title.value = value
    }

    private val _subtitle: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputSubTitleVariable)
    val subtitle: StateFlow<String> = _subtitle
    fun updateSubTitle(value: String) {
        _subtitle.value = value
    }

    private val _content: MutableStateFlow<String> =
        MutableStateFlow(MyApplication.ruleOutputContentVariable)
    val content: StateFlow<String> = _content
    fun updateContent(value: String) {
        _content.value = value
    }

    fun toJson(): String = Gson().toJson(toData())

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleShareData = Gson().fromJson(config, RuleShareData::class.java)
            updateTitle(ruleShareData.title)
            updateSubTitle(ruleShareData.subtitle)
            updateContent(ruleShareData.content)
            updateType(ruleShareData.type)
            updateSecond(ruleShareData.second.toFloat())
            updateFollowType(ruleShareData.followType)
        } catch (_: Exception) {
        }
    }

    fun toData() = RuleShareData(
        title = _title.value,
        subtitle = _subtitle.value,
        content = _content.value,
        type = _type.value,
        second = _second.value.roundToInt(),
        followType = _followType.value
    )
}

class RuleRemoveActionViewModel : ViewModel() {
    // 固定通知
    private val _fixed: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val fixed: StateFlow<Boolean> = _fixed
    fun updateFixed(value: Boolean) {
        _fixed.value = value
    }

    // 延迟秒
    private val _delaySecond: MutableStateFlow<Float> = MutableStateFlow(0F)
    val delaySecond: StateFlow<Float> = _delaySecond
    fun updateDelaySecond(value: Float) {
        _delaySecond.value = value
    }

    // 延迟分
    private val _delayMinute: MutableStateFlow<Float> = MutableStateFlow(0F)
    val delayMinute: StateFlow<Float> = _delayMinute
    fun updateDelayMinute(value: Float) {
        _delayMinute.value = value
    }

    // 延迟时
    private val _delayHour: MutableStateFlow<Float> = MutableStateFlow(0F)
    val delayHour: StateFlow<Float> = _delayHour
    fun updateDelayHour(value: Float) {
        _delayHour.value = value
    }


    // 移除重复通知
    private val _repeat: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val repeat: StateFlow<Boolean> = _repeat
    fun updateRepeat(value: Boolean) {
        _repeat.value = value
    }

    // 移除重复通知延迟时
    private val _repeatHour: MutableStateFlow<Float> = MutableStateFlow(1F)
    val repeatHour: StateFlow<Float> = _repeatHour
    fun updateRepeatHour(value: Float) {
        _repeatHour.value = value
    }

    // 移除重复通知延迟分
    private val _repeatMinute: MutableStateFlow<Float> = MutableStateFlow(0F)
    val repeatMinute: StateFlow<Float> = _repeatMinute
    fun updateRepeatMinute(value: Float) {
        _repeatMinute.value = value
    }

    // 移除之前通知
    private val _before: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val before: StateFlow<Boolean> = _before
    fun updateBefore(value: Boolean) {
        _before.value = value
    }

    fun toJson(): String = Gson().toJson(toData())

    fun bind(config: String?) {
        if (config.isNullOrEmpty()) return
        try {
            val ruleRemoveData = Gson().fromJson(config, RuleRemoveData::class.java)
            updateFixed(ruleRemoveData.fixed)
            updateDelaySecond(ruleRemoveData.second.toFloat())
            updateDelayMinute(ruleRemoveData.minute.toFloat())
            updateDelayHour(ruleRemoveData.hour.toFloat())
            updateRepeat(ruleRemoveData.repeat)
            updateRepeatMinute(ruleRemoveData.minute.toFloat())
            updateRepeatHour(ruleRemoveData.hour.toFloat())
            updateBefore(ruleRemoveData.before)
        } catch (_: Exception) {
        }
    }

    fun toData(): RuleRemoveData = RuleRemoveData(
        fixed = _fixed.value,
        hour = _delayHour.value.roundToInt(),
        minute = _delayMinute.value.roundToInt(),
        second = _delaySecond.value.roundToInt(),
        repeat = _repeat.value,
        repeatHour = _repeatHour.value.roundToInt(),
        repeatMinute = _repeatMinute.value.roundToInt(),
        before = _before.value
    )
}

class RuleEditVariableViewModel : ViewModel() {
    // 标题
    private val _title: MutableStateFlow<String> = MutableStateFlow("")
    val title: StateFlow<String> = _title
    fun updateTitle(text: String) {
        _title.value = text
    }

    // 副标题
    private val _subtitle: MutableStateFlow<String> = MutableStateFlow("")
    val subtitle: StateFlow<String> = _subtitle
    fun updateSubTitle(text: String) {
        _subtitle.value = text
    }

    // 内容
    private val _content: MutableStateFlow<String> = MutableStateFlow("")
    val content: StateFlow<String> = _content
    fun updateContent(text: String) {
        _content.value = text
    }

    override fun toString(): String {
        var variables = ""
        for (text in listOf(_title.value, _subtitle.value, _content.value)) {
            if (variables.isEmpty()) {
                variables += text
            } else {
                variables += "\n$text"
            }
        }
        return variables
    }
}

class RuleEditMatchViewModel : ViewModel() {
    // 类型
    private val _type: MutableStateFlow<Int> = MutableStateFlow(0)
    val type: StateFlow<Int> = _type
    fun updateType(value: Int) {
        _type.value = value
    }

    // 通知渠道类型
    private val _channelType: MutableStateFlow<Int> = MutableStateFlow(0)
    val channelType: StateFlow<Int> = _channelType
    fun updateChannelType(value: Int) {
        _channelType.value = value
    }

    // 通知渠道规则
    private val _channel: MutableStateFlow<String> = MutableStateFlow("")
    val channel: StateFlow<String> = _channel
    fun updateChannel(text: String) {
        _channel.value = text
    }

    // 通知渠道不包含规则
    private val _channelNot: MutableStateFlow<String> = MutableStateFlow("")
    val channelNot: StateFlow<String> = _channelNot
    fun updateChannelNot(text: String) {
        _channelNot.value = text
    }

    private val _channelExpanded: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val channelExpanded: StateFlow<Boolean> = _channelExpanded
    fun updateChannelExpanded(text: Boolean) {
        _channelExpanded.value = text
    }

    private val _matchExpanded: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val matchExpanded: StateFlow<Boolean> = _matchExpanded
    fun updateMatchExpanded(text: Boolean) {
        _matchExpanded.value = text
    }

    // 模糊匹配类型
    private val _notificationType: MutableStateFlow<Int> = MutableStateFlow(0)
    val notificationType: StateFlow<Int> = _notificationType
    fun updateNotificationType(value: Int) {
        _notificationType.value = value
    }

    // 模糊匹配规则
    private val _notification: MutableStateFlow<String> = MutableStateFlow("")
    val notification: StateFlow<String> = _notification
    fun updateNotification(text: String) {
        _notification.value = text
    }

    // 模糊匹配规则
    private val _notificationNot: MutableStateFlow<String> = MutableStateFlow("")
    val notificationNot: StateFlow<String> = _notificationNot
    fun updateNotificationNot(text: String) {
        _notificationNot.value = text
    }

    // 自定义匹配范围
    val customRange = mutableStateListOf<Short>()

    // 自定义匹配-标题类型
    private val _titleType: MutableStateFlow<Int> = MutableStateFlow(0)
    val titleType: StateFlow<Int> = _titleType
    fun updateTitleType(value: Int) {
        _titleType.value = value
    }

    // 自定义匹配-标题规则
    private val _title: MutableStateFlow<String> = MutableStateFlow("")
    val title: StateFlow<String> = _title
    fun updateTitle(text: String) {
        _title.value = text
    }

    // 自定义匹配-标题不包含规则
    private val _titleNot: MutableStateFlow<String> = MutableStateFlow("")
    val titleNot: StateFlow<String> = _titleNot
    fun updateTitleNot(text: String) {
        _titleNot.value = text
    }

    // 自定义匹配-副标题类型
    private val _subtitleType: MutableStateFlow<Int> = MutableStateFlow(0)
    val subtitleType: StateFlow<Int> = _subtitleType
    fun updateSubTitleType(value: Int) {
        _subtitleType.value = value
    }

    // 自定义匹配-副标题规则
    private val _subtitle: MutableStateFlow<String> = MutableStateFlow("")
    val subtitle: StateFlow<String> = _subtitle
    fun updateSubTitle(text: String) {
        _subtitle.value = text
    }

    // 自定义匹配-副标题不包含规则
    private val _subtitleNot: MutableStateFlow<String> = MutableStateFlow("")
    val subtitleNot: StateFlow<String> = _subtitleNot
    fun updateSubTitleNot(text: String) {
        _subtitleNot.value = text
    }

    // 自定义匹配-内容类型
    private val _contentType: MutableStateFlow<Int> = MutableStateFlow(0)
    val contentType: StateFlow<Int> = _contentType
    fun updateContentType(value: Int) {
        _contentType.value = value
    }

    // 自定义匹配-内容规则
    private val _content: MutableStateFlow<String> = MutableStateFlow("")
    val content: StateFlow<String> = _content
    fun updateContent(text: String) {
        _content.value = text
    }

    // 自定义匹配-内容不包含规则
    private val _contentNot: MutableStateFlow<String> = MutableStateFlow("")
    val contentNot: StateFlow<String> = _contentNot
    fun updateContentNot(text: String) {
        _contentNot.value = text
    }

    // 自定义匹配-按钮类型
    private val _buttonType: MutableStateFlow<Int> = MutableStateFlow(0)
    val buttonType: StateFlow<Int> = _buttonType
    fun updateButtonType(value: Int) {
        _buttonType.value = value
    }

    // 自定义匹配-按钮规则
    private val _button: MutableStateFlow<String> = MutableStateFlow("")
    val button: StateFlow<String> = _button
    fun updateButton(text: String) {
        _button.value = text
    }

    // 自定义匹配-按钮不包含规则
    private val _buttonNot: MutableStateFlow<String> = MutableStateFlow("")
    val buttonNot: StateFlow<String> = _buttonNot
    fun updateButtonNot(text: String) {
        _buttonNot.value = text
    }
}

class RuleEditInfoViewModel : ViewModel() {
    // 应用
    val packageIds: MutableStateFlow<List<Int>> = MutableStateFlow(listOf())
    val packageGroupIds: MutableStateFlow<List<Long>> = MutableStateFlow(listOf())

    // 应用类型
    private val _packageType: MutableStateFlow<Int> = MutableStateFlow(0)
    val packageType: StateFlow<Int> = _packageType
    fun updatePackageType(value: Int) {
        _packageType.value = value
    }

    // 名称
    private val _name: MutableStateFlow<String> = MutableStateFlow("")
    val name: StateFlow<String> = _name
    fun updateName(text: String) {
        _name.value = text
    }

    // 描述
    private val _description: MutableStateFlow<String> = MutableStateFlow("")
    val description: StateFlow<String> = _description
    fun updateDescription(text: String) {
        _description.value = text
    }

    // 价格
    private val _price: MutableStateFlow<Float> = MutableStateFlow(0F)
    val price: StateFlow<Float> = _price
    fun updatePrice(value: Float) {
        _price.value = value
    }
}

class RuleActionSettingViewModel(val action: Short = -1) : ViewModel() {
    // 延迟执行
    private val _delayExec: MutableStateFlow<Float> = MutableStateFlow(0F)
    val delayExec: StateFlow<Float> = _delayExec
    fun updateDelayExec(value: Float) {
        _delayExec.value = value
    }

    // 手机状态
    val screenType: SnapshotStateList<Int> = mutableStateListOf(0, 1, 2, 3, 4)

    // 随机执行
    private val _execCount: MutableStateFlow<Float> = MutableStateFlow(3F)
    val execCount: StateFlow<Float> = _execCount
    fun updateExecCount(value: Float) {
        _execCount.value = value
    }

    // 失败次数
    private val _execFailureCount: MutableStateFlow<Float> = MutableStateFlow(0F)
    val execFailureCount: StateFlow<Float> = _execFailureCount
    fun updateExecFailureCount(value: Float) {
        _execFailureCount.value = value
    }

    // 失败后才执行下个动作
    private val _failureExecNext: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val failureExecNext: StateFlow<Boolean> = _failureExecNext
    fun updateExecFailureExecNext(value: Boolean) {
        _failureExecNext.value = value
    }

    // 执行日期
    val execDate: SnapshotStateList<Int> = mutableStateListOf(0, 1, 2, 3, 4, 5, 6)

    // 执行时间段
    private val _execTimes: MutableStateFlow<String> = MutableStateFlow("")
    val execTimes: StateFlow<String> = _execTimes
    fun updateExecTimes(text: String) {
        _execTimes.value = text
    }

    fun toData() = RuleActionSettingsData(
        event = action,
        delay = _delayExec.value.toInt(),
        runRandomCount = _execCount.value.toInt(),
        runRandomCountFail = _execFailureCount.value.toInt(),
        failedExec = _failureExecNext.value,
        runDateRanges = execDate.toList().toSaveString(),
        runTimeRanges = _execTimes.value,
        screenType = screenType.toList()
    )
}