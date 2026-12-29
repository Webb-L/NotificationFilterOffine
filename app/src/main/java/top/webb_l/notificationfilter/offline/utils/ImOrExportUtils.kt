package top.webb_l.notificationfilter.offline.utils

import android.app.NotificationChannel
import android.util.Log
import com.google.gson.Gson
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationManager
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.data.ImOrExportModelData
import top.webb_l.notificationfilter.offline.data.export_and_import.ExportImportRuleData
import top.webb_l.notificationfilter.offline.data.export_and_import.NotificationChannelData
import top.webb_l.notificationfilter.offline.data.export_and_import.PackageData.ExportPackageData
import top.webb_l.notificationfilter.offline.data.export_and_import.PackageGroupData.ExportPackageGroupData
import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.model.rules.RuleWithPackageModel
import top.webb_l.notificationfilter.offline.repository.local.PackageGroupRepository
import top.webb_l.notificationfilter.offline.repository.local.PackageRepository
import top.webb_l.notificationfilter.offline.repository.local.RuleRepository

object ImOrExportUtils {
    private const val TAG = "ImOrExportUtils"
    suspend fun exports(): ImOrExportModelData =
        exportRules(ruleDataBaseDao.ruleDao.queryRulesByFree())

    /**
     * 备份规则。
     * @return String
     */
    suspend fun backup(): ImOrExportModelData = exportRules(ruleDataBaseDao.ruleDao.queryAll())

    suspend fun imports(ruleString: String): List<Int> {
        try {
            val imOrExportModelData = Gson().fromJson(ruleString, ImOrExportModelData::class.java)
            val packageIdMap = mutableMapOf<Int, ExportPackageData>()
            for (packageData in imOrExportModelData.packages) {
                packageIdMap[packageData.id] = packageData.apply {
                    id = PackageRepository.savePackage(
                        packageData.name,
                        packageData.packageName,
                        packageData.uid
                    )
                }
            }

            val packageGroupIdMap = mutableMapOf<Long, ExportPackageGroupData>()
            for (packageGroup in imOrExportModelData.packageGroups) {
                val packageGroupPackageIds =
                    packageGroup.packageIds.mapNotNull { packageIdMap[it]?.id }
                packageGroupIdMap[packageGroup.id] = packageGroup.apply {
                    packageGroup.id = PackageGroupRepository.savePackageGroup(
                        description,
                        packageGroupPackageIds
                    )
                }
            }
            return import(imOrExportModelData, packageIdMap, packageGroupIdMap)
        } catch (e: Exception) {
            Log.e(TAG, "imports: $e")
        }
        // 规则 应用 应用组 通知渠道
        return listOf(0, 0, 0, 0)
    }

    suspend fun import(
        imOrExportModelData: ImOrExportModelData,
        packageIdMap: MutableMap<Int, ExportPackageData>,
        packageGroupIdMap: MutableMap<Long, ExportPackageGroupData>
    ): List<Int> {
        val packageCount: Int = imOrExportModelData.packages.size
        val packageGroupCount: Int = imOrExportModelData.packageGroups.size
        for (exportImportRule in imOrExportModelData.rules) {
            ruleDataBaseDao.ruleWithPackageDao.deleteByRUidAll(exportImportRule.rule.rUid)
            Log.e(TAG, "import: ${exportImportRule.packageIds}")
            for (packageId in exportImportRule.packageIds) {
                if (packageId == 0) {
                    ruleDataBaseDao.ruleWithPackageDao.insert(
                        RuleWithPackageModel(
                            rUid = exportImportRule.rule.rUid,
                            type = 0,
                            packageId = 0,
                            packageGroupId = 0
                        )
                    )
                } else {
                    val packageGroupData =
                        exportImportRule.packageGroupIds.map { packageGroupIdMap[it] }
                    val filterPackageGroup =
                        packageGroupData.find { it!!.packageIds.contains(packageId) }
                    packageIdMap[packageId]?.let {
                        ruleDataBaseDao.ruleWithPackageDao.insert(
                            RuleWithPackageModel(
                                rUid = exportImportRule.rule.rUid,
                                type = it.type,
                                packageId = it.id,
                                packageGroupId = filterPackageGroup?.id ?: 0
                            )
                        )
                    }
                }
            }
            RuleRepository.saveImportRule(exportImportRule.toRuleInfoData())
        }

        val ruleCount: Int = imOrExportModelData.rules.size

        for (notificationChannel in imOrExportModelData.notificationChannels) {
            notificationManager.createNotificationChannel(
                NotificationChannel(
                    notificationChannel.channel,
                    notificationChannel.name,
                    notificationChannel.importance
                ).apply {
                    description = notificationChannel.description
                    lockscreenVisibility = notificationChannel.lockscreenVisibility
                    enableLights(notificationChannel.light)
                    enableVibration(notificationChannel.vibration)
                    setShowBadge(notificationChannel.badge)
                    setBypassDnd(notificationChannel.bypassDnd)
                })
        }
        val notificationChannelCount: Int = imOrExportModelData.notificationChannels.size

        return listOf(ruleCount, packageCount, packageGroupCount, notificationChannelCount)
    }

