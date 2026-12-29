package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleRemoveActionConfigModel

@Dao
interface RuleRemoveActionConfigDao {
    /**
     * 插入单条规则
     * @param data RuleRemoveActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleRemoveActionConfigModel): Long

    /**
     * 插入多条规则
     * @param data RuleRemoveActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleRemoveActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param data RuleRemoveActionConfigModel
     */
    @Delete
    suspend fun delete(data: RuleRemoveActionConfigModel)

    /**
     * 删除多条数据
     * @param data RuleRemoveActionConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RuleRemoveActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleRemoveActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleRemoveActionConfig")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RuleRemoveActionConfigModel
     */
    @Update
    suspend fun update(data: RuleRemoveActionConfigModel)

    /**
     * 更新多条数据
     * @param data RuleRemoveActionConfigModel
     */
    @Update
    suspend fun update(vararg data: RuleRemoveActionConfigModel)

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return RuleRemoveActionConfigModel
     */
    @Query("select * from ruleRemoveActionConfig where rUid = :rUid limit 1")
    suspend fun queryRuleRemoveActionConfigByRUid(rUid: String): RuleRemoveActionConfigModel

    /**
     *按 RUID 查询 ID
     * @param rUid String
     * @return Int
     */
    @Query("select id from  ruleRemoveActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}