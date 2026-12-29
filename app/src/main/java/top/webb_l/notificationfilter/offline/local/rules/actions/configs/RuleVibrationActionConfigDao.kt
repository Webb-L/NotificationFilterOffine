package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleVibrationActionConfigModel

@Dao
interface RuleVibrationActionConfigDao {
    /**
     * 插入多条数据
     * @param data RuleVibrationActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleVibrationActionConfigModel): List<Long>

    /**
     * 删除多条数据
     * @param data RuleVibrationActionConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RuleVibrationActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleVibrationActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleVibrationActionConfig")
    suspend fun deleteAll()

    /**
     * 更新多条数据
     * @param data RuleVibrationActionConfigModel
     */
    @Update
    suspend fun update(vararg data: RuleVibrationActionConfigModel)

    /**
     * 根据RUid查询RuleVibrationActionConfigModel
     *
     * @param rUid String
     * @return RuleVibrationActionConfigModel?
     */
    @Query("select * from ruleVibrationActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleVibrationActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleVibrationActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}