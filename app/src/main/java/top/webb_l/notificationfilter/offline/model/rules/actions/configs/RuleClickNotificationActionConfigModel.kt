package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleClickData

@Entity(tableName = "ruleClickNotificationActionConfig")
data class RuleClickNotificationActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // time 格式(s)：1
    @Expose
    @ColumnInfo(name = "time", typeAffinity = ColumnInfo.INTEGER)
    var time: Int = 0,
    // 提示
    @Expose
    @ColumnInfo(name = "tip", typeAffinity = ColumnInfo.INTEGER)
    var tip: Boolean = false,
    // 悬浮提示
    @Expose
    @ColumnInfo(name = "suspendedTip", typeAffinity = ColumnInfo.INTEGER)
    var suspendedTip: Boolean = false,
    // 提示文本
    @Expose
    @ColumnInfo(name = "tipText", typeAffinity = ColumnInfo.TEXT)
    var tipText: String = "\$app"
) {
    fun reset() {
        time = 0
        tip = false
        suspendedTip = false
        tipText = ""
    }

    fun toData() = RuleClickData(
        time = time,
        tip = tip,
        suspendedTip = suspendedTip,
        tipText = tipText,
    )
}
