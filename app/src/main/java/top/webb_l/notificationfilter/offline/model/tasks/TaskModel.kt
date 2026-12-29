package top.webb_l.notificationfilter.offline.model.tasks

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose

@Entity(tableName = "task")
data class TaskModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Long = 0,
    @ColumnInfo(name = "name", typeAffinity = ColumnInfo.TEXT)
    var name: String,
    @ColumnInfo(name = "type", typeAffinity = ColumnInfo.INTEGER)
    var type: Int,
    @ColumnInfo(name = "operate", typeAffinity = ColumnInfo.INTEGER)
    var operate: Int,
    @ColumnInfo(name = "packageGroupId", typeAffinity = ColumnInfo.INTEGER)
    var packageGroupId: Long,
    @ColumnInfo(name = "rUIds", typeAffinity = ColumnInfo.TEXT)
    var rUIds: String,
    // 延迟运行
    @Expose
    @ColumnInfo(name = "delay", typeAffinity = ColumnInfo.INTEGER)
    var delay: Int,
    // 当前执行次数
    @Expose
    @ColumnInfo(name = "count", typeAffinity = ColumnInfo.INTEGER)
    var count: Int = 0,
    // 执行次数
    @Expose
    @ColumnInfo(name = "runCount", typeAffinity = ColumnInfo.INTEGER)
    var runCount: Int = 0,
    // 允许执行日期段
    @Expose
    @ColumnInfo(name = "runDateRanges", typeAffinity = ColumnInfo.TEXT)
    var runDateRanges: String = "",
    // 允许执行时间段
    @Expose
    @ColumnInfo(name = "runTimeRanges", typeAffinity = ColumnInfo.TEXT)
    var runTimeRanges: String = "",
) {
    fun getRuIds() = if (rUIds.isEmpty()) listOf() else rUIds.split(", ")
}