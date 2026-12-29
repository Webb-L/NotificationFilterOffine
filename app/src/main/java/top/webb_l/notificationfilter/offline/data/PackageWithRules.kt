package top.webb_l.notificationfilter.offline.data

import top.webb_l.notificationfilter.offline.model.packages.PackageModel

data class PackageWithRules(
    val packageModule: PackageModel,
    var rules: MutableList<RuleInfoData>
)
