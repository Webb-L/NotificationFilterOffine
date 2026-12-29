package top.webb_l.notificationfilter.offline.data.export_and_import

import top.webb_l.notificationfilter.offline.model.packages.PackageModel

data class PackageData(
    var name: String,
    var packageName: String,
    val uid: Int,
) {
    /**
     * PackageData To PackageModel
     * @return PackageModel
     */
    fun toModel() = PackageModel(
        name = name,
        packageName = packageName,
        uid = uid,
        channels = ""
    )

    data class ExportPackageData(
        var id: Int,
        var name: String,
        var packageName: String,
        var type: Int,
        val uid: Int,
    )
}
