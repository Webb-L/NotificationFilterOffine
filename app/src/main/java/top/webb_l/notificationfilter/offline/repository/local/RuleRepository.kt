package top.webb_l.notificationfilter.offline.repository.local

import android.util.Log
import com.google.gson.Gson
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleInfoData
import top.webb_l.notificationfilter.offline.data.RuleRangeData
import top.webb_l.notificationfilter.offline.data.export_and_import.FilterRuleData
import top.webb_l.notificationfilter.offline.enums.RuleImportAndExport
import top.webb_l.notificationfilter.offline.model.rules.RuleConfig
import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.model.rules.RuleWithPackageModel
import top.webb_l.notificationfilter.offline.model.rules.actions.RuleActionSettingsModel
import java.io.File
import java.util.UUID

object RuleRepository {
    /**
     * 保存规则。
     *
     * @param ruleInfoData RuleInfoData
     */
    suspend fun saveRule(ruleInfoData: RuleInfoData) {
        cleanUselessData(ruleInfoData)
        ruleInfoData.rule.runCount = ruleInfoData.rule.runRandomCount
        ruleInfoData.rule.runCountFail = RuleActionSettingsModel.buildFailCount(
            ruleInfoData.rule.runRandomCountFail,
            ruleInfoData.rule.runRandomCount
        )
        ruleDataBaseDao.ruleDao.insert(ruleInfoData.rule)
        ruleDataBaseDao.ruleRangeDao.insert(ruleInfoData.ranges)
        ruleDataBaseDao.ruleEventDao.insert(ruleInfoData.event)
        ruleDataBaseDao.ruleOutputDao.insert(ruleInfoData.output)
        ruleInfoData.remove?.let { ruleDataBaseDao.ruleRemoveActionConfigDao.insert(it) }
        ruleInfoData.share?.let { ruleDataBaseDao.ruleShareActionConfigDao.insert(it) }
        ruleInfoData.click?.let { ruleDataBaseDao.ruleClickNotificationActionConfigDao.insert(it) }
        ruleInfoData.fixed?.let { ruleDataBaseDao.ruleFixedActionConfigDao.insert(it) }
        ruleInfoData.tip?.let { ruleDataBaseDao.ruleTipActionConfigDao.insert(it) }
        ruleInfoData.copy?.let { ruleDataBaseDao.ruleCopyActionConfigDao.insert(it) }
        ruleInfoData.button?.let { ruleDataBaseDao.ruleClickButtonActionConfigDao.insert(it) }
        ruleInfoData.page?.let { ruleDataBaseDao.ruleOpenAppActionConfigDao.insert(it) }
        ruleInfoData.broadcast?.let { ruleDataBaseDao.ruleBroadcastActionConfigDao.insert(it) }
        ruleInfoData.barrage?.let { ruleDataBaseDao.ruleBarrageActionConfigDao.insert(it) }
        ruleInfoData.ringtone?.let { ruleDataBaseDao.ruleRingtoneActionConfigDao.insert(it) }
        ruleInfoData.vibration?.let { ruleDataBaseDao.ruleVibrationActionConfigDao.insert(it) }
        ruleInfoData.app?.let { ruleDataBaseDao.ruleShareToAppActionConfigDao.insert(it) }
        ruleInfoData.popup?.let { ruleDataBaseDao.rulePopupActionConfigDao.insert(it) }
        Log.e("TAG", "saveRule: ${ruleInfoData.easy}")
        ruleInfoData.easy?.let { ruleDataBaseDao.ruleEasyShareActionConfigDao.insert(it) }
        ruleInfoData.shortcut?.let { ruleDataBaseDao.ruleStartShortcutActionConfigDao.insert(it) }
        ruleInfoData.save?.let { ruleDataBaseDao.ruleSaveActionConfigDao.insert(it) }
        ruleInfoData.toast?.let { ruleDataBaseDao.ruleToastActionConfigDao.insert(it) }
        ruleInfoData.openWidget?.let { ruleDataBaseDao.ruleOpenWidgetActionConfigDao.insert(it) }
        ruleDataBaseDao.ruleTestNotificationDao.insert(ruleInfoData.testNotification)
        ruleDataBaseDao.ruleActionSettingsDao.insert(ruleInfoData.actionSettings)
        ruleDataBaseDao.ruleOtherConfigDao.insert(ruleInfoData.config)
    }

