package top.webb_l.notificationfilter.offline.local.packages

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.model.packages.PackageSimpleModel

/**
 * 操作记录到数据库中的应用信息。
 */
@Dao
interface PackageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackage(param: PackageModel): Long

    @Insert
    suspend fun insert(param: PackageModel): Long

    @Update
    suspend fun updatePackage(param: PackageModel): Int

    @Query("DELETE FROM Package WHERE id = :id")
    suspend fun deletePackage(id: Int): Int

    @Query("delete from Package where id in (:deletePackage)")
    suspend fun deleteSelectPackage(deletePackage: MutableList<Int>): Int

    @Query("select id from Package where packageName = :packageName limit 0,1")
    suspend fun findPackageId(packageName: String): Int

    @Query("select name from Package where id = :id limit 0,1")
    suspend fun findIdName(id: Int): String

    @Query("select * from package where id = :id limit 1")
    suspend fun findIdByNotification(id: Int): PackageModel

    @Query("select * from package where id = :id limit 1")
    suspend fun findPackageById(id: Int): PackageModel?

    @Query("select * from Package where packageName = :packageName and uid = :uid limit 1")
    suspend fun findUniquePackageByBoolean(packageName: String, uid: Int): PackageModel?

    @Query("select id from Package where packageName = :packageName and uid = :uid limit 1")
    suspend fun findUniquePackageById(packageName: String, uid: Int): Int

    @Query("select packageName from Package where id = :id limit 0,1")
    suspend fun findIdPackageName(id: Int): String

    @Query("select count(*) from package where name like :name")
    fun queryPackageSize(name: String = "%"): Long

    @Query("select * from package where packageName in (:packageNameList) and uid = :uid;")
    fun findPackageNameRangeByList(packageNameList: List<String>, uid: Int): List<PackageModel>

    @Query("select * from Package where name like :name order by name limit :start,:end")
    fun queryAllPackage(name: String = "%", start: Int = 0, end: Int = 10): List<PackageModel>

    @Query("select * from Package where name like :name and id in (:packageIds) order by name limit :start,:end")
    fun queryAllPackageNotification(
        name: String = "%",
        packageIds: List<Int>,
        start: Int = 0,
        end: Int = 10
    ): List<PackageModel>

    @Query("select * from package where name like :name and not uid = :uid order by name limit :start,:end")
    fun queryAllUidByList(
        name: String,
        uid: Int,
        start: Int = 0,
        end: Int = 10
    ): List<PackageModel>

    @Query("select * from package where name like :name and channels != '' order by name limit :start,:end")
    fun queryAllPackageChannel(
        name: String,
        start: Int = 0,
        end: Int = 10
    ): List<PackageModel>


    @Query("select * from package where name like :name and isSystem = :type order by name limit :start,:end")
    fun queryAllPackageSystem(
        name: String,
        type: Boolean,
        start: Int = 0,
        end: Int = 10
    ): List<PackageModel>

    @Query("select package.* from packageGroupWithPackage join package on packageGroupWithPackage.packageId = package.id where package.name like :name group by package.id order by name limit :start,:end")
    fun queryAllPackageGroup(
        name: String,
        start: Int = 0,
        end: Int = 10
    ): List<PackageModel>

    @Query("select * from package where name like :name and packageName not in (:packageNameList) order by name limit :start,:end")
    fun queryAllNotByList(
        name: String,
        packageNameList: List<String>,
        start: Int = 0,
        end: Int = 10
    ): List<PackageModel>

    /**
     * 根据应用包名返回应用名
     *
     * @param packageName String
     * @return String
     */
    @Query("select name from package where packageName = :packageName limit 1")
    suspend fun queryPackageNameByName(packageName: String): String

    /**
     * 查询开启保存通知的应用。
     * @return MutableList<Int>
     */
    @Query("select id from package where isSaveNotification = 1")
    suspend fun querySaveNotificationByPackageIds(): MutableList<Int>

    /**
     * 查询所有应用。
     * @return MutableList<PackageModel>
     */
    @Query("select * from package order by name")
    suspend fun queryAllPackageByList(): MutableList<PackageModel>

    /**
     * 按照应用Id和搜索内容查询应用。
     * @param content String
     * @param packageIds MutableList<Int>
     * @return MutableList<PackageModel>
     */
    @Query("select * from package where id in (:packageIds) and (name like :content or packageName like :content) order by name")
    suspend fun queryPackageAscNameById(
        content: String,
        packageIds: MutableList<Int>
    ): MutableList<PackageModel>

    /**
     * 按照应用Id和搜索内容查询应用。
     * @param content String
     * @param packageIds MutableList<Int>
     * @return MutableList<PackageModel>
     */
    @Query("select * from package where id in (:packageIds) and (name like :content or packageName like :content) order by name desc")
    suspend fun queryPackageDescNameById(
        content: String,
        packageIds: MutableList<Int>
    ): MutableList<PackageModel>

    /**
     * 按照应用Id和搜索内容查询应用。
     * @param content String
     * @param packageIds MutableList<Int>
     * @return MutableList<PackageModel>
     */
    @Query("select * from package where id in (:packageIds) and (name like :content or packageName like :content) order by packageName")
    suspend fun queryPackageAscPackageNameById(
        content: String,
        packageIds: MutableList<Int>
    ): MutableList<PackageModel>

    /**
     * 按照应用Id和搜索内容查询应用。
     * @param content String
     * @param packageIds MutableList<Int>
     * @return MutableList<PackageModel>
     */
    @Query("select * from package where id in (:packageIds) and (name like :content or packageName like :content) order by packageName desc")
    suspend fun queryPackageDescPackageNameById(
        content: String,
        packageIds: MutableList<Int>
    ): MutableList<PackageModel>

    /**
     * 查询所有应用。
     * @return List<PackageModel>
     */
    @Query("select * from package order by name")
    suspend fun queryAll(): List<PackageModel>

    /**
     * 查询所有应用。
     * @return List<PackageModel>
     */
    @Query("select * from package where id != :packageId order by name")
    suspend fun queryAll(packageId: Int): List<PackageModel>

    /**
     * 根据应用名称搜索应用。
     * @param search String
     * @param packageType String
     * @return List<PackageModel>
     */
    @Query("select * from package where name like :search and isSystem in (:packageType) order by name")
    suspend fun queryListByName(search: String, packageType: List<Int>): List<PackageModel>

    /**
     * 根据应用id查询应用。
     * @param ids List<Int>
     * @return List<PackageModel>
     */
    @Query("select * from package where id in (:ids) order by name")
    suspend fun queryListByIds(ids: List<Int>): List<PackageModel>

    /**
     * 根据应用名称查询应用。
     * @param packageName String
     * @return PackageModel
     */
    @Query("select * from package where packageName = :packageName")
    suspend fun queryPackageByPackageName(packageName: String): PackageModel?

    /**
     * 根据packageName和Uid查询PackageId。
     * @param packageName String
     * @param uid Int
     * @return Int
     */
    @Query("select id from package where packageName = :packageName and uid = :uid")
    suspend fun findIdByPackageAndUid(packageName: String, uid: Int): Int

    /**
     * 查询不保存通知的应用
     * @return List<PackageModel>
     */
    @Query("select * from package where isSaveNotification != 1")
    suspend fun queryNotSaveNotificationByPackages(): List<PackageModel>

    /**
     * 查询 PackageName 和 Uid 查询 Id
     * @param packageName String
     * @param uid Int
     * @return Int
     */
    @Query("select id from package where packageName = :packageName and uid = :uid limit 1")
    suspend fun queryPackageNameAndUidById(packageName: String, uid: Int): Int

    /**
     * 查询 PackageName 和 Uid 查询 PackageModel
     * @param packageName String
     * @param uid Int
     * @return PackageModel?
     */
    @Query("select * from package where packageName = :packageName and uid = :uid limit 1")
    suspend fun queryPackageNameAndUidByModel(packageName: String, uid: Int): PackageModel?

    /**
     * 按 ids 查询 PackageGroups
     * @param ids List<Long>
     * @return List<PackageGroupModel>
     */
    @Query("select packageName from package where id in (:ids) order by name")
    suspend fun queryPackageNamesByIds(ids: List<Int>): List<String>

    /**
     * 根据应用名称和Uid查询应用Id。
     * @param packageName String
     * @param uid Int
     * @return Int?
     */
    @Query("select id from package where packageName = :packageName and uid = :uid")
    suspend fun queryIdByPackageNameAndUid(packageName: String, uid: Int): Long?

    /**
     * 根据Id查询通知渠道并且通知渠道不能为空。
     * @param packageIds MutableSet<Int>
     * @return List<String>
     */
    @Query("select channels from package where id in (:packageIds) and channels != ''")
    suspend fun queryChannelByIds(packageIds: MutableSet<Int>): List<String>

    /**
     * 查询通知渠道并且通知渠道不能为空。
     * @return List<String>
     */
    @Query("select channels from package where channels != ''")
    suspend fun queryChannels(): List<String>

    /**
     * 获取简单的哦数据。
     * @return List<PackageSimpleModel>
     */
    @Query("select id,name,packageName,uid from package order by name")
    suspend fun queryAllPackageSimple(): List<PackageSimpleModel>

    /**
     * 根据应用名称和Uid获取通知渠道。
     * @param packageName String
     * @param uid Int
     * @return String
     */
    @Query("select channels from package where packageName = :packageName and uid = :uid limit 1")
    suspend fun queryChannelByPackageNameAndUid(packageName: String, uid: Int): String

    /**
     * 根据应用Id查询packageName。
     * @param packageId Int
     * @return String
     */
    @Query("select packageName from package where id = :packageId limit 1")
    suspend fun queryPackageNameById(packageId: Int): String

    /**
     * 根据应用Id查询PackageModel。
     * @param packageId Int
     * @return PackageModel
     */
    @Query("select * from package where id = :packageId limit 1")
    suspend fun queryPackageById(packageId: Int): PackageModel

    @Query("select id,name,packageName,uid from package where id = :packageId")
    suspend fun querySimplePackageById(packageId: Int): PackageSimpleModel

    @Query("select name from package where id = :packageId")
    suspend fun queryNameById(packageId: Int): String

    /**
     * 根据包名查询应用Id、名称、报名、uid.
     * @param packageName String
     * @return List<PackageSimpleModel>
     */
    @Query("select id,name,packageName,uid from package where packageName = :packageName")
    suspend fun querySimplePackageByPackageName(packageName: String): List<PackageSimpleModel>

    /**
     * 根据packageIds查询PackageSimpleModel。
     * @param packageIds List<Int>
     * @return List<PackageSimpleModel>
     */
    @Query("select id,name,packageName,uid from package where id in (:packageIds)")
    suspend fun querySimplesByIds(packageIds: List<Int>): List<PackageSimpleModel>
}