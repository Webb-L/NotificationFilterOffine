package top.webb_l.notificationfilter.offline.model.rules

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData

/**
 * 输出过滤后的通知内容。
 */
@Entity(tableName = "ruleOutput")
data class RuleOutputModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 通知过滤后输出标题变量
    @Expose
    @ColumnInfo(name = "titleVariable", typeAffinity = ColumnInfo.TEXT)
    var titleVariable: String = "\$t_all = .+",
    // 通知过滤后输出标题变量
    @Expose
    @ColumnInfo(name = "subtitleVariable", typeAffinity = ColumnInfo.TEXT)
    var subtitleVariable: String = "\$s_all = .+",
    // 通知过滤后输出标题变量
    @Expose
    @ColumnInfo(name = "contentVariable", typeAffinity = ColumnInfo.TEXT)
    var contentVariable: String = "\$c_all = .+",
) {
    fun toData() = RuleOutputData(
        titleVariable = this@RuleOutputModel.titleVariable,
        subtitleVariable = this@RuleOutputModel.subtitleVariable,
        contentVariable = this@RuleOutputModel.contentVariable,
    )
}