    /**
     * 更新规则和更新于规则相关的数据。
     *
     * @param ruleInfoData RuleInfoData
     */
    suspend fun updateRule(ruleInfoData: RuleInfoData) {
        cleanUselessData(ruleInfoData)
        // 更新规则
        ruleInfoData.rule.runCount = ruleInfoData.rule.runRandomCount
        ruleInfoData.rule.runCountFail = RuleActionSettingsModel.buildFailCount(
            ruleInfoData.rule.runRandomCountFail,
            ruleInfoData.rule.runRandomCount
        )
        ruleDataBaseDao.ruleDao.update(ruleInfoData.rule)

        // 根据rUid更新范围，先删除该规则下所有的范围再插入规则范围。
        ruleDataBaseDao.ruleRangeDao.apply {
            deleteByRUidAll(ruleInfoData.rule.rUid)
            insert(ruleInfoData.ranges)
        }

        // 根据rUid更新事件，先删除该规则下所有的事件再插入规则事件。
        ruleDataBaseDao.ruleEventDao.apply {
            deleteByRUidAll(ruleInfoData.rule.rUid)
            insert(ruleInfoData.event)
        }

        // 更新输出内容
        ruleDataBaseDao.ruleOutputDao.update(ruleInfoData.output.apply {
            id = ruleDataBaseDao.ruleOutputDao.queryIdByRUID(ruleInfoData.rule.rUid)
        })

        // 更新移除通知。
        try {
            ruleInfoData.remove?.apply {
                id = ruleDataBaseDao.ruleRemoveActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
            }?.let { ruleDataBaseDao.ruleRemoveActionConfigDao.update(it) }
        } catch (e: Exception) {
            ruleInfoData.remove?.let { ruleDataBaseDao.ruleRemoveActionConfigDao.insert(it) }
        }

        // 更新分享到手环。
        try {
            ruleInfoData.share?.apply {
                id = ruleDataBaseDao.ruleShareActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
            }?.let { ruleDataBaseDao.ruleShareActionConfigDao.update(it) }
        } catch (e: Exception) {
            ruleInfoData.share?.let { ruleDataBaseDao.ruleShareActionConfigDao.insert(it) }
        }

        // 更新点击通知数据。
        try {
            ruleInfoData.click?.apply {
                id =
                    ruleDataBaseDao.ruleClickNotificationActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
            }?.let { ruleDataBaseDao.ruleClickNotificationActionConfigDao.update(it) }
        } catch (e: Exception) {
            ruleInfoData.click?.let { ruleDataBaseDao.ruleClickNotificationActionConfigDao.insert(it) }
        }

        // 更新固定通知数据。
        try {
            ruleInfoData.fixed?.apply {
                id = ruleDataBaseDao.ruleFixedActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
            }?.let { ruleDataBaseDao.ruleFixedActionConfigDao.update(it) }
        } catch (e: Exception) {
            ruleInfoData.fixed?.let { ruleDataBaseDao.ruleFixedActionConfigDao.insert(it) }
        }

        // 更新提示通知数据。
        try {
            ruleInfoData.tip?.apply {
                id = ruleDataBaseDao.ruleTipActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
            }?.let { ruleDataBaseDao.ruleTipActionConfigDao.update(it) }
        } catch (e: Exception) {
            ruleInfoData.tip?.let { ruleDataBaseDao.ruleTipActionConfigDao.insert(it) }
        }

        // 更新复制通知数据。
        try {
            ruleInfoData.copy?.apply {
                id = ruleDataBaseDao.ruleCopyActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
            }?.let { ruleDataBaseDao.ruleCopyActionConfigDao.update(it) }
        } catch (e: Exception) {
            ruleInfoData.copy?.let { ruleDataBaseDao.ruleCopyActionConfigDao.insert(it) }
        }

        // 更新点击按钮数据。
        try {
            ruleInfoData.button?.apply {
                id =
                    ruleDataBaseDao.ruleClickButtonActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
                ruleDataBaseDao.ruleClickButtonActionConfigDao.update(this)
            }
        } catch (e: Exception) {
            ruleInfoData.button?.let { ruleDataBaseDao.ruleClickButtonActionConfigDao.insert(it) }
        }

        // 根据rUid更新打开应用，先删除该规则下所有的打开应用再插入规则打开应用。
        try {
            ruleInfoData.page?.apply {
                id =
                    ruleDataBaseDao.ruleOpenAppActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
                ruleDataBaseDao.ruleOpenAppActionConfigDao.update(this)
            }
        } catch (e: Exception) {
            ruleInfoData.page?.let { ruleDataBaseDao.ruleOpenAppActionConfigDao.insert(it) }
        }

        // 更新点击按钮数据。
        try {
            ruleInfoData.broadcast?.apply {
                id =
                    ruleDataBaseDao.ruleBroadcastActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
                ruleDataBaseDao.ruleBroadcastActionConfigDao.update(this)
            }
        } catch (e: Exception) {
            ruleInfoData.broadcast?.let { ruleDataBaseDao.ruleBroadcastActionConfigDao.insert(it) }
        }

        // 更新弹幕通知数据。
        try {
            ruleInfoData.barrage?.apply {
                id =
                    ruleDataBaseDao.ruleBarrageActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
                ruleDataBaseDao.ruleBarrageActionConfigDao.update(this)
            }
        } catch (e: Exception) {
            ruleInfoData.barrage?.let { ruleDataBaseDao.ruleBarrageActionConfigDao.insert(it) }
        }

        // 更新自定义铃声
        try {
            ruleInfoData.ringtone?.apply {
                id =
                    ruleDataBaseDao.ruleRingtoneActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
                ruleDataBaseDao.ruleRingtoneActionConfigDao.update(this)
            }
        } catch (e: Exception) {
            ruleInfoData.ringtone?.let { ruleDataBaseDao.ruleRingtoneActionConfigDao.insert(it) }
        }

        // 更新自定义震动
        try {
            ruleInfoData.vibration?.apply {
                id =
                    ruleDataBaseDao.ruleVibrationActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
                ruleDataBaseDao.ruleVibrationActionConfigDao.update(this)
            }
        } catch (e: Exception) {
            ruleInfoData.vibration?.let { ruleDataBaseDao.ruleVibrationActionConfigDao.insert(it) }
        }

        // 更新分享到应用数据
        try {
            ruleInfoData.app?.apply {
                id =
                    ruleDataBaseDao.ruleShareToAppActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
                ruleDataBaseDao.ruleShareToAppActionConfigDao.update(this)
            }
        } catch (e: Exception) {
            ruleInfoData.app?.let { ruleDataBaseDao.ruleShareToAppActionConfigDao.insert(it) }
        }

        // 更新弹框通知
        try {
            ruleInfoData.popup?.apply {
                id = ruleDataBaseDao.rulePopupActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
                ruleDataBaseDao.rulePopupActionConfigDao.update(this)
            }
        } catch (e: Exception) {
            ruleInfoData.popup?.let { ruleDataBaseDao.rulePopupActionConfigDao.update(it) }
        }

        // 更新简易分享
        Log.e("TAG", "updateRule: ${ruleInfoData.easy}")
        try {
            ruleInfoData.easy?.apply {
                id =
                    ruleDataBaseDao.ruleEasyShareActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
                ruleDataBaseDao.ruleEasyShareActionConfigDao.update(this)
            }
        } catch (e: Exception) {
            ruleInfoData.easy?.let { ruleDataBaseDao.ruleEasyShareActionConfigDao.insert(it) }
        }

        // 更新快捷方式
        try {
            ruleInfoData.shortcut?.apply {
                id =
                    ruleDataBaseDao.ruleStartShortcutActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
                ruleDataBaseDao.ruleStartShortcutActionConfigDao.update(this)
            }
        } catch (e: Exception) {
            ruleInfoData.shortcut?.let { ruleDataBaseDao.ruleStartShortcutActionConfigDao.insert(it) }
        }

        // 更新保存通知
        try {
            ruleInfoData.save?.apply {
                id = ruleDataBaseDao.ruleSaveActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
            }?.let { ruleDataBaseDao.ruleSaveActionConfigDao.update(it) }
        } catch (_: Exception) {
            ruleInfoData.save?.let { ruleDataBaseDao.ruleSaveActionConfigDao.insert(it) }
        }

        // 更新Toast通知
        try {
            ruleInfoData.toast?.apply {
                id = ruleDataBaseDao.ruleToastActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
            }?.let { ruleDataBaseDao.ruleToastActionConfigDao.update(it) }
        } catch (_: NullPointerException) {
            ruleInfoData.toast?.let { ruleDataBaseDao.ruleToastActionConfigDao.insert(it) }
        }

        // 更新打开小组件
        try {
            ruleInfoData.openWidget?.apply {
                id =
                    ruleDataBaseDao.ruleOpenWidgetActionConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
            }?.let { ruleDataBaseDao.ruleOpenWidgetActionConfigDao.update(it) }
        } catch (_: NullPointerException) {
            ruleInfoData.openWidget?.let { ruleDataBaseDao.ruleOpenWidgetActionConfigDao.insert(it) }
        }

        // 根据rUid更新测试通知，先删除该规则下所有的测试通知再插入规则测试通知。
        ruleDataBaseDao.ruleTestNotificationDao.apply {
            deleteByRUidAll(ruleInfoData.rule.rUid)
            insert(ruleInfoData.testNotification)
        }

        // 更新动作设置
        ruleDataBaseDao.ruleActionSettingsDao.apply {
            deleteByRUid(ruleInfoData.rule.rUid)
            insert(ruleInfoData.actionSettings)
        }

        // 更新规则其他配置
        ruleDataBaseDao.ruleOtherConfigDao.update(ruleInfoData.config.apply {
            id = ruleDataBaseDao.ruleOtherConfigDao.queryIdByRUID(ruleInfoData.rule.rUid)
        })
    }

