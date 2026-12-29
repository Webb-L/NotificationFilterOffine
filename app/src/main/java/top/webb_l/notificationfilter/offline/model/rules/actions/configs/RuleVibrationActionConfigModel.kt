package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleVibrationData

@Entity(tableName = "ruleVibrationActionConfig")
data class RuleVibrationActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 场景
    @Expose
    @ColumnInfo(name = "scenes", typeAffinity = ColumnInfo.TEXT)
    var scenes: String = "",
    // times 格式：100 10 100 10
    @Expose
    @ColumnInfo(name = "times", typeAffinity = ColumnInfo.TEXT)
    var times: String = "0",
    // 次数
    @Expose
    @ColumnInfo(name = "count", typeAffinity = ColumnInfo.INTEGER)
    var count: Int = 1
) {
    fun reset() {
        scenes = ""
        times = ""
        count = 1
    }

    fun toData() = RuleVibrationData(
        mutableListOf<Int>().apply {
            if (scenes.isNotEmpty()) {
                for (scene in scenes.split(", ")) {
                    add(scene.toInt())
                }
            }
        },
        times,
        count,
    )
}
