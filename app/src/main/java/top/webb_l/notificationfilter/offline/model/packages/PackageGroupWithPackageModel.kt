package top.webb_l.notificationfilter.offline.model.packages

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "packageGroupWithPackage")
data class PackageGroupWithPackageModel(
    // ID
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    val id: Long = 0,
    @ColumnInfo(name = "packageGroupId", typeAffinity = ColumnInfo.INTEGER)
    val packageGroupId: Long,
    @ColumnInfo(name = "packageId", typeAffinity = ColumnInfo.INTEGER)
    val packageId: Int,
)