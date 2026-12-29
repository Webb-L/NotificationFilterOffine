package top.webb_l.notificationfilter.offline.local.packages

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupWithPackageModel

/**
 * 操作记录到数据库中的应用信息。
 */
@Dao
interface PackageGroupWithPackageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(packageGroupModel: PackageGroupWithPackageModel): Long

    @Delete
    suspend fun delete(param: PackageGroupWithPackageModel)

    @Update
    suspend fun update(param: PackageGroupWithPackageModel)

    @Update
    suspend fun update(param: List<PackageGroupWithPackageModel>)

    @Query("delete from packageGroupWithPackage")
    suspend fun deleteAll()

    /**
     * 根据PackageGroupId删除数据。
     * @param packageGroupId Long
     */
    @Query("delete from packageGroupWithPackage where packageGroupId = :packageGroupId")
    suspend fun deleteByPackageGroupId(packageGroupId: Long)

    /**
     * 根据PackageGroupIds删除数据。
     * @param packageGroupIds List<Long>
     */
    @Query("delete from packageGroupWithPackage where packageGroupId in (:packageGroupIds)")
    suspend fun deleteByPackageGroupIds(packageGroupIds: List<Long>)


    /**
     * 根据PackageId删除数据。
     * @param packageId Int
     */
    @Query("delete from packageGroupWithPackage where packageId = :packageId")
    suspend fun deleteByPackageId(packageId: Int): Int

    /**
     * 根据应用组ID查询关联的应用ID。
     * @param packageGroupId Long
     * @return List<Int>
     */
    @Query("select packageId from packageGroupWithPackage where packageGroupId in (:packageGroupId) group by packageId")
    suspend fun queryPackageIdsByPackageGroupId(packageGroupId: Long): List<Int>

    /**
     * 根据应用组ID查询关联的应用ID。
     * @param packageGroupId Long
     * @return List<Int>
     */
    @Query("select packageId from packageGroupWithPackage where packageGroupId in (:packageGroupId)")
    suspend fun queryPackageIdsByPackageGroupId(packageGroupId: List<Long>): List<Int>

    /**
     * 根据应用ID查询关联的应用组ID。
     * @param packageId Int
     * @return List<Long>
     */
    @Query("select packageGroupId from packageGroupWithPackage where packageId in (:packageId)")
    suspend fun queryPackageGroupIdsByPackageId(packageId: Int): List<Long>

    /**
     * 查询所有packageId
     * @return List<Int>
     */
    @Query("select packageId from packageGroupWithPackage group by packageId")
    suspend fun queryPackageIds(): List<Int>

    /**
     * 根据 PackageId 查询出现应用组的数量。
     * @param packageId Int
     * @return Int?
     */
    @Query("select count(packageGroupId) from packageGroupWithPackage where packageId = :packageId group by packageGroupId")
    suspend fun queryPackageGroupSizeByPackageId(packageId: Int): Int?

    /**
     * 根据PackageGroupIds查询PackageId。
     * @param packageGroupIds List<Long>
     * @return List<Int>
     */
    @Query("select packageId from packageGroupWithPackage where packageGroupId in (:packageGroupIds) group by packageGroupId")
    suspend fun queryPackageIdsByPackageGroupIds(packageGroupIds: List<Long>): List<Int>
}