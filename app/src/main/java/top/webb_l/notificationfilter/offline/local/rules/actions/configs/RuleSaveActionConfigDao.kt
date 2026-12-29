package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleSaveActionConfigModel

@Dao
interface RuleSaveActionConfigDao {
    /**
     * 插入单条规则
     * @param rule RuleSaveActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(rule: RuleSaveActionConfigModel): Long

    /**
     * 插入多条规则
     * @param rule RuleSaveActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg rule: RuleSaveActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param rule RuleSaveActionConfigModel
     */
    @Delete
    suspend fun delete(rule: RuleSaveActionConfigModel)

    /**
     * 删除多条数据
     * @param rule RuleSaveActionConfigModel
     */
    @Delete
    suspend fun delete(vararg rule: RuleSaveActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleSaveActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleSaveActionConfig")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleSaveActionConfig where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param rule RuleSaveActionConfigModel
     */
    @Update
    suspend fun update(rule: RuleSaveActionConfigModel)

    /**
     * 更新多条数据
     * @param rule RuleSaveActionConfigModel
     */
    @Update
    suspend fun update(rule: List<RuleSaveActionConfigModel>)

    /**
     * 根据RUid查询RuleSaveActionConfigModel
     *
     * @param rUid String
     * @return RuleSaveActionConfigModel?
     */
    @Query("select * from ruleSaveActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleSaveActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleSaveActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}