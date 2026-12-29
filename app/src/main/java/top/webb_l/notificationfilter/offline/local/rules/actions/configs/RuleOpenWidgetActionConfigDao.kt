package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleOpenWidgetActionConfigModel

@Dao
interface RuleOpenWidgetActionConfigDao {
    /**
     * 插入单条规则
     * @param rule RuleOpenWidgetActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(rule: RuleOpenWidgetActionConfigModel): Long

    /**
     * 插入多条规则
     * @param rule RuleOpenWidgetActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg rule: RuleOpenWidgetActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param rule RuleOpenWidgetActionConfigModel
     */
    @Delete
    suspend fun delete(rule: RuleOpenWidgetActionConfigModel)

    /**
     * 删除多条数据
     * @param rule RuleOpenWidgetActionConfigModel
     */
    @Delete
    suspend fun delete(vararg rule: RuleOpenWidgetActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleOpenWidgetActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleOpenWidgetActionConfig")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleOpenWidgetActionConfig where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param rule RuleOpenWidgetActionConfigModel
     */
    @Update
    suspend fun update(rule: RuleOpenWidgetActionConfigModel)

    /**
     * 更新多条数据
     * @param rule RuleOpenWidgetActionConfigModel
     */
    @Update
    suspend fun update(rule: List<RuleOpenWidgetActionConfigModel>)

    /**
     * 根据RUid查询RuleOpenWidgetActionConfigModel
     *
     * @param rUid String
     * @return RuleOpenWidgetActionConfigModel?
     */
    @Query("select * from ruleOpenWidgetActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleOpenWidgetActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleOpenWidgetActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int

    /**
     * 根据显示类型和组件Id查询模型
     * @param displayType Int
     * @param appWidgetId Int
     * @return RuleOpenWidgetActionConfigModel
     */
    @Query("select * from ruleOpenWidgetActionConfig where displayType = :displayType and widgetId = :appWidgetId limit 1")
    suspend fun queryModelByDisplayWidgetId(
        displayType: Int,
        appWidgetId: Int
    ): RuleOpenWidgetActionConfigModel
}