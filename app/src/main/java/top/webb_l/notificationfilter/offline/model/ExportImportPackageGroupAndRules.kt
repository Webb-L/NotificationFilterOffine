package top.webb_l.notificationfilter.offline.model

import top.webb_l.notificationfilter.offline.data.RuleInfoData
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel

data class ExportImportPackageGroupAndRules(
    val packageGroupModule: PackageGroupModel,
    var rules: List<RuleInfoData>
)
