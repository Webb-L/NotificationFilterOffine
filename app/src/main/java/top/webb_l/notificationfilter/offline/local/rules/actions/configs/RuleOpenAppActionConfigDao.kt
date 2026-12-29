package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleOpenAppActionConfigModel

@Dao
interface RuleOpenAppActionConfigDao {
    /**
     * 插入单条规则
     * @param data RuleOpenAppActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleOpenAppActionConfigModel): Long

    /**
     * 插入多条规则
     * @param data RuleOpenAppActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleOpenAppActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param data RuleOpenAppActionConfigModel
     */
    @Delete
    suspend fun delete(data: RuleOpenAppActionConfigModel)

    /**
     * 删除多条数据
     * @param data RuleOpenAppActionConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RuleOpenAppActionConfigModel)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleOpenAppActionConfig")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleOpenAppActionConfig where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param data RuleOpenAppActionConfigModel
     */
    @Update
    suspend fun update(data: RuleOpenAppActionConfigModel)

    /**
     * 更新多条数据
     * @param data RuleOpenAppActionConfigModel
     */
    @Update
    suspend fun update(vararg data: RuleOpenAppActionConfigModel)

    /**
     * 根据rUid查询打开应用。
     *
     * @param rUid String
     * @return RuleOpenAppActionConfigModel
     */
    @Query("select * from ruleOpenAppActionConfig where rUid = :rUid")
    suspend fun queryModelByRUID(rUid: String): RuleOpenAppActionConfigModel

    /**
     * 按 RUid 查询模型
     *
     * @param rUid String
     * @return RuleOpenAppActionConfigModel
     */
    @Query("select * from ruleOpenAppActionConfig where rUid = :rUid")
    suspend fun queryModelsByRUid(rUid: String): List<RuleOpenAppActionConfigModel>

    /**
     * 根据rUid 查询模型。
     * @param rUid String
     * @return RuleOpenAppActionConfigModel?
     */
    @Query("select * from ruleOpenAppActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleOpenAppActionConfigModel?

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleOpenAppActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int

}