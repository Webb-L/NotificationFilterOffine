package top.webb_l.notificationfilter.offline.data.export_and_import

import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel

data class PackageGroupData(
    var type: Int = 0,
    // 应用组名
    var name: String,
    // 所有应用
    val isAllPackage: Boolean,
    // 应用组描述
    var description: String,
    // 应用组
    var packages: List<PackageData>,
    // 规则执行顺序
    var rUIDs: List<String>,
) {
    /**
     * PackageGroupData to toPackageGroupModel
     * @return PackageGroupModel
     */
    fun toModel(): PackageGroupModel {
        val rUIDsString = rUIDs.ifEmpty { listOf() }.toString()
        return PackageGroupModel(
            type = type,
            name = name,
            isAllPackage = isAllPackage,
            description = description,
            rUIDs = rUIDsString.substring(1, rUIDsString.length - 1),
        )
    }

    data class ExportPackageGroupData(
        var id: Long,
        var description: String,
        var packageIds: List<Int>
    )
}
