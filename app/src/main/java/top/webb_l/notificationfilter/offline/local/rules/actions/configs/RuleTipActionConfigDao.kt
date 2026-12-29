package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleTipActionConfigModel

@Dao
interface RuleTipActionConfigDao {
    /**
     * 插入单条规则
     * @param data RuleTipActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleTipActionConfigModel): Long

    /**
     * 插入多条规则
     * @param data RuleTipActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleTipActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param data RuleTipActionConfigModel
     */
    @Delete
    suspend fun delete(data: RuleTipActionConfigModel)

    /**
     * 删除多条数据
     * @param data RuleTipActionConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RuleTipActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleTipActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleTipActionConfig")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RuleTipActionConfigModel
     */
    @Update
    suspend fun update(data: RuleTipActionConfigModel)

    /**
     * 更新多条数据
     * @param data RuleTipActionConfigModel
     */
    @Update
    suspend fun update(vararg data: RuleTipActionConfigModel)

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return RuleTipActionConfigModel
     */
    @Query("select * from ruleTipActionConfig where rUid = :rUid limit 1")
    suspend fun queryRuleTipActionConfigByRUid(rUid: String): RuleTipActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleTipActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}