package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import android.content.ComponentName
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.coroutines.flow.MutableStateFlow
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleEasyData
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleEasyShareActionConfigViewModel

@Entity(tableName = "ruleEasyShareActionConfig")
data class RuleEasyShareActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // activity name
    @ColumnInfo(name = "label", typeAffinity = ColumnInfo.TEXT)
    var label: String = "",
    @ColumnInfo(name = "packageName", typeAffinity = ColumnInfo.TEXT)
    var packageName: String = "",
    @ColumnInfo(name = "activity", typeAffinity = ColumnInfo.TEXT)
    var activity: String = "",
    @ColumnInfo(name = "text", typeAffinity = ColumnInfo.TEXT)
    var text: String = "",
    @ColumnInfo(name = "config", typeAffinity = ColumnInfo.TEXT)
    var config: String = "",
) {
    suspend fun toViewModel() = RuleEasyShareActionConfigViewModel(
        packageModel = packageDataBaseDao.packageDao.queryPackageByPackageName(packageName)
            ?: PackageModel(
                id = 0,
                channels = "",
                name = label,
                packageName = packageName
            ),
        label = MyApplication.myContext.packageManager.getActivityInfo(
            ComponentName(
                packageName,
                activity,
            ), 0
        ).loadLabel(MyApplication.myContext.packageManager).toString(),
        activity = activity,
        config = config,
        packageName = packageName,
        text = MutableStateFlow(text),
    )

    fun toData() = RuleEasyData(
        label = label,
        packageName = packageName,
        activity = activity,
        text = text,
        config = config
    )

    fun reset() {
        label = ""
        packageName = ""
        activity = ""
        text = ""
        config = "[]"
    }

    companion object {
        /**
         * RuleEasyData To RuleEasyShareActionConfigModel
         * @param rUid String
         * @param easyShares List<RuleEasyData>
         * @return RuleEasyShareActionConfigModel
         */
        fun toModels(rUid: String, easyShares: List<RuleEasyData>) =
            mutableListOf<RuleEasyShareActionConfigModel>().apply {
                for (easyShare in easyShares) {
                    add(
                        RuleEasyShareActionConfigModel(
                            rUid = rUid,
                            label = easyShare.label,
                            packageName = easyShare.packageName,
                            activity = easyShare.activity,
                            text = easyShare.text,
                            config = easyShare.config
                        )
                    )
                }
            }
    }
}