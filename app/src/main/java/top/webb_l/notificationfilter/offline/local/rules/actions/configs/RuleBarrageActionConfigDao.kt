package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleBarrageActionConfigModel

@Dao
interface RuleBarrageActionConfigDao {
    /**
     * 插入单条规则
     * @param rule RuleBarrageActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(rule: RuleBarrageActionConfigModel): Long

    /**
     * 插入多条规则
     * @param rule RuleBarrageActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg rule: RuleBarrageActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param rule RuleBarrageActionConfigModel
     */
    @Delete
    suspend fun delete(rule: RuleBarrageActionConfigModel)

    /**
     * 删除多条数据
     * @param rule RuleBarrageActionConfigModel
     */
    @Delete
    suspend fun delete(vararg rule: RuleBarrageActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleBarrageActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleBarrageActionConfig")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleBarrageActionConfig where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param rule RuleBarrageActionConfigModel
     */
    @Update
    suspend fun update(rule: RuleBarrageActionConfigModel)

    /**
     * 更新多条数据
     * @param rule RuleBarrageActionConfigModel
     */
    @Update
    suspend fun update(vararg rule: RuleBarrageActionConfigModel)

    /**
     * 根据规则RUID查找数据
     * @param rUid String
     * @return List<RuleBarrageActionConfigModel>
     */
    @Query("select * from ruleBarrageActionConfig where rUid = :rUid")
    suspend fun queryRUidByList(rUid: String): List<RuleBarrageActionConfigModel>

    /**
     * 根据RUid查询RuleBarrageActionConfigModel
     *
     * @param rUid String
     * @return RuleBarrageActionConfigModel?
     */
    @Query("select * from ruleBarrageActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleBarrageActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleBarrageActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}