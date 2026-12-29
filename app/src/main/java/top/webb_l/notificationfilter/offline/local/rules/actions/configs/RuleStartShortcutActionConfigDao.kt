package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleStartShortcutActionConfigModel

@Dao
interface RuleStartShortcutActionConfigDao {
    /**
     * 插入单条规则
     * @param rule RuleStartShortcutActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(rule: RuleStartShortcutActionConfigModel): Long

    /**
     * 删除单条数据
     * @param rule RuleStartShortcutActionConfigModel
     */
    @Delete
    suspend fun delete(rule: RuleStartShortcutActionConfigModel)

    /**
     * 删除多条数据
     * @param rule RuleStartShortcutActionConfigModel
     */
    @Delete
    suspend fun delete(vararg rule: RuleStartShortcutActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleStartShortcutActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleStartShortcutActionConfig")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleStartShortcutActionConfig where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param rule RuleStartShortcutActionConfigModel
     */
    @Update
    suspend fun update(rule: RuleStartShortcutActionConfigModel)

    /**
     * 更新多条数据
     * @param rule RuleStartShortcutActionConfigModel
     */
    @Update
    suspend fun update(rule: List<RuleStartShortcutActionConfigModel>)

    /**
     * 根据规则RUID查找数据
     * @param rUid String
     * @return List<RuleStartShortcutActionConfigModel>
     */
    @Query("select * from ruleStartShortcutActionConfig where rUid = :rUid")
    suspend fun queryRUidByList(rUid: String): List<RuleStartShortcutActionConfigModel>

    /**
     * 根据RUid查询RuleStartShortcutActionConfigModel
     *
     * @param rUid String
     * @return RuleStartShortcutActionConfigModel?
     */
    @Query("select * from ruleStartShortcutActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleStartShortcutActionConfigModel

    @Query("select id from ruleStartShortcutActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}