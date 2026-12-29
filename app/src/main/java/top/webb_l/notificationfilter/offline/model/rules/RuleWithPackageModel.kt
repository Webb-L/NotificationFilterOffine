package top.webb_l.notificationfilter.offline.model.rules

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ruleWithPackage")
data class RuleWithPackageModel(
    // ID
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    val id: Long = 0,
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    val rUid: String,
    @ColumnInfo(name = "type", typeAffinity = ColumnInfo.INTEGER)
    val type: Int = 0,
    @ColumnInfo(name = "packageId", typeAffinity = ColumnInfo.INTEGER)
    val packageId: Int,
    @ColumnInfo(name = "packageGroupId", typeAffinity = ColumnInfo.INTEGER)
    val packageGroupId: Long,
)