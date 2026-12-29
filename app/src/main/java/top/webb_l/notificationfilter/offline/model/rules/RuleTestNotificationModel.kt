package top.webb_l.notificationfilter.offline.model.rules

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleTestNotificationData
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.TestRuleNotificationViewModel

@Entity(
    tableName = "ruleTestNotification"
)
data class RuleTestNotificationModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // 规则rUid
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 应用包名
    @Expose
    @ColumnInfo(name = "packageId", typeAffinity = ColumnInfo.INTEGER)
    val packageId: Int,
    // 通知渠道
    @Expose
    @ColumnInfo(name = "channel", typeAffinity = ColumnInfo.TEXT)
    val channel: String,
    // 通知标题
    @Expose
    @ColumnInfo(name = "title", typeAffinity = ColumnInfo.TEXT)
    val title: String,
    // 通知副标题
    @Expose
    @ColumnInfo(name = "subtitle", typeAffinity = ColumnInfo.TEXT)
    val subtitle: String,
    // 通知内容
    @Expose
    @ColumnInfo(name = "content", typeAffinity = ColumnInfo.TEXT)
    val content: String,
    // 通知按钮组
    @Expose
    @ColumnInfo(name = "buttons", typeAffinity = ColumnInfo.TEXT)
    val buttons: String,
) {
    companion object {
        suspend fun toMutableList(
            rUid: String,
            list: MutableSet<TestRuleNotificationViewModel>
        ): MutableList<RuleTestNotificationModel> {
            val mutableListOf = mutableListOf<RuleTestNotificationModel>()
            list.forEach { viewModel ->
                val buttonsString = viewModel.buttonGroup.value.toString()
                val uid = try {
                    viewModel.name.value.replace(".+\\(".toRegex(), "").replace(")", "")
                        .toInt()
                } catch (e: Exception) {
                    0
                }
                mutableListOf.add(
                    RuleTestNotificationModel(
                        rUid = rUid,
                        packageId = packageDataBaseDao.packageDao.queryPackageNameAndUidById(
                            viewModel.packageName.value,
                            uid
                        ),
                        channel = viewModel.channel.value,
                        title = viewModel.title.value,
                        subtitle = viewModel.subtitle.value,
                        content = viewModel.content.value,
                        buttons = buttonsString.substring(1, buttonsString.length - 1)
                    )
                )
            }
            return mutableListOf
        }

        /**
         * List<RuleTestNotificationData> To MutableList<RuleTestNotificationModel>
         * @param rUid String
         * @param testNotificationList List<RuleTestNotificationData>
         */
        suspend fun toModels(
            rUid: String,
            testNotificationList: List<RuleTestNotificationData>
        ): MutableList<RuleTestNotificationModel> =
            mutableListOf<RuleTestNotificationModel>().apply {
                for (notification in testNotificationList) {
                    add(
                        RuleTestNotificationModel(
                            rUid = rUid,
                            packageId = try {
                                packageDataBaseDao.packageDao.queryPackageNameAndUidById(
                                    notification.packageData.packageName,
                                    notification.packageData.uid
                                )
                            } catch (_: Exception) {
                                0
                            },
                            channel = try {
                                notification.channel.ifEmpty { "" }
                            } catch (_: Exception) {
                                ""
                            },
                            title = try {
                                notification.title.ifEmpty { "" }
                            } catch (_: Exception) {
                                ""
                            },
                            subtitle = try {
                                notification.subtitle.ifEmpty { "" }
                            } catch (_: Exception) {
                                ""
                            },
                            content = try {
                                notification.content.ifEmpty { "" }
                            } catch (_: Exception) {
                                ""
                            },
                            buttons = try {
                                notification.buttonGroup.ifEmpty { "" }
                            } catch (_: Exception) {
                                ""
                            }
                        )
                    )
                }
            }
    }
}