    /**
     * 删除规则并删除有关于该规则的数据。
     * @param rUid String
     */
    suspend fun removeRule(rUid: String) {
        if (ruleDataBaseDao.ruleDao.queryLockByRUid(rUid)) return
        ruleDataBaseDao.ruleDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleRangeDao.deleteByRUidAll(rUid)
        ruleDataBaseDao.ruleEventDao.deleteByRUidAll(rUid)
        ruleDataBaseDao.ruleOutputDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleRemoveActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleShareActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleClickNotificationActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleFixedActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleTipActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleCopyActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleClickButtonActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleOpenAppActionConfigDao.deleteByRUidAll(rUid)
        ruleDataBaseDao.ruleBroadcastActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleBarrageActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleRingtoneActionConfigDao.apply {
            try {
                val path = queryPathByRUid(rUid)
                if (path.isNotEmpty()) File(path).delete()
                deleteByRUid(rUid)
            } catch (_: Exception) {
            }
        }
        ruleDataBaseDao.ruleVibrationActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleShareToAppActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleShareToServerActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.rulePopupActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleEasyShareActionConfigDao.deleteByRUidAll(rUid)
        ruleDataBaseDao.ruleStartShortcutActionConfigDao.deleteByRUidAll(rUid)
        ruleDataBaseDao.ruleTestNotificationDao.deleteByRUidAll(rUid)
        ruleDataBaseDao.ruleSaveActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleToastActionConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleActionSettingsDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleOtherConfigDao.deleteByRUid(rUid)
        ruleDataBaseDao.shareToServerLogDao.deleteByRUidAll(rUid)
        notificationDataBaseDao.notificationUseRuleDao.deleteByRUid(rUid)
        ruleDataBaseDao.ruleWithPackageDao.deleteByRUidAll(rUid)
    }

