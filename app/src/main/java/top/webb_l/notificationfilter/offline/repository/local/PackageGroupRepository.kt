package top.webb_l.notificationfilter.offline.repository.local

import android.util.Log
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.data.export_and_import.PackageGroupData
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupWithPackageModel
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.model.rules.RuleModel

object PackageGroupRepository {
    /**
     * 按 PackageId 查询规则。
     * @param packageId Int
     * @param searchContent String
     * @return List<RuleModel>
     */
    suspend fun queryRulesByPackageId(packageId: Int, searchContent: String): List<RuleModel> {
        val rUIDs = queryRUIDsByPackageId(packageId)
        return ruleDataBaseDao.ruleDao.queryRulesByRUIDAndSearchName(rUIDs, searchContent)
    }

    /**
     * 按 PackageId 查询RUIDs。
     * @param packageId Int
     * @return List<String>
     */
    suspend fun queryRUIDsByPackageId(packageId: Int): List<String> {
        val rUIDs = mutableSetOf<String>()
        for (packageGroup in queryPackageGroupsByPackageId(packageId)) {
            rUIDs.addAll(packageGroup.rUIDs.split(", "))
        }
        return rUIDs.toList()
    }

    /**
     * 按 PackageId 查询包组
     * @param packageId Int
     * @return List<PackageGroupModel>
     */
    suspend fun queryPackageGroupsByPackageId(packageId: Int): List<PackageGroupModel> =
        packageDataBaseDao.packageGroupDao.queryPackageGroupsByIds(
            packageDataBaseDao.packageGroupWithPackageDao.queryPackageGroupIdsByPackageId(packageId)
        )

    /**
     * 将规则添加到对于的应用组。
     * @param rUid String
     * @param packageGroupModels Set<PackageGroupModel>
     */
    suspend fun addRule(rUid: String, packageGroupModels: Set<PackageGroupModel>): Unit =
        packageDataBaseDao.packageGroupDao.update(packageGroupModels.filter {
            it.addRule(rUid)
            true
        })

    /**
     * 添加多个规则。
     * @param rUIds List<String>
     * @param packageGroupModule PackageGroupModel
     */
    suspend fun addRules(rUIds: List<String>, packageGroupModule: PackageGroupModel) {
        packageDataBaseDao.packageGroupDao.update(packageGroupModule.apply {
            this.addRules(rUIds)
        })
    }

    /**
     * 查询所有RUID。
     * @return MutableSet<String>
     */
    suspend fun queryAllRUID() = mutableSetOf<String>().apply {
        for (rids in packageDataBaseDao.packageGroupDao.queryAllRUID()) {
            addAll(rids.split(", "))
        }
    }

    /**
     * 移除rUid。
     * @param rUid String
     * @param packageGroupId Long
     */
    suspend fun removeRule(rUid: String, packageGroupId: Long) {
        packageDataBaseDao.packageGroupDao.apply {
            update(queryPackageGroupById(packageGroupId).apply {
                removeRule(rUid)
            })
        }
    }

    /**
     * 根据PackageIds删除应用组和相关数据。
     * @param deletePackage List<Long>
     */
    suspend fun deleteByPackageGroupIds(deletePackage: List<Long>) {
        packageDataBaseDao.apply {
            packageGroupDao.deleteByPIds(deletePackage)
            packageGroupWithPackageDao.deleteByPackageGroupIds(deletePackage)
        }
    }

    /**
     * 将导入的PackageGroupData保存。
     * @param packageGroup PackageGroupData
     */
    suspend fun savePackageGroup(packageGroup: PackageGroupData) {
        var packageGroupId =
            packageDataBaseDao.packageGroupDao.queryIdByOnlyPackageGroup(
                packageGroup.type,
                packageGroup.isAllPackage,
                packageGroup.name,
                packageGroup.description,
            )

        // 保存应用组
        if (packageGroupId == null) {
            packageGroupId =
                packageDataBaseDao.packageGroupDao.insert(packageGroup.toModel())
        }
        // 保存应用组的应用
        packageDataBaseDao.packageGroupWithPackageDao.deleteByPackageGroupId(packageGroupId)
        for (packageData in packageGroup.packages) {
            // 查询应用是否存在。
            var packageId =
                packageDataBaseDao.packageDao.queryIdByPackageNameAndUid(
                    packageData.packageName,
                    packageData.uid
                )
            // 应用不存在创建新的应用数据。
            if (packageId == null || packageId == 0L) {
                packageId = packageDataBaseDao.packageDao.insert(packageData.toModel())
            }
            packageDataBaseDao.packageGroupWithPackageDao.insert(
                PackageGroupWithPackageModel(
                    packageGroupId = packageGroupId,
                    packageId = packageId.toInt()
                )
            )
        }
    }


    /**
     * 保存应用组描述和应用id。
     * @param description 应用组描述。
     * @param packageIds 应用组应用id。
     * @return 应用组id。
     */
    suspend fun savePackageGroup(
        description: String,
        packageIds: List<Int>,
    ): Long {
        val packageGroup =
            packageDataBaseDao.packageGroupDao.findUniqueDescriptionPackageIdsByBoolean(
                description,
                packageIds
            )
        if (
            packageGroup != null &&
            packageGroup.getPackageIds().containsAll(packageIds)
        ) return packageGroup.id
        var packageGroupId: Long = 0
        try {
            packageGroupId =
                packageDataBaseDao.packageGroupDao.insert(PackageGroupModel(description = description))
            for (packageId in packageIds) {
                packageDataBaseDao.packageGroupWithPackageDao.insert(
                    PackageGroupWithPackageModel(
                        packageGroupId = packageGroupId,
                        packageId = packageId
                    )
                )
            }
        } catch (e: Exception) {
            Log.e("TAG", "savePackage: $e")
        }

        return packageGroupId
    }

    /**
     * 快速创建应用组。
     * @param packageModel PackageModel
     * @return Long
     */
    suspend fun quickCreate(packageModel: PackageModel): Long {
        // 创建
        val packageGroupId: Long = packageDataBaseDao.packageGroupDao.insert(
            PackageGroupModel(
                type = 0,
                name = packageModel.name,
                description = "${packageModel.name}(${packageModel.uid})",
                isAllPackage = false,
                rUIDs = "",
            )
        )
        packageDataBaseDao.packageGroupWithPackageDao.insert(
            PackageGroupWithPackageModel(
                packageGroupId = packageGroupId,
                packageId = packageModel.id
            )
        )
        return packageGroupId
    }

    /**
     * 删除应用组。
     * @param packageGroup PackageGroupModel
     */
    suspend fun delete(packageGroup: PackageGroupModel) {
        packageDataBaseDao.packageGroupWithPackageDao.deleteByPackageGroupId(packageGroup.id)
        packageDataBaseDao.packageGroupDao.delete(
            packageGroup
        )
    }
}