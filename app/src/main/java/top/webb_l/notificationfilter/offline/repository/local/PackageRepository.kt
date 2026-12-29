package top.webb_l.notificationfilter.offline.repository.local

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.model.packages.PackageModel

object PackageRepository {

    /**
     * 根据packageName和uid查重。如果有就返回id。
     * @param packageName String
     * @param uid Int
     * @return Int
     */
    suspend fun findUniquePackageById(packageName: String, uid: Int = 0): Int =
        packageDataBaseDao.packageDao.findUniquePackageById(packageName, uid)


    /**
     * 根据id查询应用。
     * @param id Int
     * @return PackageModule
     */
    suspend fun findIdByPackage(id: Int): PackageModel =
        packageDataBaseDao.packageDao.findIdByNotification(id)

    /**
     * 保存应用名称和包名。
     * @param packageName 应用包名。
     * @param packageManager 应用管理器。
     * @return 应用id。
     */
    suspend fun savePackage(
        packageName: String,
        packageManager: PackageManager,
        uid: Int = 0
    ): Int {
        if (packageDataBaseDao.packageDao.findUniquePackageByBoolean(
                packageName,
                uid
            ) !== null
        ) return 0
        try {
            val application = packageManager.getApplicationInfo(packageName, 0)
            packageDataBaseDao.packageDao.insertPackage(
                PackageModel(
                    0,
                    application.loadLabel(packageManager).toString(),
                    application.packageName,
                    "",
                    uid,
                    isLaunch = packageManager.getLaunchIntentForPackage(
                        packageName
                    ) != null,
                    isSystem = try {
                        val packageInfo = packageManager.getApplicationInfo(
                            packageName,
                            PackageManager.GET_CONFIGURATIONS
                        )
                        (packageInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    } catch (_: Exception) {
                        false
                    }

                )
            )
        } catch (e: Exception) {
            Log.e("TAG", "savePackage: $e")
        }
        return findUniquePackageById(packageName, uid)
    }

    /**
     * 保存应用名称和包名。
     * @param name 应用名称。
     * @param packageName 应用包名。
     * @return 应用id。
     */
    suspend fun savePackage(
        name: String,
        packageName: String,
        uid: Int = 0
    ): Int {
        val packageModel =
            packageDataBaseDao.packageDao.findUniquePackageByBoolean(packageName, uid)
        if (packageModel !== null) return packageModel.id
        try {
            packageDataBaseDao.packageDao.insertPackage(
                PackageModel(
                    0,
                    name,
                    packageName,
                    "",
                    uid,
                )
            )
        } catch (e: Exception) {
            Log.e("TAG", "savePackage: $e")
        }
        return findUniquePackageById(packageName, uid)
    }

    /**
     * 截取部分应用信息。
     * @param name String 包名关键字
     * @param start Int
     * @param end Int
     * @return List<PackageModule>
     */
    fun findAllPackage(
        name: String = "%",
        type: Int,
        packageNameList: List<String> = ArrayList(),
        uid: Int = 0,
        start: Int = 0,
        end: Int = 10
    ) =
        when (type) {
            0 -> packageDataBaseDao.packageDao.queryAllPackage(name, start, end)
            1 -> packageDataBaseDao.packageDao.queryAllNotByList(name, packageNameList, start, end)
            2 -> packageDataBaseDao.packageDao.queryAllUidByList(name, uid, start, end)
            else -> packageDataBaseDao.packageDao.queryAllPackage(name, start, end)
        }

    /**
     * 根据id删除数据。
     * @param id Int
     * @return Boolean
     */
    private suspend fun deleteById(id: Int): Boolean =
        packageDataBaseDao.packageDao.deletePackage(id) != 0

    /**
     * 删除和该应用有关联的数据，比如通知规则。
     * @param id Int?
     */
    suspend fun deletePackageAllData(id: Int?) {
        NotificationRepository.deleteAllNotification(id, true, "%", "%")
        NotificationRepository.deleteAllNotification(id, false, "%", "%")
        deleteById(id!!)
    }

    /**
     * 按照包名和UID查询PackageModel
     * @param packageName String
     * @param uid Int
     * @param packageManager PackageManager
     */
    suspend fun queryPackageByPackageNameUid(
        packageName: String,
        uid: Int,
        packageManager: PackageManager
    ): PackageModel {
        var packageModel =
            packageDataBaseDao.packageDao.queryPackageNameAndUidByModel(packageName, uid)
        if (packageModel == null) {
            val application = packageManager.getApplicationInfo(packageName, 0)
            val id = packageDataBaseDao.packageDao.insert(
                PackageModel(
                    0,
                    application.loadLabel(packageManager).toString(),
                    application.packageName,
                    "",
                    uid,
                    isLaunch = packageManager.getLaunchIntentForPackage(
                        packageName
                    ) != null,
                    isSystem = (application.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                )
            )
            packageModel =
                packageDataBaseDao.packageDao.queryPackageById(id.toInt())
        }
        return packageModel
    }
}