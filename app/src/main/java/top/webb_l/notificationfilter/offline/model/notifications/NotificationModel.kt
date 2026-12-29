package top.webb_l.notificationfilter.offline.model.notifications

import android.app.Application
import android.service.notification.StatusBarNotification
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.ui.component.NotificationBaseData
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotificationData
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.TestRuleNotificationViewModel

/**
 * 通知。
 */
@Entity(tableName = "notification")
data class NotificationModel(
    // ID
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    val id: Long = 0,
    @ColumnInfo(name = "notificationId", typeAffinity = ColumnInfo.INTEGER)
    val notificationId: Int,
    // PackageModuleID
    @ColumnInfo(name = "packageId", typeAffinity = ColumnInfo.INTEGER)
    val packageId: Int,
    // 通知类型
    @ColumnInfo(name = "template", typeAffinity = ColumnInfo.TEXT)
    val template: String = "",
    // 通知标题
    @ColumnInfo(name = "title", typeAffinity = ColumnInfo.TEXT)
    val title: String,
    // 通知副标题
    @ColumnInfo(name = "subtitle", typeAffinity = ColumnInfo.TEXT)
    val subtitle: String,
    // 通知内容
    @ColumnInfo(name = "content", typeAffinity = ColumnInfo.TEXT)
    val content: String,
    // 小图标
    @ColumnInfo(name = "smallIcon", typeAffinity = ColumnInfo.TEXT)
    val smallIcon: String = "",
    // 大图标
    @ColumnInfo(name = "largeIcon", typeAffinity = ColumnInfo.TEXT)
    val largeIcon: String = "",
    // 通知按钮
    @ColumnInfo(name = "buttons", typeAffinity = ColumnInfo.TEXT)
    var buttons: String = "",
    // 进度通知
    @ColumnInfo(name = "progress", typeAffinity = ColumnInfo.TEXT)
    var progress: String = "",
    // summaryText
    @ColumnInfo(name = "summaryText", typeAffinity = ColumnInfo.TEXT)
    var summaryText: String = "",
    // picture
    @ColumnInfo(name = "picture", typeAffinity = ColumnInfo.TEXT)
    var picture: String = "",
    // messages sender = 发送人名称, text = 发送内容, time = 发送时间
    @ColumnInfo(name = "chat", typeAffinity = ColumnInfo.TEXT)
    var chat: String = "",
    // 通知渠道
    @ColumnInfo(name = "channelId", typeAffinity = ColumnInfo.TEXT)
    var channelId: String = "",
    // 通知发布时间
    @ColumnInfo(name = "createDate", typeAffinity = ColumnInfo.TEXT)
    val createDate: String,
    // 是否过滤，默认否
    @ColumnInfo(name = "isFilter", typeAffinity = ColumnInfo.INTEGER)
    var isFilter: Boolean = false,
    // 更多数据路径
    @ColumnInfo(name = "sourcePath", typeAffinity = ColumnInfo.TEXT)
    var sourcePath: String = "",
) {
    companion object {
        /**
         * List<NotificationModel>转MutableList<TestRuleNotificationViewModel>
         *
         * @param list List<NotificationModel>
         * @param application Application
         *
         * @return MutableList<TestRuleNotificationViewModel>
         */
        suspend fun toTestRuleNotificationViewModule(
            list: List<NotificationModel>,
            application: Application
        ): MutableList<TestRuleNotificationViewModel> {
            val mutableListOf = mutableListOf<TestRuleNotificationViewModel>()
            list.forEach { notification ->
                try {
                    val applicationUtils = ApplicationUtils(
                        application.applicationContext,
                        MyApplication.packageDataBaseDao.packageDao.findIdByNotification(
                            notification.packageId
                        ).packageName
                    )

                    mutableListOf.add(
                        TestRuleNotificationViewModel(application).apply {
                            name.value = applicationUtils.getName().toString()
                            packageName.value = applicationUtils.packageName
                            title.value = notification.title
                            content.value = notification.content
                            channel.value = notification.channelId
                            buttonGroup.value = notification.toNotificationButtons().toHashSet()
                        }
                    )
                } catch (_: NullPointerException) {
                }
            }
            return mutableListOf
        }
    }

    /**
     * StringJson To List<NotificationButtonModel>
     * @return List<NotificationButtonModel>
     */
    fun toNotificationButtonModel(): List<NotificationButtonModel> {
        val listType =
            TypeToken.getParameterized(List::class.java, NotificationButtonModel::class.java).type
        return Gson().fromJson(buttons, listType)
    }

    /**
     * List<NotificationButtonModel> To MutableListOf<String>
     * @return MutableListOf<String>
     */
    fun toNotificationButtons() = mutableListOf<String>().apply {
        for (button in toNotificationButtonModel()) {
            add(button.title)
        }
    }
}

data class SimpleStatusBarNotification(
    val notificationId: Int,
    val title: String,
    val subtitle: String,
    val content: String,
    val template: String,
    val smallIcon: String,
    val largeIcon: String,
    val picture: String,
    val summaryText: String,
    val channelId: String,
    val createDate: String,
    val buttons: List<NotificationButtonModel>,
    val progress: NotificationProgressModel,
) {
    fun toNotificationBaseData(): NotificationBaseData = NotificationBaseData(
        id = notificationId.toLong(),
        title = title,
        channelId = channelId,
        subtitle = subtitle,
        content = content,
        smallIcon = smallIcon,
        largeIcon = largeIcon,
        picture = picture,
        progress = progress,
        createDate = createDate,
        buttons = buttons
    )

    fun toRuleActionTestNotificationData(
        key: String,
        isOngoing: Boolean,
        packageName: String,
        statusBarNotification: StatusBarNotification
    ): RuleActionTestNotificationData = RuleActionTestNotificationData(
        key = key,
        isOngoing = isOngoing,
        title = title,
        subtitle = subtitle,
        content = content,
        packageName = packageName,
        statusBarNotification = statusBarNotification
    )


}

data class NotificationButtonModel(
    val title: String,
    val icon: String
)

data class NotificationProgressModel(
    val max: Int,
    val progress: Int,
    val status: Boolean
)

data class NotificationPieDataModel(
    val count: Float,
    val packageId: Int,
)