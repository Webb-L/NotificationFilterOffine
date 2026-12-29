package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleClickNotificationActionConfigModel

@Dao
interface RuleClickNotificationActionConfigDao {
    /**
     * 插入单条规则
     * @param rule RuleClickNotificationActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(rule: RuleClickNotificationActionConfigModel): Long

    /**
     * 插入多条规则
     * @param rule RuleClickNotificationActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg rule: RuleClickNotificationActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param rule RuleClickNotificationActionConfigModel
     */
    @Delete
    suspend fun delete(rule: RuleClickNotificationActionConfigModel)

    /**
     * 删除多条数据
     * @param rule RuleClickNotificationActionConfigModel
     */
    @Delete
    suspend fun delete(vararg rule: RuleClickNotificationActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleClickNotificationActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleClickNotificationActionConfig")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleClickNotificationActionConfig where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param rule RuleClickNotificationActionConfigModel
     */
    @Update
    suspend fun update(rule: RuleClickNotificationActionConfigModel)

    /**
     * 更新多条数据
     * @param rule RuleClickNotificationActionConfigModel
     */
    @Update
    suspend fun update(vararg rule: RuleClickNotificationActionConfigModel)

    /**
     * 根据规则RUID查找数据
     * @param rUid String
     * @return List<RuleClickNotificationActionConfigModel>
     */
    @Query("select * from ruleClickNotificationActionConfig where rUid = :rUid")
    suspend fun queryRUidByList(rUid: String): List<RuleClickNotificationActionConfigModel>

    /**
     * 根据RUid查询RuleClickNotificationActionConfigModel
     *
     * @param rUid String
     * @return RuleClickNotificationActionConfigModel?
     */
    @Query("select * from ruleClickNotificationActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleClickNotificationActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleClickNotificationActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}