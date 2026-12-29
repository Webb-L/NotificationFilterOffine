package top.webb_l.notificationfilter.offline.data.export_and_import

data class PackageWithRuleData(
    val packageData: PackageData,
    val rules: MutableList<ExportImportRuleData>
)
