package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleClickButtonActionConfigModel

@Dao
interface RuleClickButtonActionConfigDao {
    /**
     * 插入单条规则
     * @param rule RuleClickButtonActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(rule: RuleClickButtonActionConfigModel): Long

    /**
     * 插入多条规则
     * @param rule RuleClickButtonActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg rule: RuleClickButtonActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param rule RuleClickButtonActionConfigModel
     */
    @Delete
    suspend fun delete(rule: RuleClickButtonActionConfigModel)

    /**
     * 删除多条数据
     * @param rule RuleClickButtonActionConfigModel
     */
    @Delete
    suspend fun delete(vararg rule: RuleClickButtonActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleClickButtonActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleClickButtonActionConfig")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleClickButtonActionConfig where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param rule RuleClickButtonActionConfigModel
     */
    @Update
    suspend fun update(rule: RuleClickButtonActionConfigModel)

    /**
     * 更新多条数据
     * @param rule RuleClickButtonActionConfigModel
     */
    @Update
    suspend fun update(vararg rule: RuleClickButtonActionConfigModel)

    /**
     * 根据规则RUID查找数据
     * @param rUid String
     * @return List<RuleClickButtonActionConfigModel>
     */
    @Query("select * from ruleClickButtonActionConfig where rUid = :rUid")
    suspend fun queryRUidByList(rUid: String): List<RuleClickButtonActionConfigModel>

    /**
     * 根据RUid查询RuleClickButtonActionConfigModel
     *
     * @param rUid String
     * @return RuleClickButtonActionConfigModel?
     */
    @Query("select * from ruleClickButtonActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleClickButtonActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleClickButtonActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}