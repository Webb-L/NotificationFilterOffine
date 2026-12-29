package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleRingtoneActionConfigModel

@Dao
interface RuleRingtoneActionConfigDao {
    /**
     * 插入多条数据
     * @param data RuleRingtoneActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleRingtoneActionConfigModel): List<Long>

    /**
     * 删除多条数据
     * @param data RuleRingtoneActionConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RuleRingtoneActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleRingtoneActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleRingtoneActionConfig where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleRingtoneActionConfig")
    suspend fun deleteAll()

    /**
     * 更新多条数据
     * @param data RuleRingtoneActionConfigModel
     */
    @Update
    suspend fun update(vararg data: RuleRingtoneActionConfigModel)

    /**
     * 根据RUid查询RuleRingtoneActionConfigModel
     *
     * @param rUid String
     * @return RuleRingtoneActionConfigModel?
     */
    @Query("select * from ruleRingtoneActionConfig where rUid = :rUid limit 1")
    suspend fun queryRUidByModule(rUid: String): RuleRingtoneActionConfigModel

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleRingtoneActionConfig where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int

    /**
     * 查询path。
     * @param rUid String
     * @return String
     */
    @Query("select path from ruleRingtoneActionConfig where rUid = :rUid")
    suspend fun queryPathByRUid(rUid: String): String
}