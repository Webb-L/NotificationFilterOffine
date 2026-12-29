package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleSaveData

@Entity(tableName = "ruleSaveActionConfig")
data class RuleSaveActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    @ColumnInfo(name = "location", typeAffinity = ColumnInfo.INTEGER)
    var location: Int = 0,
    @ColumnInfo(name = "config", typeAffinity = ColumnInfo.TEXT)
    var config: String = "",
) {
    fun toData() = RuleSaveData(
        location = this@RuleSaveActionConfigModel.location,
        config = this@RuleSaveActionConfigModel.config,
    )
}