    suspend fun import(
        imOrExportModelData: ImOrExportModelData,
        packageIds: List<Int>
    ) {
        RuleRepository.saveImportRule(imOrExportModelData.rules[0].toRuleInfoData())
        for (notificationChannel in imOrExportModelData.notificationChannels) {
            notificationManager.createNotificationChannel(
                NotificationChannel(
                    notificationChannel.channel,
                    notificationChannel.name,
                    notificationChannel.importance
                ).apply {
                    description = notificationChannel.description
                    lockscreenVisibility = notificationChannel.lockscreenVisibility
                    enableLights(notificationChannel.light)
                    enableVibration(notificationChannel.vibration)
                    setShowBadge(notificationChannel.badge)
                    setBypassDnd(notificationChannel.bypassDnd)
                })
        }
        // 所有应用
        if (packageIds.isEmpty()) {
            ruleDataBaseDao.ruleWithPackageDao.insert(
                RuleWithPackageModel(
                    rUid = imOrExportModelData.rules[0].rule.rUid,
                    type = 0,
                    packageId = 0,
                    packageGroupId = 0
                )
            )
        } else {
            for (packageId in packageIds) {
                ruleDataBaseDao.ruleWithPackageDao.insert(
                    RuleWithPackageModel(
                        rUid = imOrExportModelData.rules[0].rule.rUid,
                        type = 0,
                        packageId = packageId,
                        packageGroupId = 0
                    )
                )
            }
        }
    }

    suspend fun export(rUid: String): ImOrExportModelData =
        exportRules(listOf(ruleDataBaseDao.ruleDao.queryRuleByRUid(rUid)))

    private suspend fun exportRules(exportRules: List<RuleModel>): ImOrExportModelData {
        val packages = mutableSetOf<ExportPackageData>()
        val packageGroups = mutableSetOf<ExportPackageGroupData>()
        val rules = mutableSetOf<ExportImportRuleData>()
        val notificationChannels: MutableSet<NotificationChannelData> = mutableSetOf()

        // 根据rUid查询规则。
        for (rule in exportRules) {
            val packageIds =
                ruleDataBaseDao.ruleWithPackageDao.queryExportPackageIdsByRuId(rule.rUid)
            for (packageModel in packageDataBaseDao.packageDao.queryListByIds(packageIds)) {
                packages.add(
                    packageModel.toExportPackageData(
                        ruleDataBaseDao.ruleWithPackageDao.queryTypeByPackageIdRUid(
                            packageModel.id,
                            rule.rUid
                        )
                    )
                )
            }
            val packageGroupIds =
                ruleDataBaseDao.ruleWithPackageDao.queryPackageGroupIdsByRuId(rule.rUid)
            val packageGroupsIds =
                packageDataBaseDao.packageGroupDao.queryPackageGroupsByIds(packageGroupIds)
            for (packageGroupModel in packageGroupsIds) {
                packageGroups.add(packageGroupModel.toExportPackageGroupData(packageGroupModel.getPackageIds()))
            }

            val exportImportRuleData = rule.toRuleInfoData().toExportImportRuleData()
            exportImportRuleData.packageIds = packageIds
            if (packageGroupIds.isNotEmpty()) {
                exportImportRuleData.packageGroupIds = packageGroupIds
            }
            rules.add(exportImportRuleData)

            try {
                val fixedChannel =
                    notificationManager.getNotificationChannel(exportImportRuleData.fixed!!.channel)
                if (fixedChannel.id != "fixed_default") {
                    notificationChannels.add(
                        NotificationChannelData(
                            fixedChannel.name.toString(),
                            fixedChannel.description,
                            fixedChannel.id,
                            fixedChannel.lockscreenVisibility,
                            fixedChannel.importance,
                            fixedChannel.shouldShowLights(),
                            fixedChannel.shouldVibrate(),
                            fixedChannel.canShowBadge(),
                            fixedChannel.canBypassDnd(),
                        )
                    )
                }
            } catch (_: NullPointerException) {
            }

            try {
                val tipChannel =
                    notificationManager.getNotificationChannel(exportImportRuleData.tip!!.channel)
                if (tipChannel.id != "tip_default") {
                    notificationChannels.add(
                        NotificationChannelData(
                            tipChannel.name.toString(),
                            tipChannel.description,
                            tipChannel.id,
                            tipChannel.lockscreenVisibility,
                            tipChannel.importance,
                            tipChannel.shouldShowLights(),
                            tipChannel.shouldVibrate(),
                            tipChannel.canShowBadge(),
                            tipChannel.canBypassDnd(),
                        )
                    )
                }
            } catch (_: NullPointerException) {
            }
        }

        return ImOrExportModelData(
            rules = rules.toList(),
            packages = packages.toList(),
            packageGroups = packageGroups.toList(),
            notificationChannels = notificationChannels.toList()
        )
    }

    fun toJsonString(imOrExportModelData: ImOrExportModelData): String =
        Gson().toJson(imOrExportModelData)
}