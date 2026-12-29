package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleBroadcastData

@Entity(tableName = "ruleBroadcastActionConfig")
data class RuleBroadcastActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 场景
    @Expose
    @ColumnInfo(name = "scenes", typeAffinity = ColumnInfo.TEXT)
    var scenes: String,
    // 播报文本
    @Expose
    @ColumnInfo(name = "text", typeAffinity = ColumnInfo.TEXT)
    var text: String = "\$t_all \$s_all \$c_all",
    // 播报文本
    @Deprecated("")
    @ColumnInfo(name = "isIntervalReading", typeAffinity = ColumnInfo.INTEGER)
    var isIntervalReading: Boolean = false,
) {
    fun reset() {
        scenes = ""
        text = ""
    }

    fun toData() = RuleBroadcastData(
        scenes = mutableListOf<Int>().apply {
            if (scenes.isNotEmpty()) {
                for (scene in scenes.split(", ")) {
                    add(scene.toInt())
                }
            }
        },
        text = text
    )
}