    /**
     * 保持导入的规则，如果规则RUid存在就返回RuleImportAndExport.FAIL，如果没有就导入规则并且返回RuleImportAndExport.SUCCESS。
     *
     * @param ruleInfoData RuleInfoData
     * @return RuleImportAndExport
     */
    suspend fun saveImportRule(ruleInfoData: RuleInfoData) = try {
        val ruleId = ruleDataBaseDao.ruleDao.queryIdByRUid(ruleInfoData.rule.rUid)
        if (ruleId == null) {
            saveRule(ruleInfoData)
            RuleImportAndExport.SUCCESS
        } else {
            updateRule(ruleInfoData.apply {
                rule.id = ruleId
            })
            RuleImportAndExport.SUCCESS
        }
    } catch (_: Exception) {
        RuleImportAndExport.FAIL
    }

    /**
     * 删除所有数据并删除于规则有关的数据。
     */
    suspend fun deleteAll() {
        ruleDataBaseDao.ruleDao.deleteAll()
        ruleDataBaseDao.ruleRangeDao.deleteAll()
        ruleDataBaseDao.ruleEventDao.deleteAll()
        ruleDataBaseDao.ruleOutputDao.deleteAll()
        ruleDataBaseDao.ruleRemoveActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleShareActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleClickNotificationActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleFixedActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleTipActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleCopyActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleClickButtonActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleOpenAppActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleBroadcastActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleBroadcastActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleRingtoneActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleVibrationActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleShareToAppActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleShareToServerActionConfigDao.deleteAll()
        ruleDataBaseDao.rulePopupActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleEasyShareActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleStartShortcutActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleSaveActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleToastActionConfigDao.deleteAll()
        ruleDataBaseDao.ruleTestNotificationDao.deleteAll()
        ruleDataBaseDao.ruleActionSettingsDao.deleteAll()
        ruleDataBaseDao.ruleOtherConfigDao.deleteAll()
        ruleDataBaseDao.shareToServerLogDao.deleteAll()
        ruleDataBaseDao.ruleErrorDao.deleteAll()
        ruleDataBaseDao.ruleWithPackageDao.deleteAll()
        File("${MyApplication.myContext.filesDir.path}/audio").listFiles()?.forEach {
            it.delete()
        }
    }

