package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import top.webb_l.notificationfilter.offline.model.rules.RuleWithPackageModel

@Dao
interface RuleWithPackageDao {
    /**
     * 插入单条规则
     * @param rule RuleWithPackageModel
     * @return Long
     */
    @Insert
    suspend fun insert(rule: List<RuleWithPackageModel>): LongArray

    /**
     * 插入多条规则
     * @param rule RuleWithPackageModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg rule: RuleWithPackageModel): List<Long>

    /**
     * 删除单条数据
     * @param rule RuleWithPackageModel
     */
    @Delete
    suspend fun delete(rule: RuleWithPackageModel)

    /**
     * 删除多条数据
     * @param rule RuleWithPackageModel
     */
    @Delete
    suspend fun delete(vararg rule: RuleWithPackageModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleWithPackage where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 根据packageId移除数据
     *
     * @param packageId Int
     */
    @Query("delete from ruleWithPackage where packageId = :packageId")
    suspend fun deleteByPackageId(packageId: Int): Int

    /**
     * 删除所有数据
     */
    @Query("delete from ruleWithPackage")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleWithPackage where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param rule RuleWithPackageModel
     */
    @Update
    suspend fun update(rule: RuleWithPackageModel)

    /**
     * 更新多条数据
     * @param rule RuleWithPackageModel
     */
    @Update
    suspend fun update(rule: List<RuleWithPackageModel>)

    /**
     * 根据规则RUID查找数据
     * @param rUid String
     * @return List<RuleWithPackageModel>
     */
    @Query("select * from ruleWithPackage where rUid = :rUid")
    suspend fun queryRUidByList(rUid: String): List<RuleWithPackageModel>

    /**
     * 根据规则RUID和应用组id查找数据
     * @param rUid String
     * @return List<RuleWithPackageModel>
     */
    @Query("select * from ruleWithPackage where rUid = :rUid and packageGroupId = 0")
    suspend fun queryRUidPackageGroupIdNullByList(rUid: String): List<RuleWithPackageModel>

    @Query("select * from ruleWithPackage where rUid = :rUid and packageGroupId != 0")
    suspend fun queryPackageGroupIdsByRUId(rUid: String): List<RuleWithPackageModel>

    /**
     * 根据RUID查询导出应用Id
     * @param rUid String
     * @return List<Int>
     */
    @Query("select packageId from ruleWithPackage where rUid = :rUid group by packageId")
    suspend fun queryExportPackageIdsByRuId(rUid: String): List<Int>

    /**
     * 根据应用Id查询RUID
     * @param rUid String
     * @return List<Int>
     */
    @Query("select packageId from ruleWithPackage where rUid = :rUid and packageGroupId = 0 group by packageId")
    suspend fun queryPackageIdsByRuId(rUid: String): List<Int>

    /**
     * 根据应用组Id查询RUID
     * @param rUid String
     * @return List<Int>
     */
    @Query("select packageGroupId from ruleWithPackage where rUid = :rUid and packageGroupId != 0 group by packageGroupId")
    suspend fun queryPackageGroupIdsByRuId(rUid: String): List<Long>

    /**
     * 根据RUID查询应用Id
     * @param packageId Int
     * @return List<String>
     */
    @Query("select rUid from ruleWithPackage where packageId = :packageId group by rUid")
    suspend fun queryRuIdsByPackageId(packageId: Int): List<String>

    /**
     * 根据packageId查询出能够使用的规则Id。
     * @param packageId Int
     * @return List<String>
     */
    @Query("select rUid from ruleWithPackage where packageId = :packageId and type = 0 group by rUid")
    suspend fun queryRuIdsByPackageIdUse(packageId: Int): List<String>

    /**
     * 查询能够给所有应用使用的规则。
     * @return List<String>
     */
    @Query("select rUid from ruleWithPackage where packageId = 0 and type = 0 group by rUid")
    suspend fun queryRuIdsByAllPackageIdUse(): List<String>

    /**
     * 查询能够给所有应用使用的规则。
     * @return List<RuleWithPackageModel>
     */
    @Query("select * from ruleWithPackage where type = 1 group by rUid")
    suspend fun queryRuIdsByPackageIdNotUse(): List<RuleWithPackageModel>

    /**
     * 根据应用Id和rUid查询类型。
     */
    @Query("select type from ruleWithPackage where packageId = :packageId and rUid = :rUid limit 1")
    suspend fun queryTypeByPackageIdRUid(packageId: Int, rUid: String): Int
}