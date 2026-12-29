package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleAppData

/**
 * 记录规则过滤的通知分享到指定的应用
 */
@Entity(tableName = "ruleShareToAppActionConfigModel")
data class RuleShareToAppActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // packageName
    @Expose
    @ColumnInfo(name = "packageName", typeAffinity = ColumnInfo.TEXT)
    var packageName: String,
    // uri authority
    @Expose
    @ColumnInfo(name = "uriAuthority", typeAffinity = ColumnInfo.TEXT)
    var uriAuthority: String,
    // path
    @Expose
    @ColumnInfo(name = "sharePath", typeAffinity = ColumnInfo.TEXT)
    var sharePath: String,
    // shareConfig
    @Expose
    @ColumnInfo(name = "shareConfig", typeAffinity = ColumnInfo.TEXT)
    var shareConfig: String,
) {
    fun reset() {
        packageName = ""
        uriAuthority = ""
        sharePath = ""
        shareConfig = "[]"
    }

    fun toData() = RuleAppData(
        packageName = packageName,
        shareConfig = shareConfig,
        uriAuthority = uriAuthority,
        sharePath = sharePath
    )
}