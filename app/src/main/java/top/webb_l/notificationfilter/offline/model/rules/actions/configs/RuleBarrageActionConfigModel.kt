package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.Gson
import com.google.gson.annotations.Expose
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleBarrageData

@Entity(tableName = "ruleBarrageActionConfig")
data class RuleBarrageActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // 显示位置
    @Expose
    @ColumnInfo(name = "position", typeAffinity = ColumnInfo.INTEGER)
    var position: Int = 0,
    // 滚动速度
    @Expose
    @ColumnInfo(name = "speed", typeAffinity = ColumnInfo.INTEGER)
    var speed: Int = 5,
    // time 格式(s)：1
    @Expose
    @ColumnInfo(name = "time", typeAffinity = ColumnInfo.INTEGER)
    var time: Int = 2,
    // 标题
    @Expose
    @ColumnInfo(name = "title", typeAffinity = ColumnInfo.TEXT)
    var title: String = MyApplication.ruleOutputTitleVariable,
    // 副标题
    @Expose
    @ColumnInfo(name = "subtitle", typeAffinity = ColumnInfo.TEXT)
    var subtitle: String = MyApplication.ruleOutputSubTitleVariable,
    // 内容
    @Expose
    @ColumnInfo(name = "content", typeAffinity = ColumnInfo.TEXT)
    var content: String = MyApplication.ruleOutputContentVariable,
    // 弹幕样式
    @Expose
    @ColumnInfo(name = "style", typeAffinity = ColumnInfo.TEXT)
    var style: String = "",
) {
    fun reset() {
        position = 0
        speed = 5
        time = 2
        title = MyApplication.ruleOutputTitleVariable
        subtitle = MyApplication.ruleOutputSubTitleVariable
        content = MyApplication.ruleOutputContentVariable
    }

    fun toData() = RuleBarrageData(
        position = position,
        speed = speed,
        time = time,
        title = title,
        subtitle = subtitle,
        content = content,
        style = try {
            if (style.isNotEmpty()) {
                Gson().fromJson(
                    style,
                    RuleBarrageStyle::class.java
                )
            } else {
                RuleBarrageStyle(
                    background = RuleBarrageStyle.RuleBarrageBackgroundStyle()
                )
            }
        } catch (_: Exception) {
            RuleBarrageStyle(
                background = RuleBarrageStyle.RuleBarrageBackgroundStyle()
            )
        }
    )

    /**
     * 弹幕样式
     */
    data class RuleBarrageStyle(
        var type: Int = 0,
        var displayType: List<Int> = listOf(0, 1, 2, 3),
        var fontStyle: List<RuleBarrageFontStyle> = listOf(
            RuleBarrageFontStyle(1),
            RuleBarrageFontStyle(2),
            RuleBarrageFontStyle(3),
        ),
        var background: RuleBarrageBackgroundStyle
    ) {
        /**
         * 弹幕字体样式
         */
        data class RuleBarrageFontStyle(
            var displayType: Int = 0,
            var size: Int = 10,
            var weight: Int = 0,
            var types: List<Int> = listOf(),
            var startColor: String = "#FF000000",
            var endColor: String = "#FF000000"
        )

        /**
         * 弹幕背景样式
         */
        data class RuleBarrageBackgroundStyle(
            var color: String = "#00000000"
        )
    }
}
