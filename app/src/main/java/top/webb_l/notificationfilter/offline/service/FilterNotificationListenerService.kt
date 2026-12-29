package top.webb_l.notificationfilter.offline.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.PendingIntent
import android.content.*
import android.os.Build
import android.os.IBinder
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.myContext
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationHistoryUtils
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.MyApplication.Companion.taskDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.textToSpeechUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.export_and_import.FilterRuleData
import top.webb_l.notificationfilter.offline.model.notifications.NotificationUseRuleModel
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.model.rules.actions.RuleActionSettingsModel
import top.webb_l.notificationfilter.offline.receiver.ScreenBroadcastReceiver
import top.webb_l.notificationfilter.offline.repository.local.NotificationRepository
import top.webb_l.notificationfilter.offline.repository.local.PackageRepository
import top.webb_l.notificationfilter.offline.repository.local.RuleRepository
import top.webb_l.notificationfilter.offline.ui.activity.local.notifications.NotificationActivity
import top.webb_l.notificationfilter.offline.utils.RuleMatchUtils
import top.webb_l.notificationfilter.offline.utils.TasksUtils
import top.webb_l.notificationfilter.offline.utils.rule.RuleBroadcastModeUtils
import top.webb_l.notificationfilter.offline.utils.rule.action.*
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.concurrent.thread

class FilterNotificationListenerService : NotificationListenerService() {
    private val sharedPreference = sharedPreferenceUtils.shared
    private val screenBroadcastReceiver by lazy {
        ScreenBroadcastReceiver()
    }
    private lateinit var notificationTotal: NotificationCompat.Builder
    private val notificationTotalList = mutableListOf<String>()

    private val mainScope = MainScope()

    companion object {
        // 规则播报模式
        private val _ruleBroadcastMode = MutableStateFlow(
            sharedPreferenceUtils.shared.getBoolean(
                "ruleBroadcastModeStatus",
                false
            )
        )
        val ruleBroadcastMode = _ruleBroadcastMode.asStateFlow()

        fun setRuleBroadcastMode(ruleBroadcastMode: Boolean) {
            _ruleBroadcastMode.value = ruleBroadcastMode
            sharedPreferenceUtils.edit
                .putBoolean("ruleBroadcastModeStatus", ruleBroadcastMode)
                .apply()
        }

        val notificationIntent = HashMap<Long, StatusBarNotification>()
        var shareNotification = 0
        var fixedNotification = 0
        var tipNotification = 0

        lateinit var playRingtoneBinder: PlayRingtoneService.PlayRingtoneBinder
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                Log.e("TAG", "onServiceConnected: 自定义铃声服务启动")
                playRingtoneBinder = service as PlayRingtoneService.PlayRingtoneBinder
            }

