package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleToastData

@Entity(tableName = "ruleToastActionConfig")
data class RuleToastActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 播报文本
    @Expose
    @ColumnInfo(name = "text", typeAffinity = ColumnInfo.TEXT)
    var text: String = "\$t_all \$s_all \$c_all",
) {
    fun reset() {
        text = ""
    }

    fun toData() = RuleToastData(
        text = text,
    )

    companion object
}