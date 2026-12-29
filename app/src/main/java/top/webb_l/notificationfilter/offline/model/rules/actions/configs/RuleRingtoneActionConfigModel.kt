package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleRingtoneData

@Entity(tableName = "ruleRingtoneActionConfig")
data class RuleRingtoneActionConfigModel(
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
    // path
    @ColumnInfo(name = "path", typeAffinity = ColumnInfo.TEXT)
    @Expose
    var path: String,
    // playCount
    @ColumnInfo(name = "playCount", typeAffinity = ColumnInfo.INTEGER)
    @Expose
    var playCount: Int = 1
) {
    fun reset() {
        scenes = ""
        path = ""
        playCount = 1
    }

    fun toData() = RuleRingtoneData(
        scenes = mutableListOf<Int>().apply {
            if (scenes.isNotEmpty()) {
                for (scene in scenes.split(", ")) {
                    add(scene.toInt())
                }
            }
        },
        path = path,
        playCount = playCount
    )
}
