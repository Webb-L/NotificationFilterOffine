package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOpenWidgetData

@Entity(tableName = "ruleOpenWidgetActionConfig")
data class RuleOpenWidgetActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    @ColumnInfo(name = "displayType", typeAffinity = ColumnInfo.INTEGER)
    var displayType: Int = 0,
    @ColumnInfo(name = "locationType", typeAffinity = ColumnInfo.INTEGER)
    var locationType: Int = 5,
    @ColumnInfo(name = "alpha", typeAffinity = ColumnInfo.INTEGER)
    var alpha: Int = 100,
    @ColumnInfo(name = "width", typeAffinity = ColumnInfo.INTEGER)
    var width: Int = 300,
    @ColumnInfo(name = "height", typeAffinity = ColumnInfo.INTEGER)
    var height: Int = 300,
    @ColumnInfo(name = "x", typeAffinity = ColumnInfo.INTEGER)
    var x: Int = 0,
    @ColumnInfo(name = "y", typeAffinity = ColumnInfo.INTEGER)
    var y: Int = 0,
    @ColumnInfo(name = "widgetId", typeAffinity = ColumnInfo.INTEGER)
    var widgetId: Int = 0,
    @ColumnInfo(name = "packageName", typeAffinity = ColumnInfo.TEXT)
    var packageName: String = "",
    @ColumnInfo(name = "className", typeAffinity = ColumnInfo.TEXT)
    var className: String = "",
) {
    fun toData() = RuleOpenWidgetData(
        displayType, locationType, alpha, width, height, x, y, widgetId, packageName, className
    )
}
