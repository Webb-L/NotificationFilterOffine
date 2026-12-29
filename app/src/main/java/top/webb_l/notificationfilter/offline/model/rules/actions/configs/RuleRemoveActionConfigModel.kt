package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleRemoveData


@Entity(tableName = "ruleRemoveActionConfig")
data class RuleRemoveActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 延迟运行(h)
    @Expose
    @ColumnInfo(name = "hour", typeAffinity = ColumnInfo.INTEGER)
    var hour: Int = 0,
    // 延迟运行(m)
    @Expose
    @ColumnInfo(name = "minute", typeAffinity = ColumnInfo.INTEGER)
    var minute: Int = 0,
    // 延迟运行(s)
    @Expose
    @ColumnInfo(name = "second", typeAffinity = ColumnInfo.INTEGER)
    var second: Int = 0,
    // 重复通知
    @Expose
    @ColumnInfo(name = "isRepeat", typeAffinity = ColumnInfo.INTEGER)
    var isRepeat: Boolean = false,
    // 重复通知(h)
    @Expose
    @ColumnInfo(name = "repeatHour", typeAffinity = ColumnInfo.INTEGER)
    var repeatHour: Int = 1,
    // 重复通知(m)
    @Expose
    @ColumnInfo(name = "repeatMinute", typeAffinity = ColumnInfo.INTEGER)
    var repeatMinute: Int = 0,
    // 重复之前通知
    @Expose
    @ColumnInfo(name = "isBefore", typeAffinity = ColumnInfo.INTEGER)
    var isBefore: Boolean = false,
    // 固定通知
    @Expose
    @ColumnInfo(name = "isFixed", typeAffinity = ColumnInfo.INTEGER)
    var isFixed: Boolean = false,
) {
    fun reset() {
        hour = 0
        minute = 0
        second = 0
    }

    fun toData() = RuleRemoveData(
        hour = hour,
        minute = minute,
        second = second,
        repeat = isRepeat,
        repeatHour = repeatHour,
        repeatMinute = repeatMinute,
        before = isBefore,
    )
}