            override fun onServiceDisconnected(name: ComponentName?) {}
        }
        var activeNotifications: Array<out StatusBarNotification>? = null
        var snoozedNotifications: Array<out StatusBarNotification>? = null
        private var notification: FilterNotificationListenerService? = null

        fun snoozeNotification(key: String, time: Long) {
            notification?.snoozeNotification(key, time)
            updateSleepStatusData()
        }

        fun cancelNotification(key: String) {
            notification?.cancelNotification(key)
        }

        fun unSnoozeNotification(key: String, time: Long) {
            notification?.snoozeNotification(key, time)
            updateSleepStatusData()
        }

        /**
         * 过滤旧的通知。
         */
        fun filterOldNotification() {
            thread {
                notification?.activeNotifications?.forEach {
                    notification?.onNotificationPosted(it)
                }
            }
        }

        /**
         * 更新固定通知列表数据.
         */
        private fun updateSleepStatusData() {
            try {
                activeNotifications = notification?.activeNotifications
                snoozedNotifications = notification?.snoozedNotifications
            } catch (_: SecurityException) {
            }
        }
    }

    private var isEndRules = false
    private val removeActionUtils by lazy { RuleRemoveActionUtils(applicationContext) }
    private val shareActionUtils by lazy { RuleShareActionUtils(applicationContext, this) }
    private val clickNotificationActionUtils by lazy {
        RuleClickNotificationActionUtils(
            applicationContext
        )
    }
    private val fixedActionUtils by lazy { RuleFixedActionUtils(applicationContext) }
    private val tipActionUtils by lazy { RuleTipActionUtils(applicationContext) }
    private val copyActionUtils by lazy { RuleCopyActionUtils(applicationContext) }
    private val clickButtonActionUtils by lazy { RuleClickButtonActionUtils(applicationContext) }
    private val openPageActionUtils by lazy { RuleOpenPageActionUtils(applicationContext) }
    private val broadcastActionUtils by lazy { RuleBroadcastActionUtils() }
    private val barrageActionUtils by lazy { RuleBarrageActionUtils(applicationContext) }
    private val ringtoneActionUtils by lazy { RuleRingtoneActionUtils(applicationContext) }
    private val vibrationActionUtils by lazy { RuleVibrationActionUtils(applicationContext) }
    private val shareToAppActionUtils by lazy { RuleShareToAppActionUtils(applicationContext) }
    private val popupActionUtils by lazy { RulePopupActionUtils(applicationContext) }
    private val easyShareActionUtils by lazy { RuleEasyShareActionUtils(applicationContext) }
    private val shortcutActionUtils by lazy { RuleShortcutActionUtils(applicationContext) }
    private val saveActionUtils by lazy { RuleSaveActionUtils(applicationContext) }
    private val toastActionUtils by lazy { RuleToastActionUtils(applicationContext) }
    private val openWidgetActionUtils by lazy { RuleOpenWidgetActionUtils(applicationContext) }

    /**
     * 监听用户设备新增的通知
     * @param sbn StatusBarNotification
     */
    @SuppressLint("SetTextI18n", "ObsoleteSdkInt")
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
//        if (filterServerCount > 1) return
        MyApplication.serviceStatus.value = true
        sbn ?: return
        // 如果通知是转发通知就自动移除通知。
        if (shareActionUtils.delayRemove.containsKey(sbn.id)) {
            val second = shareActionUtils.delayRemove[sbn.id] ?: 0
            mainScope.launch {
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                    if (sbn.notification.channelId == "notification_channel_share_notification") {
//                        delay(second * 1000L)
//                        cancelNotification(sbn.key)
//                    }
//                } else {
//                    if (sbn.key!!.indexOf("notification_channel_share_notification") != -1) {
//                        delay(second * 1000L)
//                        cancelNotification(sbn.key)
//                    }
//                }
                delay(second * 1000L)
                cancelNotification(sbn.key)
                shareActionUtils.delayRemove.remove(sbn.id)
                cancel()
            }
        }
        if (shareActionUtils.followType.containsKey(sbn.id)) {
            shareActionUtils.followType[sbn.id]?.key = sbn.key
        }

        val notification = sbn.notification
        var packageName = sbn.packageName

        var uid = try {
            sbn.key.split("|")[0].toInt()
        } catch (_: Exception) {
            0
        }
        var channelId: String = (notification.channelId ?: "")
        // 如果发布通知的包名是本应用就结束执行下面的代码。
        if (packageName == applicationContext.packageName) {
            if (channelId != "notification_channel_test") {
                return
            } else {
                if (notification.contentView == null) {
                    return
                }
                Log.e("TAG", "onNotificationPosted: ${notification.contentView}")
                val notificationTestRule = notification.contentView.apply(
                    applicationContext,
                    null
                ) as ViewGroup

                channelId =
                    notificationTestRule.findViewById<TextView>(R.id.channelId).text.toString()
                packageName =
                    notificationTestRule.findViewById<TextView>(R.id.packageName).text.toString()
                uid =
                    notificationTestRule.findViewById<TextView>(R.id.uid).text.toString().toInt()
            }
        }
        mainScope.launch {
            try {
                val packageModel =
                    PackageRepository.queryPackageByPackageNameUid(packageName, uid, packageManager)

                // 获取应用ID
                val packageId = packageModel.id

                val source = notificationHistoryUtils.save(
                    packageModel.packageName,
                    statusBarNotificationToString(sbn)
                )

                val notificationInfo =
                    NotificationRepository.getNotificationInfo(
                        applicationContext,
                        packageModel.packageName,
                        packageModel.isRecordNotification,
                        sbn
                    )

                updateSleepStatusData()

                // 如果标题和内容都为空就不执行下面的代码。
                if (
                    (notificationInfo.title.isEmpty() && notificationInfo.content.isEmpty()) ||
                    (notificationInfo.title == "GroupSummary" || notificationInfo.content == "GroupSummary") ||
                    notificationInfo.content == "点按即可了解详情或停止应用。"
                ) {
                    cancel()
                    return@launch
                }

                isEndRules = false

                // 判断该应用是否是不保存通知。如果是就删除通知。
                val notificationId = if (packageModel.isRecordNotification)
                    NotificationRepository.saveNotification(
                        packageId,
                        notificationInfo,
                        source,
                    ) else 0L

                val packageChannels =
                    if (packageModel.channels.isEmpty())
                        listOf()
                    else
                        packageModel.channels.split(", ")

                // 判断渠道是否存在如果不存在就添加渠道
                if (
                    channelId.isNotEmpty() &&
                    !packageChannels.contains(channelId)
                ) {
                    val temp = mutableSetOf<String>()
                    temp.addAll(packageChannels)
                    temp.add(channelId)
                    val tempString = temp.toString()
                    packageModel.channels = tempString.substring(1, tempString.length - 1)
                    packageDataBaseDao.packageDao.updatePackage(packageModel)
                    temp.clear()
                }

                // 保存通知
                notificationIntent[notificationId] = sbn

                // 获取某个应用所有规则
                val rules = RuleRepository.queryRulesByPackageId(packageId)
                // 判断规则是否为空
                if (rules.isNotEmpty()) {
                    matchNotification(
                        rules,
                        notificationId,
                        notificationInfo,
                        packageName,
                        channelId,
                        sbn
                    )
                }
            } catch (_: Exception) {
                cancel()
            }
        }
        super.onNotificationPosted(sbn)
    }

    /**
     * 监听用户设备移除的通知
     * @param sbn StatusBarNotification
     */
    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        MyApplication.serviceStatus.value = true
        // 监听用户设备移除的通知
        try {
            if (sbn != null) {
                FilterNotificationListenerService.activeNotifications = activeNotifications
                if (sbn.isOngoing) FilterNotificationListenerService.snoozedNotifications =
                    snoozedNotifications

                if (shareActionUtils.followType.containsKey(sbn.id)) {
                    if (shareActionUtils.followType[sbn.id]!!.type == 0) {
                        cancelNotification(shareActionUtils.followType[sbn.id]!!.key)
                        shareActionUtils.followType.remove(sbn.id)
                    }
                }
            }
        } catch (_: Exception) {
        }
        super.onNotificationRemoved(sbn)
    }

    /**
     * 匹配通知
     * @param rules List<FilterRuleData>
     * @param notificationId Long
     * @param notificationInfo SimpleStatusBarNotification
     * @param packageName String
     * @param channelId String
     * @param sbn StatusBarNotification
     */
    @SuppressLint("SimpleDateFormat")
    private suspend fun matchNotification(
        rules: List<FilterRuleData>,
        notificationId: Long,
        notificationInfo: SimpleStatusBarNotification,
        packageName: String,
        channelId: String,
        sbn: StatusBarNotification
    ) {
        var isFilter = false
        // 判断通知是否和可以执行。
        for (ruleData in rules) {
            if (isEndRules) return
            // 随机执行
            var isContinue = false
            val runCountFail = ruleData.rule.runCountFail.split(", ")
            if (runCountFail.contains(ruleData.rule.runCount.toString())) {
                val runCountFailString =
                    runCountFail.toMutableList().apply {
                        remove(ruleData.rule.runCount.toString())
                    }.toString()
                ruleData.rule.runCountFail =
                    runCountFailString.substring(1, runCountFailString.length - 1)
                isContinue = true
            }
            ruleData.rule.runCount--
            if (ruleData.rule.runCount < 0) {
                ruleData.rule.runCount = ruleData.rule.runRandomCount
                ruleData.rule.runCountFail = RuleActionSettingsModel.buildFailCount(
                    ruleData.rule.runRandomCountFail,
                    ruleData.rule.runRandomCount
                )
            }
            ruleDataBaseDao.ruleDao.update(ruleData.rule)
            if (isContinue) continue

            // 检测执行日期
            if (ruleData.rule.runDateRanges.isNotEmpty()) {
                if (
                    !ruleData.rule.runDateRanges.split(", ")
                        .map { it.toInt() }
                        .contains(LocalDateTime.now().dayOfWeek.value - 1)
                ) continue
            }

            // 判断规则是否存在执行时间段，如果有就判断是否在这个时间段。
            val runTimeRanges = ruleData.rule.runTimeRanges
            if (runTimeRanges.isNotEmpty()) {
                val timeRegex =
                    Regex("(20|21|22|23|[0-1]\\d):([0-5]\\d)-(20|21|22|23|[0-1]\\d):([0-5]\\d)")
                for (matchResult in timeRegex.findAll(runTimeRanges)) {
                    val runTimeRange = matchResult.value
                    if (runTimeRange.isEmpty()) continue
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
                        Log.e("TAG", "filterNotification: $startTime, $endTime, $nowTime")
                        isFilter = RuleMatchUtils.checkIfItMatches(
                            ruleData,
                            notificationInfo.title,
                            notificationInfo.subtitle,
                            notificationInfo.content,
                            notificationInfo.buttons.map {
                                it.title
                            },
                            channelId
                        )
                        break
                    }

                }
            } else {
                isFilter = RuleMatchUtils.checkIfItMatches(
                    ruleData,
                    notificationInfo.title,
                    notificationInfo.subtitle,
                    notificationInfo.content,
                    notificationInfo.buttons.map {
                        it.title
                    },
                    channelId
                )
            }


            if (isFilter) {
                if (notificationTotalList.size > 5) notificationTotalList.removeAt(0)
                val tempNotificationTotal = notificationTotalList.filter {
                    it.indexOf(" - ${ruleData.rule.ruleName}") != -1
                }
                val notificationTotalIndex =
                    notificationTotalList.indexOf(if (tempNotificationTotal.isNotEmpty()) tempNotificationTotal[0] else "false")

                if (notificationTotalIndex != -1) {
                    notificationTotalList[notificationTotalIndex] =
                        "${LocalTime.now().hour}:${LocalTime.now().minute}:${LocalTime.now().second} - ${ruleData.rule.ruleName}"
                } else {
                    notificationTotalList.add(
                        "${LocalTime.now().hour}:${LocalTime.now().minute}:${LocalTime.now().second} - ${ruleData.rule.ruleName}"
                    )
                }

                updateNotification()

                if (!notificationDataBaseDao.notificationDao.queryFilterById(notificationId)) {
                    notificationDataBaseDao.notificationDao.updateNotificationFilterStatus(
                        true,
                        notificationId
                    )
                }

                taskDataBaseDao.taskDao.queryTaskByRuId(ruleData.rule.rUid)?.let {
                    TasksUtils.exec(it)
                }
                // 保存过滤通知的规则信息
                notificationDataBaseDao.notificationUseRuleDao.insert(
                    NotificationUseRuleModel(
                        notificationId = notificationId,
                        rUid = ruleData.rule.rUid
                    )
                )
                runRuleActionSettings(
                    ruleData.event,
                    notificationInfo,
                    sbn,
                    notificationId,
                    packageName,
                    ruleData,
                )
            }
        }
    }

    /**
     * 执行用户设置动作。
     * @param events List<Short>
     * @param sbn StatusBarNotification
     * @param notificationId Long
     * @param packageName String
     * @param ruleData FilterRuleData
     * @param ruleData FilterRuleData
     */
    @SuppressLint("SimpleDateFormat")
    private suspend fun runRuleActionSettings(
        events: List<Short>,
        notificationInfo: SimpleStatusBarNotification,
        sbn: StatusBarNotification,
        notificationId: Long,
        packageName: String,
        ruleData: FilterRuleData
    ) {
        if (events.isEmpty() || events.contains(RuleEventData.NONE)) return
        for (actionSetting in ruleData.actionSettings) {
            // 判断屏幕状态。
            if (!actionSetting.checkScreenType()) continue
            // 随机执行
            var isContinue = false
            val runCountFail = actionSetting.runCountFail.split(", ")
            if (runCountFail.contains(actionSetting.runCount.toString())) {
                val runCountFailString =
                    runCountFail.toMutableList().apply {
                        remove(actionSetting.runCount.toString())
                    }.toString()
                actionSetting.runCountFail =
                    runCountFailString.substring(1, runCountFailString.length - 1)
                isContinue = true
            }
            actionSetting.runCount--
            if (actionSetting.runCount < 0) {
                actionSetting.runCount = actionSetting.runRandomCount
                actionSetting.runCountFail = RuleActionSettingsModel.buildFailCount(
                    actionSetting.runRandomCountFail,
                    actionSetting.runRandomCount
                )
            }
            ruleDataBaseDao.ruleActionSettingsDao.update(actionSetting)

            // 检测执行日期
            if (actionSetting.runDateRanges.isNotEmpty()) {
                if (
                    !actionSetting.runDateRanges.split(", ").map { it.toInt() }
                        .contains(LocalDateTime.now().dayOfWeek.value - 1)
                ) continue
            }

            // 检测执行时间段
            var isRunTimeRange = true
            if (actionSetting.runTimeRanges.isNotEmpty()) {
                val timeRegex =
                    Regex("(20|21|22|23|[0-1]\\d):([0-5]\\d)-(20|21|22|23|[0-1]\\d):([0-5]\\d)")
                for (matchResult in timeRegex.findAll(actionSetting.runTimeRanges)) {
                    val runTimeRange = matchResult.value
                    if (runTimeRange.isEmpty()) continue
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
                        Log.e("TAG", "filterNotification: $startTime, $endTime, $nowTime")
                        isRunTimeRange = false
                        break
                    }
                }
            } else {
                isRunTimeRange = false
            }

            if (isRunTimeRange) continue

            delay(actionSetting.delay * 1000L)

            if (!actionSetting.isFailedExec && isContinue || actionSetting.isFailedExec && isContinue)
                continue

            delay(ruleData.rule.delayRun * 1000L)

            val event =
                if (_ruleBroadcastMode.value) RuleBroadcastModeUtils.replaceEvent(actionSetting.event) else actionSetting.event

            MainScope().launch {
                runEvent(
                    event,
                    if (_ruleBroadcastMode.value)
                        RuleBroadcastModeUtils.settingBroadcast(
                            applicationContext,
                            actionSetting.event,
                            ruleData
                        )
                    else
                        ruleData,
                    sbn,
                    packageName,
                    notificationInfo,
                    notificationId
                )

            }
            if (actionSetting.isFailedExec && !isContinue) break
        }
    }

    /**
     * 执行规则
     * @param event Short
     * @param ruleData FilterRuleData
     * @param sbn StatusBarNotification
     * @param packageName String
     * @param notificationId Long
     */
    private suspend fun runEvent(
        event: Short,
        ruleData: FilterRuleData,
        sbn: StatusBarNotification,
        packageName: String,
        notificationInfo: SimpleStatusBarNotification,
        notificationId: Long
    ) {
        when (event) {
            RuleEventData.REMOVE_NOTIFICATION -> removeActionUtils.runAction(
                ruleData,
                notificationId,
                this,
                notificationInfo,
                sbn,
            )

            RuleEventData.SHARE_NOTIFICATION -> shareActionUtils.runAction(
                packageName,
                notificationId,
                notificationInfo,
                ruleData,
                sbn.notification.getLargeIcon() ?: null
            )

            RuleEventData.CLICKED_NOTIFICATION -> clickNotificationActionUtils.runAction(
                ruleData.rule.rUid,
                ruleData.click,
                sbn,
                notificationId,
                notificationInfo,
                ruleData.output,
                packageName
            )

            RuleEventData.END_RULES -> isEndRules = true
            RuleEventData.FIXED_NOTIFICATION -> fixedActionUtils.runAction(
                packageName,
                sbn.notification,
                notificationId,
                sbn.id,
                ruleData.output,
                ruleData.fixed,
                notificationInfo,
            )

            RuleEventData.TIP_NOTIFICATION -> tipActionUtils.runAction(
                packageName,
                sbn.notification,
                notificationId,
                sbn.id,
                ruleData.output,
                ruleData.tip,
                notificationInfo,
            )

            RuleEventData.COPY_NOTIFICATION -> copyActionUtils.runAction(
                ruleData.copy,
                ruleData.output,
                notificationInfo,
                packageName,
            )

            RuleEventData.CLICKED_NOTIFICATION_BUTTON -> ruleData.button?.let {
                clickButtonActionUtils.runAction(
                    ruleData.rule.rUid,
                    it,
                    notificationId,
                    sbn.notification.actions,
                    ruleData.output,
                    notificationInfo,
                    packageName
                )
            }

            RuleEventData.OPEN_PAGES -> ruleData.page?.let {
                openPageActionUtils.runAction(
                    ruleData.rule.rUid,
                    notificationId,
                    it,
                    ruleData.output,
                    notificationInfo,
                    packageName
                )
            }

            RuleEventData.BROADCAST_NOTIFICATION -> broadcastActionUtils.runAction(
                ruleData.broadcast,
                ruleData.output,
                notificationInfo,
                packageName
            )

            RuleEventData.BARRAGE_NOTIFICATION -> barrageActionUtils.runAction(
                ruleData.rule.rUid,
                ruleData.barrage,
                ruleData.output,
                notificationId,
                packageName,
                notificationInfo,
            )

            RuleEventData.CUSTOM_RINGTONE -> ruleData.ringtone?.let {
                ringtoneActionUtils.runAction(
                    ruleData.rule.rUid,
                    notificationId,
                    it
                )
            }

            RuleEventData.CUSTOM_VIBRATION -> ruleData.vibration?.let {
                vibrationActionUtils.runAction(
                    ruleData.rule.rUid,
                    notificationId,
                    it
                )
            }

            RuleEventData.SHARE_TO_APP -> ruleData.app?.let {
                shareToAppActionUtils.runAction(
                    ruleData.rule.rUid,
                    notificationId,
                    notificationInfo,
                    it,
                    ruleData.output,
                    packageName
                )
            }

            RuleEventData.POPUP_NOTIFICATION -> popupActionUtils.runAction(
                ruleData.rule.rUid,
                ruleData.output,
                ruleData.popup,
                notificationId,
                notificationInfo,
                packageName,
                sbn,
            )

            RuleEventData.EASY_SHARE -> ruleData.easy?.let {
                easyShareActionUtils.runAction(
                    ruleData.rule.rUid,
                    notificationId,
                    it,
                    ruleData.output,
                    notificationInfo,
                    packageName
                )
            }

            RuleEventData.START_SHORTCUT -> ruleData.shortcut?.let {
                shortcutActionUtils.runAction(
                    ruleData.rule.rUid,
                    notificationId,
                    it,
                    ruleData.output,
                    notificationInfo,
                    packageName
                )
            }

            RuleEventData.SAVE_NOTIFICATION -> saveActionUtils.runAction(
                ruleData.rule.rUid,
                notificationId,
                ruleData.save,
                ruleData.output,
                notificationInfo,
                packageName
            )

            RuleEventData.TOAST_NOTIFICATION -> toastActionUtils.runAction(
                ruleData.rule.rUid,
                notificationId,
                ruleData.toast,
                ruleData.output,
                notificationInfo,
                packageName
            )

            RuleEventData.OPEN_WIDGET -> ruleData.openWidget?.let {
                openWidgetActionUtils.runAction(
                    ruleData.rule.rUid,
                    notificationId,
                    it
                )
            }
        }
    }

    /**
     * 开启通知监听.
     */
    override fun onListenerConnected() {
        notificationTotal.setContentTitle(getString(R.string.listener_notification_status_start))
        MyApplication.filterServerCount++
        updateNotification()

        MyApplication.serviceStatus.value = true
        updateSleepStatusData()
        super.onListenerConnected()
    }

    /**
     * 关闭通知监听.
     */
    override fun onListenerDisconnected() {
        notificationTotal.setContentTitle(getString(R.string.listener_notification_status_end))
        MyApplication.filterServerCount--
        updateNotification()

        MyApplication.serviceStatus.value = false
        updateSleepStatusData()
        super.onListenerDisconnected()
    }

    override fun onCreate() {
        notification = this
        notificationTotal =
            NotificationCompat.Builder(myContext, "filter_tip_notification_channel")
                .setSmallIcon(R.drawable.ic_notifications)
                .setOngoing(true)
                .setContentIntent(
                    PendingIntent.getActivity(
                        myContext,
                        0,
                        Intent(applicationContext, NotificationActivity::class.java).apply {
                            putExtra("isFilter", true)
                        },
                        PendingIntent.FLAG_IMMUTABLE
                    )
                )
                .setStyle(NotificationCompat.InboxStyle().addLine(getString(R.string.none)))
        updateNotification()

        registerReceiver(screenBroadcastReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        })

        textToSpeechUtils.speakString(listOf(), "")
        textToSpeechUtils.stop()

        bindService(
            Intent(myContext, PlayRingtoneService::class.java), connection,
            Context.BIND_AUTO_CREATE
        )

        startService(Intent(this, TaskService::class.java))

        if (sharedPreference.getBoolean("is_use_scheduled_cleanup_notification_service", true))
            startService(Intent(this, DeleteOverdueNotificationService::class.java))

        try {
            activeNotifications.forEach {
                onNotificationPosted(it)
            }
        } catch (_: Exception) {
        }
        super.onCreate()
    }

    override fun onDestroy() {
        notification = null
        mainScope.cancel()
        unregisterReceiver(screenBroadcastReceiver)
        textToSpeechUtils.shutdown()

        unbindService(connection)

        stopService(Intent(this, TaskService::class.java))

        if (sharedPreference.getBoolean("is_use_scheduled_cleanup_notification_service", true))
            stopService(Intent(this, DeleteOverdueNotificationService::class.java))

        MyApplication.serviceStatus.value = false
        super.onDestroy()
    }

    @SuppressLint("SimpleDateFormat", "ForegroundServiceType")
    private fun updateNotification() {
        val inboxStyle = NotificationCompat.InboxStyle()
        for (text in notificationTotalList.reversed()) {
            inboxStyle.addLine(text)
        }
        notificationTotal.setStyle(inboxStyle)
        mainScope.launch {
            val startDate =
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("${LocalDate.now()} 00:00:00")?.time
                    ?: 0
            val endDate =
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("${LocalDate.now()} 24:00:00")?.time
                    ?: 0
            notificationTotal.setContentText(
                getString(
                    R.string.now_filter_notification_count,
                    notificationDataBaseDao.notificationDao.queryCountByDateRange(
                        startDate,
                        endDate
                    )
                )
            )

            if (sharedPreference.getBoolean("filter_tip_notification", true)) {
                startForeground(20667832, notificationTotal.build())
            }
        }
    }

    /**
     * 根据sbn参数转换成json字符串
     *
     * @param sbn StatusBarNotification
     * @return String
     */
    private fun statusBarNotificationToString(
        sbn: StatusBarNotification,
    ): String {
        val sourceObject = JSONObject()
        sourceObject.put("describeContents", sbn.describeContents())
        sourceObject.put("groupKey", sbn.groupKey)
        sourceObject.put("id", sbn.id)
        sourceObject.put("key", sbn.key)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            sourceObject.put("opPkg", sbn.opPkg)
        }
        sourceObject.put("overrideGroupKey", sbn.overrideGroupKey)
        sourceObject.put("packageName", sbn.packageName)
        sourceObject.put("postTime", sbn.postTime)
        sourceObject.put("tab", sbn.tag)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            sourceObject.put("uid", sbn.uid)
        }
        sourceObject.put("user", sbn.user)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            sourceObject.put("isAppGroup", sbn.isAppGroup)
        }
        sourceObject.put("isClearable", sbn.isClearable)
        sourceObject.put("isGroup", sbn.isGroup)
        sourceObject.put("isOngoing", sbn.isOngoing)

        val notification = sbn.notification
        val notificationObject = JSONObject()
        notificationObject.put("describeContents", notification.describeContents())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            notificationObject.put(
                "allowSystemGeneratedContextualActions",
                notification.allowSystemGeneratedContextualActions
            )
        }
        notificationObject.put("badgeIconType", notification.badgeIconType)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            notificationObject.put("bubbleMetadata", notification.bubbleMetadata)
        }
        notificationObject.put("channelId", notification.channelId)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            notificationObject.put("contextualActions", notification.contextualActions)
        }
        notificationObject.put("group", notification.group)
        notificationObject.put("groupAlertBehavior", notification.groupAlertBehavior)
        notificationObject.put("largeIcon", notification.getLargeIcon())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            notificationObject.put("locusId", notification.locusId)
        }
        notificationObject.put("settingsText", notification.settingsText)
        notificationObject.put("shortcutId", notification.shortcutId)
        notificationObject.put("smallIcon", notification.smallIcon)
        notificationObject.put("sortKey", notification.sortKey)
        notificationObject.put("timeoutAfter", notification.timeoutAfter)
        notificationObject.put("category", notification.category)
        notificationObject.put("color", notification.color)
        notificationObject.put("contentIntent", notification.contentIntent)
        notificationObject.put("deleteIntent", notification.deleteIntent)
        val jsonExtrasObject = JSONObject()

        val textLines = JSONArray()
        notification.extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.forEach {
            textLines.put(it.toString())
        }
        notificationObject.put("textLines", textLines)

        notification.extras.keySet().forEach { key ->
            jsonExtrasObject.put(key, notification.extras[key])
        }
        notificationObject.put("extras", jsonExtrasObject)
        notificationObject.put("flags", notification.flags)
        notificationObject.put("fullScreenIntent", notification.fullScreenIntent)
        notificationObject.put("iconLevel", notification.iconLevel)
        notificationObject.put("number", notification.number)
        notificationObject.put("publicVersion", notification.publicVersion)
        notificationObject.put("tickerText", notification.tickerText)
        notificationObject.put("when", notification.`when`)
        sourceObject.put("notification", notificationObject)
        return sourceObject.toString()
    }
}