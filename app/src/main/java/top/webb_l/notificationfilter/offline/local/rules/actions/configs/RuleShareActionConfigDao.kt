package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleShareActionConfigModel

@Dao
interface RuleShareActionConfigDao {
    /**
     * 插入单条规则
     * @param data RuleShareActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleShareActionConfigModel): Long

    /**
     * 插入多条规则
     * @param data RuleShareActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleShareActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param data RuleShareActionConfigModel
     */
    @Delete
    suspend fun delete(data: RuleShareActionConfigModel)

    /**
     * 删除多条数据
     * @param data RuleShareActionConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RuleShareActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleShareActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleShareActionConfig")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RuleShareActionConfigModel
     */
    @Update
    suspend fun update(data: RuleShareActionConfigModel)

    /**
     * 更新多条数据
     * @param data RuleShareActionConfigModel
     */
    @Update
    suspend fun update(vararg data: RuleShareActionConfigModel)

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return RuleShareActionConfigModel
     */
    @Query("select * from ruleShareActionConfig where rUid = :rUid limit 1")
    suspend fun queryRuleShareActionConfigByRUid(rUid: String): RuleShareActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleShareActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}