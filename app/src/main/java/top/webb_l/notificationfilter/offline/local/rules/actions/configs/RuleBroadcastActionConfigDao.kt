package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleBroadcastActionConfigModel

@Dao
interface RuleBroadcastActionConfigDao {
    /**
     * 插入单条规则
     * @param data RuleBroadcastActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleBroadcastActionConfigModel): Long

    /**
     * 插入多条规则
     * @param data RuleBroadcastActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleBroadcastActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param data RuleBroadcastActionConfigModel
     */
    @Delete
    suspend fun delete(data: RuleBroadcastActionConfigModel)

    /**
     * 删除多条数据
     * @param data RuleBroadcastActionConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RuleBroadcastActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleBroadcastActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleBroadcastActionConfig")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RuleBroadcastActionConfigModel
     */
    @Update
    suspend fun update(data: RuleBroadcastActionConfigModel)

    /**
     * 更新多条数据
     * @param data RuleBroadcastActionConfigModel
     */
    @Update
    suspend fun update(vararg data: RuleBroadcastActionConfigModel)

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return RuleBroadcastActionConfigModel
     */
    @Query("select * from ruleBroadcastActionConfig where rUid = :rUid limit 1")
    suspend fun queryRuleBroadcastActionConfigByRUid(rUid: String): RuleBroadcastActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleBroadcastActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}