package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleFixedData


@Entity(tableName = "ruleFixedActionConfig")
data class RuleFixedActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 标题
    @Expose
    @ColumnInfo(name = "title", typeAffinity = ColumnInfo.TEXT)
    var title: String = MyApplication.ruleOutputTitleVariable,
    // 副标题
    @Expose
    @ColumnInfo(name = "subtitle", typeAffinity = ColumnInfo.TEXT)
    var subtitle: String = MyApplication.ruleOutputSubTitleVariable,
    // 内容
    @Expose
    @ColumnInfo(name = "content", typeAffinity = ColumnInfo.TEXT)
    var content: String = MyApplication.ruleOutputContentVariable,
    // 通知渠道
    @Expose
    @ColumnInfo(name = "channel", typeAffinity = ColumnInfo.TEXT)
    var channel: String = "fixed_default",
) {
    fun reset() {
        title = MyApplication.ruleOutputTitleVariable
        subtitle = MyApplication.ruleOutputSubTitleVariable
        content = MyApplication.ruleOutputContentVariable
        channel = ""
    }

    fun toData() = RuleFixedData(
        title = title,
        subtitle = subtitle,
        content = content,
        channel = channel,
    )
}
