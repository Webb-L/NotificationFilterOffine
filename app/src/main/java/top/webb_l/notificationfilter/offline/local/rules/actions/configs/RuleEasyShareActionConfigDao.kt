package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleEasyShareActionConfigModel

@Dao
interface RuleEasyShareActionConfigDao {
    /**
     * 插入单条规则
     * @param rule RuleEasyShareActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(rule: RuleEasyShareActionConfigModel): Long

    /**
     * 插入多条规则
     * @param rule RuleEasyShareActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg rule: RuleEasyShareActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param rule RuleEasyShareActionConfigModel
     */
    @Delete
    suspend fun delete(rule: RuleEasyShareActionConfigModel)

    /**
     * 删除多条数据
     * @param rule RuleEasyShareActionConfigModel
     */
    @Delete
    suspend fun delete(vararg rule: RuleEasyShareActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleEasyShareActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleEasyShareActionConfig")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleEasyShareActionConfig where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param rule RuleEasyShareActionConfigModel
     */
    @Update
    suspend fun update(rule: RuleEasyShareActionConfigModel)

    /**
     * 更新多条数据
     * @param rule RuleEasyShareActionConfigModel
     */
    @Update
    suspend fun update(vararg rule: RuleEasyShareActionConfigModel)

    /**
     * 根据规则RUID查找数据
     * @param rUid String
     * @return List<RuleEasyShareActionConfigModel>
     */
    @Query("select * from ruleEasyShareActionConfig where rUid = :rUid")
    suspend fun queryRUidByList(rUid: String): List<RuleEasyShareActionConfigModel>

    /**
     * 根据RUid查询RuleEasyShareActionConfigModel
     *
     * @param rUid String
     * @return RuleEasyShareActionConfigModel?
     */
    @Query("select * from ruleEasyShareActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleEasyShareActionConfigModel

    @Query("select id from ruleEasyShareActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}