    /**
     * 查询没有使用到铃声数据。
     * @return MutableList<File>
     */
    suspend fun queryRingtoneUseFilesByList(): MutableList<File> {
        val path = mutableListOf<File>()
        val files = mutableListOf<File>()

        ruleDataBaseDao.ruleEventDao.queryEventByRUID(RuleEventData.CUSTOM_RINGTONE).forEach {
            path.add(File(ruleDataBaseDao.ruleRingtoneActionConfigDao.queryRUidByModule(it).path))
        }
        try {
            File("${MyApplication.myContext.filesDir.path}/audio").listFiles()?.forEach {
                if (!path.contains(it)) files.add(it)
            }
        } catch (_: NullPointerException) {

        }
        return files
    }

    /**
     * 删除选择的规则。
     * @param deleteRule MutableList<Long>
     */
    suspend fun deleteSelectRule(deleteRule: MutableList<Long>) {
        deleteRule.forEach {
            removeRule(ruleDataBaseDao.ruleDao.queryIdByRUid(it))
        }
    }

    /**
     * 清理无用的信息。
     * @param ruleInfoData RuleInfoData
     */
    private fun cleanUselessData(ruleInfoData: RuleInfoData) {
        val rule = ruleInfoData.rule
        val events = mutableListOf<Short>()
        val ranges = mutableListOf<Short>().apply {
            for (range in ruleInfoData.ranges) {
                add(range.range)
            }
        }

        /**
         * 如果等于模糊匹配就清理自定义匹配的规则数据。
         */
        if (rule.ruleMatchType == 0) {
            clearRuleText(rule, false)
            ruleInfoData.ranges = listOf()
        } else {
            when (ranges.size) {
                0 -> clearRuleText(rule)
                1 -> when (ranges[0]) {
                    RuleRangeData.TITLE -> clearRuleText(rule, clearTitle = false)
                    RuleRangeData.SUB_TITLE -> clearRuleText(rule, clearSubTitle = false)
                    RuleRangeData.CONTENT -> clearRuleText(rule, clearContent = false)
                    RuleRangeData.BUTTON -> clearRuleText(rule, clearButton = false)
                    else -> clearRuleText(rule)
                }

                2 -> {
                    if (
                        ranges.contains(RuleRangeData.TITLE) &&
                        ranges.contains(RuleRangeData.SUB_TITLE)
                    ) clearRuleText(rule, clearTitle = false, clearSubTitle = false)

                    if (
                        ranges.contains(RuleRangeData.TITLE) &&
                        ranges.contains(RuleRangeData.CONTENT)
                    ) clearRuleText(rule, clearTitle = false, clearContent = false)

                    if (
                        ranges.contains(RuleRangeData.TITLE) &&
                        ranges.contains(RuleRangeData.BUTTON)
                    ) clearRuleText(rule, clearTitle = false, clearButton = false)

                    if (
                        ranges.contains(RuleRangeData.SUB_TITLE) &&
                        ranges.contains(RuleRangeData.CONTENT)
                    ) clearRuleText(rule, clearSubTitle = false, clearContent = false)

                    if (
                        ranges.contains(RuleRangeData.SUB_TITLE) &&
                        ranges.contains(RuleRangeData.BUTTON)
                    ) clearRuleText(rule, clearSubTitle = false, clearButton = false)

                    if (
                        ranges.contains(RuleRangeData.CONTENT) &&
                        ranges.contains(RuleRangeData.BUTTON)
                    ) clearRuleText(rule, clearContent = false, clearButton = false)
                }

                3 -> {

                    if (
                        ranges.contains(RuleRangeData.TITLE) &&
                        ranges.contains(RuleRangeData.SUB_TITLE) &&
                        ranges.contains(RuleRangeData.CONTENT)
                    ) clearRuleText(
                        rule,
                        clearTitle = false,
                        clearSubTitle = false,
                        clearContent = false
                    )

                    if (
                        ranges.contains(RuleRangeData.TITLE) &&
                        ranges.contains(RuleRangeData.SUB_TITLE) &&
                        ranges.contains(RuleRangeData.BUTTON)
                    ) clearRuleText(
                        rule,
                        clearTitle = false,
                        clearSubTitle = false,
                        clearButton = false
                    )

                    if (
                        ranges.contains(RuleRangeData.TITLE) &&
                        ranges.contains(RuleRangeData.CONTENT) &&
                        ranges.contains(RuleRangeData.BUTTON)
                    ) clearRuleText(
                        rule,
                        clearTitle = false,
                        clearContent = false,
                        clearButton = false
                    )

                }

                else -> clearRuleText(
                    rule,
                    clearTitle = false,
                    clearSubTitle = false,
                    clearContent = false,
                    clearButton = false
                )
            }
        }

        ruleInfoData.event.forEach {
            events.add(it.event)
        }

        if (!events.contains(RuleEventData.REMOVE_NOTIFICATION)) ruleInfoData.remove = null

        if (!events.contains(RuleEventData.CLICKED_NOTIFICATION)) ruleInfoData.click = null

        if (!events.contains(RuleEventData.FIXED_NOTIFICATION)) ruleInfoData.fixed = null

        if (!events.contains(RuleEventData.TIP_NOTIFICATION)) ruleInfoData.tip = null

        if (!events.contains(RuleEventData.COPY_NOTIFICATION)) ruleInfoData.copy = null

        if (!events.contains(RuleEventData.CLICKED_NOTIFICATION_BUTTON)) ruleInfoData.button = null

        if (!events.contains(RuleEventData.OPEN_PAGES)) ruleInfoData.page = null
        ruleInfoData.page?.let {
            if (it.activity.isEmpty() || it.packageName.isEmpty()) {
                ruleInfoData.page = null
            }
        }

        if (!events.contains(RuleEventData.BROADCAST_NOTIFICATION)) ruleInfoData.broadcast = null

        if (!events.contains(RuleEventData.BARRAGE_NOTIFICATION)) ruleInfoData.barrage = null

        if (!events.contains(RuleEventData.CUSTOM_RINGTONE)) ruleInfoData.ringtone = null

        if (!events.contains(RuleEventData.CUSTOM_VIBRATION)) ruleInfoData.vibration = null

        if (!events.contains(RuleEventData.SHARE_TO_APP)) ruleInfoData.app = null


        if (!events.contains(RuleEventData.POPUP_NOTIFICATION)) ruleInfoData.popup = null

        if (!events.contains(RuleEventData.EASY_SHARE)) ruleInfoData.easy = null
        ruleInfoData.easy?.let {
            if (it.activity.isEmpty() || it.packageName.isEmpty()) {
                ruleInfoData.easy = null
            }
        }

        if (!events.contains(RuleEventData.START_SHORTCUT)) ruleInfoData.shortcut = null
        ruleInfoData.shortcut?.let {
            if (it.activity.isEmpty() || it.packageName.isEmpty()) {
                ruleInfoData.shortcut = null
            }
        }
    }

