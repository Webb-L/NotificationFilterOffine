package top.webb_l.notificationfilter.offline.model.rules

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import com.google.gson.reflect.TypeToken

@Entity(
    tableName = "ruleOtherConfig"
)
data class RuleOtherConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 规则其他配置
    @Expose
    @ColumnInfo(name = "config", typeAffinity = ColumnInfo.TEXT)
    var config: String,
) {
    companion object {
        /**
         * Config To RuleOtherConfigModel
         * @param rUid String
         * @param config String
         * @return RuleOtherConfigModel
         */
        fun toModel(rUid: String, config: String): RuleOtherConfigModel =
            RuleOtherConfigModel(rUid = rUid, config = config)
    }
}

data class RuleConfig(
    var sort: List<RuleSortModel> = listOf()
)

/**
 * 用于排序规则。
 */
data class RuleSortModel(
    var packageId: Int,
    var sort: Int
) {
    companion object {
        val sortType = TypeToken.getParameterized(List::class.java, RuleSortModel::class.java).type
    }
}
