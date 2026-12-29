package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleToastActionConfigModel

@Dao
interface RuleToastActionConfigDao {
    /**
     * 插入单条规则
     * @param rule RuleToastActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(rule: RuleToastActionConfigModel): Long

    /**
     * 插入多条规则
     * @param rule RuleToastActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg rule: RuleToastActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param rule RuleToastActionConfigModel
     */
    @Delete
    suspend fun delete(rule: RuleToastActionConfigModel)

    /**
     * 删除多条数据
     * @param rule RuleToastActionConfigModel
     */
    @Delete
    suspend fun delete(vararg rule: RuleToastActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleToastActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleToastActionConfig")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleToastActionConfig where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param rule RuleToastActionConfigModel
     */
    @Update
    suspend fun update(rule: RuleToastActionConfigModel)

    /**
     * 更新多条数据
     * @param rule RuleToastActionConfigModel
     */
    @Update
    suspend fun update(rule: List<RuleToastActionConfigModel>)

    /**
     * 根据RUid查询RuleToastActionConfigModel
     *
     * @param rUid String
     * @return RuleToastActionConfigModel?
     */
    @Query("select * from ruleToastActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleToastActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleToastActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}