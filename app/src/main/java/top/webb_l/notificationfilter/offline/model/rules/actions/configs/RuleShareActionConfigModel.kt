package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleShareData


@Entity(tableName = "ruleShareActionConfig")
data class RuleShareActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 类型
    @Expose
    @ColumnInfo(name = "type", typeAffinity = ColumnInfo.INTEGER)
    var type: Int = 1,
    // 时间
    @Expose
    @ColumnInfo(name = "second", typeAffinity = ColumnInfo.INTEGER)
    var second: Int = 5,
    // 关注类型
    @Expose
    @ColumnInfo(name = "followType", typeAffinity = ColumnInfo.INTEGER)
    var followType: Int = 0,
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
) {
    fun reset() {
        title = MyApplication.ruleOutputTitleVariable
        subtitle = MyApplication.ruleOutputSubTitleVariable
        content = MyApplication.ruleOutputContentVariable
    }

    fun toData() = RuleShareData(
        title = title,
        subtitle = subtitle,
        content = content,
        type = type,
        second = second,
        followType = followType
    )
}
