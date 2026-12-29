package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleShareToAppActionConfigModel

@Dao
interface RuleShareToAppActionConfigDao {
    /**
     * 插入单条规则
     * @param data RuleShareToAppActionConfigModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleShareToAppActionConfigModel): Long

    /**
     * 插入多条规则
     * @param data RuleShareToAppActionConfigModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleShareToAppActionConfigModel): List<Long>

    /**
     * 删除单条数据
     * @param data RuleShareToAppActionConfigModel
     */
    @Delete
    suspend fun delete(data: RuleShareToAppActionConfigModel)

    /**
     * 删除多条数据
     * @param data RuleShareToAppActionConfigModel
     */
    @Delete
    suspend fun delete(vararg data: RuleShareToAppActionConfigModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleShareToAppActionConfigModel where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleShareToAppActionConfigModel")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RuleShareToAppActionConfigModel
     */
    @Update
    suspend fun update(data: RuleShareToAppActionConfigModel)

    /**
     * 更新多条数据
     * @param data RuleShareToAppActionConfigModel
     */
    @Update
    suspend fun update(vararg data: RuleShareToAppActionConfigModel)

    /**
     * 根据RUid查找分享到应用。
     *
     * @param rUid String
     * @return RuleShareToAppActionConfigModel
     */
    @Query("select * from ruleShareToAppActionConfigModel where rUid = :rUid limit 1")
    suspend fun queryRUidByRuleShareApp(rUid: String): RuleShareToAppActionConfigModel

    /**
     * 根据RUid查询应用包名。
     *
     * @param rUid String
     * @return String
     */
    @Query("select packageName from ruleShareToAppActionConfigModel where rUid = :rUid limit 1")
    suspend fun queryRUidByPackageName(rUid: String): String

    /**
     * 根据RUid查询分享配置。
     *
     * @param rUid String
     * @return String
     */
    @Query("select shareConfig from ruleShareToAppActionConfigModel where rUid = :rUid limit 1")
    suspend fun queryRUidByShareConfig(rUid: String): String

    /**
     * 根据RUid查找模型。
     *
     * @param rUid String
     * @return Int
     */
    @Query("select id from ruleShareToAppActionConfigModel where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}