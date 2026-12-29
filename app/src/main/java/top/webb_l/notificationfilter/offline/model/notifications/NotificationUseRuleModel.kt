package top.webb_l.notificationfilter.offline.model.notifications

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 用于记录通知使用了什么规则。
 */
@Entity(tableName = "notificationUseRule")
data class NotificationUseRuleModel(
    // ID
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    val id: Long = 0,
    @ColumnInfo(name = "notificationId", typeAffinity = ColumnInfo.INTEGER)
    val notificationId: Long,
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    val rUid: String,
)
