package top.webb_l.notificationfilter.offline.local.packages

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel

/**
 * 操作记录到数据库中的应用信息。
 */
@Dao
interface PackageGroupDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(packageGroupModel: PackageGroupModel): Long

    @Delete
    suspend fun delete(param: PackageGroupModel)

    @Update
    suspend fun update(param: PackageGroupModel)

    @Update
    suspend fun update(param: List<PackageGroupModel>)

    @Query("delete from packageGroup")
    suspend fun deleteAll()

    @Query("delete from packageGroup where id in (:ids)")
    suspend fun deleteByPIds(ids: List<Long>)

    /**
     * 按名称查询 PackageGroups
     * @param content String
     * @return MutableList<PackageModel>
     */
    @Query("select * from packageGroup where (name like :content) order by isAllPackage desc,isFixed desc,name limit :start, :end")
    suspend fun queryPackageGroupAscByName(
        content: String,
        start: Int,
        end: Int
    ): MutableList<PackageGroupModel>


    /**
     * 按名称查询 PackageGroups
     * @param content String
     * @return MutableList<PackageModel>
     */
    @Query("select * from packageGroup where (name like :content) order by isAllPackage desc,isFixed desc,name desc limit :start, :end")
    suspend fun queryPackageGroupDescByName(
        content: String,
        start: Int,
        end: Int
    ): MutableList<PackageGroupModel>

    /**
     * 按名称查询 PackageGroups
     * @param content String
     * @return MutableList<PackageModel>
     */
    @Query("select * from packageGroup where (description like :content) order by isAllPackage desc,isFixed desc,name limit :start, :end")
    suspend fun queryPackageGroupAscByDescription(
        content: String,
        start: Int,
        end: Int
    ): MutableList<PackageGroupModel>


    /**
     * 按名称查询 PackageGroups
     * @param content String
     * @return MutableList<PackageModel>
     */
    @Query("select * from packageGroup where (description like :content) order by isAllPackage desc,isFixed desc,name desc limit :start, :end")
    suspend fun queryPackageGroupDescByDescription(
        content: String,
        start: Int,
        end: Int
    ): MutableList<PackageGroupModel>

    /**
     * 按 id 查询 PackageModel
     * @param id Long
     * @return PackageGroupModel
     */
    @Query("select * from packageGroup where id = :id")
    suspend fun queryPackageGroupById(id: Long): PackageGroupModel

    /**
     * 查询所有PackageGroup。
     * @return List<PackageGroupModel>
     */
    @Query("select * from packageGroup order by isAllPackage desc,isFixed desc,name")
    suspend fun queryAll(): List<PackageGroupModel>

    /**
     * 按 ids 查询 PackageGroups
     * @param ids List<Long>
     * @return List<PackageGroupModel>
     */
    @Query("select * from packageGroup where id in (:ids) order by isAllPackage desc,isFixed desc,name")
    suspend fun queryPackageGroupsByIds(ids: List<Long>): List<PackageGroupModel>

    /**
     * 按 Name 查询 PackageGroups
     * @param name String
     * @return List<PackageGroupModel>
     */
    @Query("select * from packageGroup where name like :name order by isAllPackage desc,isFixed desc,name")
    suspend fun queryPackageGroupsByName(
        name: String,
    ): List<PackageGroupModel>

    /**
     * 按 Name 查询 PackageGroups
     * @param name String
     * @param start Int
     * @param end Int
     * @return List<PackageGroupModel>
     */
    @Query("select * from packageGroup where name like :name order by isAllPackage desc,isFixed desc,name limit :start,:end")
    suspend fun queryPackageGroupsByName(
        name: String,
        start: Int,
        end: Int
    ): List<PackageGroupModel>

    /**
     * 按 Name和Type 查询 PackageGroups
     * @param name String
     * @param type Int
     * @param start Int
     * @param end Int
     * @return List<PackageGroupModel>
     */
    @Query("select * from packageGroup where name like :name and type = :type order by isAllPackage desc,isFixed desc,name limit :start,:end")
    suspend fun queryPackageGroupsByNameAndType(
        name: String,
        type: Int,
        start: Int,
        end: Int
    ): List<PackageGroupModel>

    /**
     * 按 Name和isAllPackage 查询 PackageGroups
     * @param name String
     * @param isAllPackage Boolean
     * @param start Int
     * @param end Int
     * @return List<PackageGroupModel>
     */
    @Query("select * from packageGroup where name like :name and isAllPackage = :isAllPackage order by isAllPackage desc,isFixed desc,name limit :start,:end")
    suspend fun queryPackageGroupsByNameAndIsAllPackage(
        name: String,
        isAllPackage: Boolean,
        start: Int,
        end: Int
    ): List<PackageGroupModel>

    /**
     * 查询所有RUID。
     * @return List<String>
     */
    @Query("select rUIDs from packageGroup where rUIDs != ''")
    suspend fun queryAllRUID(): List<String>

    /**
     * 按包PackageIds和isAllPackage查询PackageGroupModel
     * @return List<PackageGroupModel>
     */
    @Query("select * from packageGroup where rUIDs != '' and (id in (:packageIds) or isAllPackage = 1) and type = 0")
    suspend fun queryPackageGroupByPackageIdsAndAllPackage(
        packageIds: List<Long>
    ): List<PackageGroupModel>

    /**
     * 根据RUID查询PackageGroup。
     * @param rUid String
     * @return List<PackageGroupModel>
     */
    @Query("select * from packageGroup where rUIDs like :rUid")
    suspend fun queryPackageGroupsByRUID(rUid: String): List<PackageGroupModel>

    /**
     * 根据RUID查询PackageGroupId。
     * @param rUid String
     * @return List<Long>
     */
    @Query("select id from packageGroup where rUIDs like :rUid")
    suspend fun queryPackageGroupIdsByRUID(rUid: String): List<Long>

    /**
     * 查询唯一的PackageGroup返回Id
     * @param type Int
     * @param allPackage Boolean
     * @param name String
     * @param description String
     * @return Long?
     */
    @Query("select id from packageGroup where type = :type and isAllPackage = :allPackage and name = :name and description = :description")
    suspend fun queryIdByOnlyPackageGroup(
        type: Int,
        allPackage: Boolean,
        name: String,
        description: String,
    ): Long?

    /**
     * 查询不包含的应用组。
     * @return List<PackageGroupModel>
     */
    @Query("select * from packageGroup where type = 1")
    suspend fun queryNotContainPackageGroups(): List<PackageGroupModel>

    /**
     * 根据id查询应用组名称。
     * @param packageGroupId Long
     * @return String
     */
    @Query("select name from packageGroup where id = :packageGroupId")
    suspend fun queryNameById(packageGroupId: Long): String


    /**
     * 根据应用组描述和应用id查询应用组
     *
     * @param description
     * @param packageIds
     * @return
     */
    @Query("select packageGroup.* from packageGroup inner join packageGroupWithPackage on packageGroup.id = packageGroupWithPackage.packageGroupId where packageGroup.description = :description and packageGroupWithPackage.packageId in (:packageIds) group by packageGroupWithPackage.packageId limit 1")
    suspend fun findUniqueDescriptionPackageIdsByBoolean(
        description: String,
        packageIds: List<Int>
    ): PackageGroupModel?
}