    /**
     * 清理规则多余的内容。
     * 如果等于false表示该字段不会清理。
     *
     * @param rule RuleModel
     * @param clearNotification Boolean
     * @param clearTitle Boolean
     * @param clearSubTitle Boolean
     * @param clearContent Boolean
     * @param clearButton Boolean
     */
    private fun clearRuleText(
        rule: RuleModel,
        clearNotification: Boolean = true,
        clearTitle: Boolean = true,
        clearSubTitle: Boolean = true,
        clearContent: Boolean = true,
        clearButton: Boolean = true
    ) {
        if (clearNotification) rule.ruleNotification = ""
        if (clearTitle) rule.ruleTitle = ""
        if (clearSubTitle) rule.ruleSubTitle = ""
        if (clearContent) rule.ruleContent = ""
        if (clearButton) rule.ruleButton = ""
    }

    /**
     * 复制规则。
     * @param rUid String
     */
    suspend fun copyRule(rUid: String) {
        val rule = ruleDataBaseDao.ruleDao.queryRUidByRule(rUid) ?: return
        val ruleInfoData = rule.toRuleInfoData()
        val newRUid = UUID.randomUUID().toString()

        for (packageId in ruleDataBaseDao.ruleWithPackageDao.queryPackageIdsByRuId(rUid)) {
            ruleDataBaseDao.ruleWithPackageDao.insert(
                RuleWithPackageModel(
                    rUid = newRUid,
                    packageId = packageId,
                    packageGroupId = 0
                )
            )
        }

        ruleInfoData.rule.runCount = ruleInfoData.rule.runRandomCount
        ruleInfoData.rule.runCountFail = RuleActionSettingsModel.buildFailCount(
            ruleInfoData.rule.runRandomCountFail,
            ruleInfoData.rule.runRandomCount
        )
        ruleInfoData.rule.apply {
            id = 0
            this.rUid = newRUid
        }
        for (range in ruleInfoData.ranges) {
            range.id = 0
            range.rUid = newRUid
        }
        for (event in ruleInfoData.event) {
            event.id = 0
            event.rUid = newRUid
        }
        ruleInfoData.output.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.remove?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.share?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.click?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.fixed?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.tip?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.copy?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.button?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.page?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.broadcast?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.barrage?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.ringtone?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.vibration?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.app?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.popup?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.easy?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.shortcut?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.save?.apply {
            id = 0
            this.rUid = newRUid
        }
        ruleInfoData.toast?.apply {
            id = 0
            this.rUid = newRUid
        }
        for (testNotification in ruleInfoData.testNotification) {
            testNotification.id = 0
            testNotification.rUid = newRUid
        }
        for (actionSetting in ruleInfoData.actionSettings) {
            actionSetting.id = 0
            actionSetting.rUid = newRUid
        }
        ruleInfoData.config.apply {
            id = 0
            this.rUid = newRUid
        }
        saveRule(ruleInfoData)
    }

