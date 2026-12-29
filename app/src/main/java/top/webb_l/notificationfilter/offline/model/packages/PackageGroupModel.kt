package top.webb_l.notificationfilter.offline.model.packages

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.data.RuleSimpleInfo
import top.webb_l.notificationfilter.offline.data.export_and_import.PackageGroupData

@Entity(tableName = "packageGroup")
data class PackageGroupModel(
    // ID
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id", typeAffinity = ColumnInfo.INTEGER)
    var id: Long = 0,
    @ColumnInfo(name = "type", typeAffinity = ColumnInfo.INTEGER)
    var type: Int = 0,
    // 所有应用
    @ColumnInfo(name = "isAllPackage", typeAffinity = ColumnInfo.INTEGER)
    var isAllPackage: Boolean = false,
    // 置顶应用组
    @ColumnInfo(name = "isFixed", typeAffinity = ColumnInfo.INTEGER)
    var isFixed: Boolean = false,
    // 应用组名
    @ColumnInfo(name = "name", typeAffinity = ColumnInfo.TEXT)
    var name: String = "",
    // 应用组描述
    @ColumnInfo(name = "description", typeAffinity = ColumnInfo.TEXT)
    var description: String,
    // 规则执行顺序
    @ColumnInfo(name = "rUIDs", typeAffinity = ColumnInfo.TEXT)
    var rUIDs: String = "",
) {
    suspend fun getPackageIds() =
        packageDataBaseDao.packageGroupWithPackageDao.queryPackageIdsByPackageGroupId(
            id
        )

    /**
     * 把rUid字符串转成Set
     * @return MutableSetOf<String>
     */
    private fun rUidStringToSet() = mutableSetOf<String>().apply {
        if (rUIDs.isNotEmpty()) addAll(rUIDs.split(", "))
    }

    /**
     * 把rUidSet转成字符串
     * @param rIds Collection<String>
     */
    fun rUidSetToString(rIds: Collection<String>) {
        val rUIDstoString = rIds.toString()
        rUIDs = rUIDstoString.substring(1, rUIDstoString.length - 1)
    }

    /**
     * 获取所有RuIds。
     * @return MutableSetOf<String>
     */
    fun getRuIds() = rUidStringToSet()

    /**
     * 添加规则。
     * @param rUid String
     */
    fun addRule(rUid: String) = rUidSetToString(rUidStringToSet().apply {
        add(rUid)
    })


    /**
     * 移除规则。
     * @param rUid String
     */
    fun removeRule(rUid: String) {
        if (rUIDs.isEmpty()) return
        rUidSetToString(rUidStringToSet().apply {
            remove(rUid)
        })
    }

    /**
     * 添加多个规则。
     * @param rUIds List<String>
     */
    fun addRules(rUIds: List<String>) = rUidSetToString(rUidStringToSet().apply {
        addAll(rUIds)
    })

    /**
     * 根据规则保存顺序查询规则
     */
    suspend fun getSortRuleSimple() = mutableListOf<RuleSimpleInfo.RuleSimple>().apply {
        if (rUIDs.isNotEmpty()) {
            val rUIDs =
                rUIDs.split(", ")
            for (rUID in rUIDs) {
                val ruleSimple =
                    ruleDataBaseDao.ruleDao.querySimpleByRUID(rUID) ?: RuleSimpleInfo.RuleSimple(
                        rUID,
                        rUID,
                        "",
                        isUse = false,
                        isFixed = false,
                        isLock = false
                    )
                add(ruleSimple)
            }
        }
    }

    /**
     * 根据规则保存顺序查询规则
     */
    suspend fun getSortRuleSimpleInfo() = mutableListOf<RuleSimpleInfo>().apply {
        for (ruleSimple in getSortRuleSimple()) {
            add(ruleSimple.toRuleSimpleInfo())
        }
    }

    fun toExportPackageGroupData(packageIds: List<Int>) =
        PackageGroupData.ExportPackageGroupData(id, description, packageIds)
}
