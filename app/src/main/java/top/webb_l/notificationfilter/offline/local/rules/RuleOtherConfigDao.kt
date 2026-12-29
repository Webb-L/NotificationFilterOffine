package top.webb_l.notificationfilter.offline.local.rules

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.RuleOtherConfigModel

@Dao
interface RuleOtherConfigDao {
    /**
     * 插入单条数据
     * @param data RuleOtherConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleOtherConfigModel): Long

    /**
     * 插入多条数据
     * @param data RuleOtherConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleOtherConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param data RuleOtherConfigModel
     */
    @Delete
    suspend fun delete(data: RuleOtherConfigModel)

    /**
     * 删除多条数据
     * @param data RuleOtherConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RuleOtherConfigModel)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleOtherConfig")
    suspend fun deleteAll()

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleOtherConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 更新单条数据
     * @param data RuleOtherConfigModel
     */
    @Update
    suspend fun update(data: RuleOtherConfigModel)

    /**
     * 根据rUid更新config。
     * @param rUid String
     * @param config String
     */
    @Query("update ruleOtherConfig set config = :config where rUid = :rUid")
    suspend fun updateConfigByRUid(rUid: String, config: String)

    @Query("update ruleOtherConfig set config = '{}'")
    suspend fun fixBadData()

    /**
     * 更新多条数据
     * @param data RuleOtherConfigModel
     */
    @Update
    suspend fun update(vararg data: RuleOtherConfigModel)

    /**
     * 根据RUid返回分享到规则其他配置。
     *
     * @param rUid String
     * @return RuleOtherConfigModel
     */
    @Query("select * from ruleOtherConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByRuleOtherConfig(rUid: String): RuleOtherConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleOtherConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int

    /**
     * 根据rUid查询config。
     * @param rUid String
     * @return String
     */
    @Query("select config from ruleOtherConfig where rUid = :rUid limit 1")
    suspend fun queryConfigByRuId(rUid: String): String
}