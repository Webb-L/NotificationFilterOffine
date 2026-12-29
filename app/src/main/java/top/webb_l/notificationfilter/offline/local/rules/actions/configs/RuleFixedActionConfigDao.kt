package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleFixedActionConfigModel

@Dao
interface RuleFixedActionConfigDao {
    /**
     * 插入单条规则
     * @param data RuleFixedActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleFixedActionConfigModel): Long

    /**
     * 插入多条规则
     * @param data RuleFixedActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleFixedActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param data RuleFixedActionConfigModel
     */
    @Delete
    suspend fun delete(data: RuleFixedActionConfigModel)

    /**
     * 删除多条数据
     * @param data RuleFixedActionConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RuleFixedActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleFixedActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleFixedActionConfig")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RuleFixedActionConfigModel
     */
    @Update
    suspend fun update(data: RuleFixedActionConfigModel)

    /**
     * 更新多条数据
     * @param data RuleFixedActionConfigModel
     */
    @Update
    suspend fun update(vararg data: RuleFixedActionConfigModel)

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return RuleFixedActionConfigModel
     */
    @Query("select * from ruleFixedActionConfig where rUid = :rUid limit 1")
    suspend fun queryRuleFixedActionConfigByRUid(rUid: String): RuleFixedActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleFixedActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}