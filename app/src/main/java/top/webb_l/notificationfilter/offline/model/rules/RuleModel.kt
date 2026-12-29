package top.webb_l.notificationfilter.offline.model.rules

import top.webb_l.notificationfilter.offline.data.RuleEventData
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.data.RuleInfoData

/**
 * 过滤规则模型
 */
@Entity(tableName = "rule", indices = [Index(value = ["rUid"], unique = true)])
data class RuleModel(
    // ID
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Long = 0,
    // rUID
    @Expose
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 用户UUID
    @Expose
    @ColumnInfo(name = "uuid", typeAffinity = ColumnInfo.TEXT)
    var uuid: String,
    // 版本号
    @Expose
    @ColumnInfo(name = "versionCode", typeAffinity = ColumnInfo.INTEGER)
    var versionCode: Int = 0,
    //　规则名称
    @Expose
    @ColumnInfo(name = "ruleName", typeAffinity = ColumnInfo.TEXT)
    var ruleName: String,
    // 规则描述
    @Expose
    @ColumnInfo(name = "ruleDescription", typeAffinity = ColumnInfo.TEXT)
    var ruleDescription: String,
    // 通知渠道类型
    @Expose
    @ColumnInfo(name = "ruleChannelType", typeAffinity = ColumnInfo.INTEGER)
    var ruleChannelType: Int = 0,
    //　通知渠道规则
    @Expose
    @ColumnInfo(name = "ruleChannel", typeAffinity = ColumnInfo.TEXT)
    var ruleChannel: String = "",
    // 规则匹配范围
    @Expose
    @ColumnInfo(name = "ruleMatchType", typeAffinity = ColumnInfo.INTEGER)
    var ruleMatchType: Int = 1,
    // 通知规则类型
    @Expose
    @ColumnInfo(name = "ruleNotificationType", typeAffinity = ColumnInfo.INTEGER)
    var ruleNotificationType: Int = 0,
    //　通知规则
    @Expose
    @ColumnInfo(name = "ruleNotification", typeAffinity = ColumnInfo.TEXT)
    var ruleNotification: String = "",
    // 规则标题类型
    @Expose
    @ColumnInfo(name = "ruleTitleType", typeAffinity = ColumnInfo.INTEGER)
    var ruleTitleType: Int = 0,
    //　通知标题过滤规则
    @Expose
    @ColumnInfo(name = "ruleTitle", typeAffinity = ColumnInfo.TEXT)
    var ruleTitle: String = "",
    // 规则副标题类型
    @Expose
    @ColumnInfo(name = "ruleSubTitleType", typeAffinity = ColumnInfo.INTEGER)
    var ruleSubTitleType: Int = 0,
    //　通知副标题过滤规则
    @Expose
    @ColumnInfo(name = "ruleSubTitle", typeAffinity = ColumnInfo.TEXT)
    var ruleSubTitle: String = "",
    // 规则内容类型
    @Expose
    @ColumnInfo(name = "ruleContentType", typeAffinity = ColumnInfo.INTEGER)
    var ruleContentType: Int = 0,
    //　通知内容过滤规则
    @Expose
    @ColumnInfo(name = "ruleContent", typeAffinity = ColumnInfo.TEXT)
    var ruleContent: String = "",
    // 规则标题类型
    @Expose
    @ColumnInfo(name = "ruleButtonType", typeAffinity = ColumnInfo.INTEGER)
    var ruleButtonType: Int = 0,
    //　通知按钮过滤规则
    @Expose
    @ColumnInfo(name = "ruleButton", typeAffinity = ColumnInfo.TEXT)
    var ruleButton: String = "",
    // 价格
    @Expose
    @ColumnInfo(name = "price", typeAffinity = ColumnInfo.INTEGER)
    var price: Short = 0,
    // 延迟执行
    @Expose
    @ColumnInfo(name = "delayRun", typeAffinity = ColumnInfo.INTEGER)
    var delayRun: Int = 0,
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
    // 允许执行日期段
    @Expose
    @ColumnInfo(name = "runDateRanges", typeAffinity = ColumnInfo.TEXT)
    var runDateRanges: String = "",
    // 允许执行时间段
    @Expose
    @ColumnInfo(name = "runTimeRanges", typeAffinity = ColumnInfo.TEXT)
    var runTimeRanges: String = "",
    // 该规则是否启用
    @Expose
    @ColumnInfo(name = "isUse", typeAffinity = ColumnInfo.INTEGER)
    var isUse: Boolean = true,
    // 该规则是否上传
    @Expose
    @ColumnInfo(name = "isUpload", typeAffinity = ColumnInfo.INTEGER)
    var isUpload: Boolean = false,
    // 该规则是否上传
    @Expose
    @ColumnInfo(name = "isLocking", typeAffinity = ColumnInfo.INTEGER)
    var isLocking: Boolean = false,
    // 自动升级规则
    @Expose
    @ColumnInfo(name = "isAutoUpgrade", typeAffinity = ColumnInfo.INTEGER)
    var isAutoUpgrade: Boolean = true,
    // 置顶规则
    @ColumnInfo(name = "isFixed", typeAffinity = ColumnInfo.INTEGER)
    var isFixed: Boolean = false,
) {
    /**
     * RuleModel To toRuleInfoData
     * @return RuleInfoData
     */
    suspend fun toRuleInfoData() =
        RuleInfoData(
            this,
            ruleDataBaseDao.ruleRangeDao.queryRUidByList(rUid),
            RuleEventModel.toModels(rUid, RuleEventData.localEvents(
                ruleDataBaseDao.ruleEventDao.queryRUidByEvent(rUid)
            )),
            ruleDataBaseDao.ruleOutputDao.queryRUidByRuleOutputModel(rUid),
            ruleDataBaseDao.ruleRemoveActionConfigDao.queryRuleRemoveActionConfigByRUid(rUid),
            ruleDataBaseDao.ruleShareActionConfigDao.queryRuleShareActionConfigByRUid(rUid),
            ruleDataBaseDao.ruleClickNotificationActionConfigDao.queryRUidByModule(rUid),
            ruleDataBaseDao.ruleFixedActionConfigDao.queryRuleFixedActionConfigByRUid(rUid),
            ruleDataBaseDao.ruleTipActionConfigDao.queryRuleTipActionConfigByRUid(rUid),
            ruleDataBaseDao.ruleCopyActionConfigDao.queryRuleCopyActionConfigByRUid(rUid),
            ruleDataBaseDao.ruleClickButtonActionConfigDao.queryRUidByModule(rUid),
            ruleDataBaseDao.ruleOpenAppActionConfigDao.queryRUidByModule(rUid),
            ruleDataBaseDao.ruleBroadcastActionConfigDao.queryRuleBroadcastActionConfigByRUid(rUid),
            ruleDataBaseDao.ruleBarrageActionConfigDao.queryRUidByModule(rUid),
            ruleDataBaseDao.ruleRingtoneActionConfigDao.queryRUidByModule(rUid),
            ruleDataBaseDao.ruleVibrationActionConfigDao.queryRUidByModule(rUid),
            ruleDataBaseDao.ruleShareToAppActionConfigDao.queryRUidByRuleShareApp(rUid),
            ruleDataBaseDao.rulePopupActionConfigDao.queryRulePopupActionConfigByRUid(rUid),
            ruleDataBaseDao.ruleEasyShareActionConfigDao.queryRUidByModule(rUid),
            ruleDataBaseDao.ruleStartShortcutActionConfigDao.queryRUidByModule(rUid),
            ruleDataBaseDao.ruleSaveActionConfigDao.queryRUidByModule(rUid),
            ruleDataBaseDao.ruleToastActionConfigDao.queryRUidByModule(rUid),
            try {
                val widgetActionConfigModel =
                    ruleDataBaseDao.ruleOpenWidgetActionConfigDao.queryRUidByModule(rUid)
                widgetActionConfigModel.id
                widgetActionConfigModel
            } catch (_: Exception) {
                null
            },
            ruleDataBaseDao.ruleTestNotificationDao.queryRUidByList(rUid)
                .toMutableList(),
            ruleDataBaseDao.ruleActionSettingsDao.queryListByRUid(rUid)
                .filter { it.event in RuleEventData.eventList },
            ruleDataBaseDao.ruleOtherConfigDao.queryRUidByRuleOtherConfig(rUid),
        )
}
