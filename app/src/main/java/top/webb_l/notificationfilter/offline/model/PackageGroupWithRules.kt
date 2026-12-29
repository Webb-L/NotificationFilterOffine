package top.webb_l.notificationfilter.offline.model

import top.webb_l.notificationfilter.offline.data.RuleSimpleInfo
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel
import top.webb_l.notificationfilter.offline.model.packages.PackageModel

data class PackageGroupWithRules(
    val packageGroupModule: PackageGroupModel,
    val packages: List<PackageModel>,
    var rules: List<RuleSimpleInfo>
)
