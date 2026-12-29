package top.webb_l.notificationfilter.offline.model.rules

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose

/**
 * 过滤规则匹配信道
 */
@Entity(tableName = "ruleRange")
data class RuleRangeModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // range
    @Expose
    @ColumnInfo(name = "range", typeAffinity = ColumnInfo.INTEGER)
    val range: Short,
) {
    companion object {
        /**
         * List<RangeData> To MutableList<RuleRangeModel>
         * @param rUid String
         * @param ranges List<Short>
         * @return MutableList<RuleRangeModel>
         */
        fun toModels(rUid: String, ranges: List<Short>): MutableList<RuleRangeModel> =
            mutableListOf<RuleRangeModel>().apply {
                for (range in ranges) {
                    add(
                        RuleRangeModel(
                            rUid = rUid,
                            range = range
                        )
                    )
                }
            }
    }
}
