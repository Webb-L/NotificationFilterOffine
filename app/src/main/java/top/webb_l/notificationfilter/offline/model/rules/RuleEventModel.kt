package top.webb_l.notificationfilter.offline.model.rules

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose

/**
 * 过滤规则执行的事件
 */
@Entity(tableName = "ruleEvent")
data class RuleEventModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // event
    @Expose
    @ColumnInfo(name = "event", typeAffinity = ColumnInfo.INTEGER)
    val event: Short
) {
    companion object {
        /**
         * List<EventData> To MutableList<RuleEventModel>
         * @param rUid String
         * @param events List<Short>
         * @return MutableList<RuleEventModel>
         */
        fun toModels(rUid: String, events: List<Short>): MutableList<RuleEventModel> =
            mutableListOf<RuleEventModel>().apply {
                for (event in events) {
                    add(
                        RuleEventModel(
                            rUid = rUid,
                            event = event
                        )
                    )
                }
            }
    }
}
