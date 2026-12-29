package top.webb_l.notificationfilter.offline.model.rules.other

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Room v8 兼容表。仅在用户删除旧规则时清理，不再读取或写入配置。
@Entity(tableName = "shareToServerLog")
data class ShareToServerLogModel(
    // ID
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    val id: Long = 0,

    /**
     * 规则UUID
     */
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    val rUid: String,

    /**
     * 请求状态
     */
    @ColumnInfo(name = "status", typeAffinity = ColumnInfo.INTEGER)
    val status: Int,

    /**
     * request Header
     */
    @ColumnInfo(name = "requestHeader", typeAffinity = ColumnInfo.TEXT)
    val requestHeader: String,

    /**
     * request Body
     */
    @ColumnInfo(name = "requestBody", typeAffinity = ColumnInfo.TEXT)
    val requestBody: String,

    /**
     * response Header
     */
    @ColumnInfo(name = "responseHeader", typeAffinity = ColumnInfo.TEXT)
    val responseHeader: String,

    /**
     * response Body
     */
    @ColumnInfo(name = "responseBody", typeAffinity = ColumnInfo.TEXT)
    val responseBody: String,

    /**
     * 创建数据
     */
    @ColumnInfo(name = "createDate", typeAffinity = ColumnInfo.INTEGER)
    val createDate: Long
)