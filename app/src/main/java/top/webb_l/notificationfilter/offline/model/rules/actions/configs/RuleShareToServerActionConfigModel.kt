package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose

// Room v8 兼容表。仅在用户删除旧规则时清理，不再读取或写入配置。
@Entity(tableName = "ruleShareToServerActionConfig")
data class RuleShareToServerActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // http请求方法
    @Expose
    @ColumnInfo(name = "method", typeAffinity = ColumnInfo.TEXT)
    var method: String,
    // http请求地址
    @Expose
    @ColumnInfo(name = "url", typeAffinity = ColumnInfo.TEXT)
    var url: String,
    // http请求头配置
    @Expose
    @ColumnInfo(name = "headerConfig", typeAffinity = ColumnInfo.TEXT)
    var headerConfig: String,
    // http数据配置
    @Expose
    @ColumnInfo(name = "shareDataConfig", typeAffinity = ColumnInfo.TEXT)
    var dataConfig: String,
)
