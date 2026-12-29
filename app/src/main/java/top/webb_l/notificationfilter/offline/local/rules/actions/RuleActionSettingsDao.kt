package top.webb_l.notificationfilter.offline.local.rules.actions

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.RuleActionSettingsModel

@Dao
interface RuleActionSettingsDao {
    /**
     * 插入单条规则
     * @param data RuleActionSettingsModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleActionSettingsModel): Long

    /**
     * 插入多条规则
     * @param data RuleActionSettingsModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleActionSettingsModel): List<Long>

    /**
     * 插入多条规则
     * @param data RuleActionSettingsModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(data: List<RuleActionSettingsModel>): List<Long>

    /**
     * 删除单条数据
     * @param data RuleActionSettingsModel
     */
    @Delete
    suspend fun delete(data: RuleActionSettingsModel)

    /**
     * 删除多条数据
     * @param data RuleActionSettingsModel
     */
    @Delete
    suspend fun delete(vararg data: RuleActionSettingsModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleActionSettings where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleActionSettings")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RuleActionSettingsModel
     */
    @Update
    suspend fun update(data: RuleActionSettingsModel)

    /**
     * 更新多条数据
     * @param data RuleActionSettingsModel
     */
    @Update
    suspend fun update(vararg data: RuleActionSettingsModel)

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return List<RuleActionSettingsModel>
     */
    @Query("select * from ruleActionSettings where rUid = :rUid")
    suspend fun queryListByRUid(rUid: String): List<RuleActionSettingsModel>
}