    /**
     * 根据packageId查询出能够使用的规则。
     * @param packageId Int
     * @return MutableListOf<FilterRuleData>
     */
    suspend fun queryRulesByPackageId(packageId: Int) = mutableListOf<FilterRuleData>().apply {
        val rUids = mutableSetOf<String>()
        rUids.addAll(ruleDataBaseDao.ruleWithPackageDao.queryRuIdsByPackageIdUse(packageId))
        for (ruleWithPackageModel in ruleDataBaseDao.ruleWithPackageDao.queryRuIdsByPackageIdNotUse()) {
            if (packageId != ruleWithPackageModel.packageId) {
                rUids.add(ruleWithPackageModel.rUid)
            }
        }
        rUids.addAll(ruleDataBaseDao.ruleWithPackageDao.queryRuIdsByAllPackageIdUse())

        val tempRules = mutableMapOf<Int, List<FilterRuleData>>()
        tempRules[Int.MAX_VALUE] = listOf()
        for (rule in ruleDataBaseDao.ruleDao.queryRulesByRuIdsUse(rUids.toList())) {
            val filterRuleData = rule.toRuleInfoData().toFilterRuleData()

            if (filterRuleData.config.isEmpty()) {
                tempRules[Int.MAX_VALUE] = mutableListOf<FilterRuleData>().apply {
                    addAll(tempRules[Int.MAX_VALUE] ?: listOf())
                    add(filterRuleData)
                }
                continue
            }

            val config = Gson().fromJson(filterRuleData.config, RuleConfig::class.java)

            val sort = config.sort.filter { it.packageId == packageId }
            if (sort.isNotEmpty()) {
                val key = sort[0].sort
                if (!tempRules.containsKey(key)) {
                    tempRules[key] = listOf()
                }
                tempRules[key] = mutableListOf<FilterRuleData>().apply {
                    addAll(tempRules[key] ?: listOf())
                    add(filterRuleData)
                }
            } else {
                tempRules[Int.MAX_VALUE] = mutableListOf<FilterRuleData>().apply {
                    addAll(tempRules[Int.MAX_VALUE] ?: listOf())
                    add(filterRuleData)
                }
            }
        }

        for (key in tempRules.keys.sorted()) {
            addAll((tempRules[key] ?: listOf()))
        }
    }
}