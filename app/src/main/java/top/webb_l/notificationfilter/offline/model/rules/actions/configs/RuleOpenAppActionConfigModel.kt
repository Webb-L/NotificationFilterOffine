package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import android.content.Intent
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import top.webb_l.notificationfilter.offline.data.export_and_import.RulePageData
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleOpenAppActionConfigViewModel

/**
 * 记录规则打开应用事件
 */
@Entity(tableName = "ruleOpenAppActionConfig")
data class RuleOpenAppActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // name
    @ColumnInfo(name = "name", typeAffinity = ColumnInfo.TEXT)
    var name: String,
    // packageName
    @ColumnInfo(name = "packageName", typeAffinity = ColumnInfo.TEXT)
    var packageName: String,
    // activity
    @ColumnInfo(name = "activity", typeAffinity = ColumnInfo.TEXT)
    var activity: String,
    // data
    @ColumnInfo(name = "data", typeAffinity = ColumnInfo.TEXT)
    var data: String = "",
    // action
    @ColumnInfo(name = "action", typeAffinity = ColumnInfo.TEXT)
    var action: String = Intent.ACTION_VIEW,
    // type
    @ColumnInfo(name = "type", typeAffinity = ColumnInfo.TEXT)
    var type: String = "",
    // flags
    @ColumnInfo(name = "flags", typeAffinity = ColumnInfo.TEXT)
    var flags: String,
    // config
    @ColumnInfo(name = "config", typeAffinity = ColumnInfo.TEXT)
    var config: String = "[]",
) {
    /**
     * Model To ViewModel
     */
    fun toViewModel() = RuleOpenAppActionConfigViewModel(
        label = name,
        packageName = packageName,
        activity = activity,
        data = data,
        action = action,
        type = type,
        flags = if (flags.isEmpty())
            listOf(Intent.FLAG_ACTIVITY_NEW_TASK)
        else
            flags.split(", ").map { it.toInt() },
        config = config
    )

    fun toData() = RulePageData(
        name = name,
        packageName = packageName,
        activity = activity,
        data = data,
        action = action,
        type = type,
        flags = (
                if (flags.isEmpty())
                    listOf()
                else
                    flags.split(", ")
                        .map { it.toInt() }
                ).toSet(),
        config = config,
    )

    fun reset() {
        name = ""
        packageName = ""
        activity = ""
        data = ""
        action = Intent.ACTION_VIEW
        type = ""
        flags = ""
        config = "[]"
    }

    companion object {
        /**
         * List<PackageData> To RuleOpenAppActionConfigModel
         * @param rUid String
         * @param openApps List<PackageData>
         * @return List<RuleOpenAppActionConfigModel>
         */
        fun toModels(
            rUid: String,
            openApps: List<RulePageData>
        ): List<RuleOpenAppActionConfigModel> =
            mutableListOf<RuleOpenAppActionConfigModel>().apply {
                for (openApp in openApps) {
                    val flagString =
                        (if (openApp.flags.isEmpty()) listOf(Intent.FLAG_ACTIVITY_NEW_TASK) else openApp.flags.toList()).toString()
                    RuleOpenAppActionConfigModel(
                        rUid = rUid,
                        name = openApp.name,
                        packageName = openApp.packageName,
                        activity = openApp.activity,
                        data = openApp.data,
                        action = openApp.action,
                        type = openApp.type,
                        flags = flagString.substring(1, flagString.length - 1),
                        config = openApp.config
                    )
                }
            }
    }
}