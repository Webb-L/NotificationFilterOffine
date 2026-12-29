package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleButtonData

@Entity(tableName = "ruleClickButtonActionConfig")
data class RuleClickButtonActionConfigModel(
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
    // 按钮 格式：删除 复制
    @Expose
    @ColumnInfo(name = "buttons", typeAffinity = ColumnInfo.TEXT)
    var buttons: String = "",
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
    var tipText: String = "\$button"
) {
    fun reset() {
        time = 0
        buttons = ""
        tip = false
        suspendedTip = false
        tipText = ""
    }

    fun toData() = RuleButtonData(
        time = time,
        buttonGroup = if (buttons.isEmpty())
            listOf()
        else
            buttons.split(","),
        tip = tip,
        suspendedTip = suspendedTip,
        tipText = tipText,
    )
}
