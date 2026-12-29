package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RulePopupActionConfigModel

@Dao
interface RulePopupActionConfigDao {
    /**
     * 插入单条规则
     * @param data RulePopupActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RulePopupActionConfigModel): Long

    /**
     * 插入多条规则
     * @param data RulePopupActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RulePopupActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param data RulePopupActionConfigModel
     */
    @Delete
    suspend fun delete(data: RulePopupActionConfigModel)

    /**
     * 删除多条数据
     * @param data RulePopupActionConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RulePopupActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from rulePopupActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from rulePopupActionConfig")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RulePopupActionConfigModel
     */
    @Update
    suspend fun update(data: RulePopupActionConfigModel)

    /**
     * 更新多条数据
     * @param data RulePopupActionConfigModel
     */
    @Update
    suspend fun update(vararg data: RulePopupActionConfigModel)

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return RulePopupActionConfigModel
     */
    @Query("select * from rulePopupActionConfig where rUid = :rUid limit 1")
    suspend fun queryRulePopupActionConfigByRUid(rUid: String): RulePopupActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from rulePopupActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}