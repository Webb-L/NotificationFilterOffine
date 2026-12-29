package top.webb_l.notificationfilter.offline.model.rules.other

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 记录规则错误信息
 */
@Entity(tableName = "ruleError")
data class RuleErrorModel(
    // ID
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    val id: Long = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    val rUid: String,
    // 通知ID
    @ColumnInfo(name = "notificationId", typeAffinity = ColumnInfo.INTEGER)
    val notificationId: Long,
    // 错误类型
    @ColumnInfo(name = "errorType", typeAffinity = ColumnInfo.INTEGER)
    var errorType: Short,
    // 错误代码
    @ColumnInfo(name = "errorCode", typeAffinity = ColumnInfo.INTEGER)
    val errorCode: Int,
    // 错误信息
    @ColumnInfo(name = "errorMessage", typeAffinity = ColumnInfo.TEXT)
    val errorMessage: String,
    // 创建数据
    @ColumnInfo(name = "createDate", typeAffinity = ColumnInfo.INTEGER)
    val createDate: Long,
    // 更新数据
    @ColumnInfo(name = "updateDate", typeAffinity = ColumnInfo.INTEGER)
    val updateDate: Long,
    // 规则错误状态
    @ColumnInfo(name = "errorState", typeAffinity = ColumnInfo.INTEGER)
    var state: Boolean = true
)