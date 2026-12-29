package top.webb_l.notificationfilter.offline.data

import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleVersion
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleVersionCode
import top.webb_l.notificationfilter.offline.data.export_and_import.ExportImportRuleData
import top.webb_l.notificationfilter.offline.data.export_and_import.NotificationChannelData
import top.webb_l.notificationfilter.offline.data.export_and_import.PackageData
import top.webb_l.notificationfilter.offline.data.export_and_import.PackageGroupData

data class ImOrExportModelData(
    val versionName: String = ruleVersion,
    val versionCode: Int = ruleVersionCode,
    val rules: List<ExportImportRuleData>,
    val packages: List<PackageData.ExportPackageData>,
    val packageGroups: List<PackageGroupData.ExportPackageGroupData>,
    val notificationChannels: List<NotificationChannelData>
)
