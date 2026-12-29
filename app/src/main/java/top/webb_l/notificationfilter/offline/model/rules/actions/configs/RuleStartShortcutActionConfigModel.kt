package top.webb_l.notificationfilter.offline.model.rules.actions.configs

import android.content.Intent
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleShortcutData
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleStartShortcutActionConfigViewModel

@Entity(tableName = "ruleStartShortcutActionConfig")
data class RuleStartShortcutActionConfigModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Int = 0,
    // rUID
    @ColumnInfo(name = "rUid", typeAffinity = ColumnInfo.TEXT)
    var rUid: String,
    // activity name
    @ColumnInfo(name = "label", typeAffinity = ColumnInfo.TEXT)
    var label: String,
    @ColumnInfo(name = "action", typeAffinity = ColumnInfo.TEXT)
    var action: String,
    @ColumnInfo(name = "categories", typeAffinity = ColumnInfo.TEXT)
    var categories: String,
    @ColumnInfo(name = "activity", typeAffinity = ColumnInfo.TEXT)
    var activity: String,
    @ColumnInfo(name = "data", typeAffinity = ColumnInfo.TEXT)
    var data: String,
    @ColumnInfo(name = "flags", typeAffinity = ColumnInfo.TEXT)
    var flags: String,
    @ColumnInfo(name = "packageName", typeAffinity = ColumnInfo.TEXT)
    var packageName: String,
    @ColumnInfo(name = "type", typeAffinity = ColumnInfo.TEXT)
    var type: String,
    @ColumnInfo(name = "config", typeAffinity = ColumnInfo.TEXT)
    var config: String = "[]",
) {
    /**
     * RuleStartShortcutActionConfigModel To RuleStartShortcutActionConfigViewModel
     * @return RuleStartShortcutActionConfigViewModel
     */
    fun toViewModel() = RuleStartShortcutActionConfigViewModel(
        label = label,
        action = action,
        categories = if (categories.isEmpty())
            setOf()
        else
            categories.split(", ").toSet(),
        activity = activity,
        data = data,
        flags = if (flags.isEmpty()) listOf() else flags.split(", ").map { it.toInt() },
        packageName = packageName,
        type = type,
        config = config
    )

    fun toData() = RuleShortcutData(
        label = label,
        action = action,
        categories = if (categories.isEmpty())
            setOf()
        else
            categories.split(", ").toSet(),
        activity = activity,
        data = data,
        flags = (
                if (flags.isEmpty())
                    listOf()
                else
                    flags.split(", ").map { it.toInt() }
                ).toSet(),
        packageName = packageName,
        type = type,
        config = config
    )

    fun reset() {
        label = ""
        action = ""
        categories = ""
        activity = ""
        data = ""
        flags = ""
        packageName = ""
        type = ""
        config = "[]"
    }

    companion object {
        /**
         * RuleShortcutData To RuleStartShortcutActionConfigModel
         * @param rUid String
         * @param shortcuts List<RuleShortcutData>
         */
        fun toModels(rUid: String, shortcuts: List<RuleShortcutData>) =
            mutableListOf<RuleStartShortcutActionConfigModel>().apply {
                for (shortcut in shortcuts) {
                    val categoriesString = shortcut.categories.toString()
                    val flagString =
                        (if (shortcut.flags.isEmpty()) listOf(Intent.FLAG_ACTIVITY_NEW_TASK) else shortcut.flags).toString()
                    add(
                        RuleStartShortcutActionConfigModel(
                            rUid = rUid,
                            label = shortcut.label,
                            action = shortcut.action,
                            categories = categoriesString.substring(1, categoriesString.length - 1),
                            activity = shortcut.activity,
                            data = shortcut.data,
                            flags = flagString.substring(0, flagString.length - 1),
                            packageName = shortcut.packageName,
                            type = shortcut.type,
                            config = shortcut.config
                        )
                    )
                }
            }
    }
}