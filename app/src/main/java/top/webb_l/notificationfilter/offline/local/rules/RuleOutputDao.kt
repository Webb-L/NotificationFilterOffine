package top.webb_l.notificationfilter.offline.local.rules

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.RuleOutputModel

@Dao
interface RuleOutputDao {
    /**
     * 插入单条规则
     * @param data RuleOutputModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleOutputModel): Long

    /**
     * 插入多条规则
     * @param data RuleOutputModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleOutputModel): List<Long>

    /**
     * 删除单条数据
     * @param data RuleOutputModel
     */
    @Delete
    suspend fun delete(data: RuleOutputModel)

    /**
     * 删除多条数据
     * @param data RuleOutputModel
     */
    @Delete
    suspend fun delete(vararg data: RuleOutputModel)

    /**
     * 根据RUid移除数据
     *
     * @param rUid String
     */
    @Query("delete from ruleOutput where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleOutput")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RuleOutputModel
     */
    @Update
    suspend fun update(data: RuleOutputModel)

    /**
     * 更新多条数据
     * @param data RuleOutputModel
     */
    @Update
    suspend fun update(vararg data: RuleOutputModel)

    /**
     * 根据rUid返回规则输出。
     *
     * @param rUid String
     * @return RuleOutputModel
     */
    @Query("select * from ruleOutput where rUid = :rUid")
    suspend fun queryRUidByRuleOutputModel(rUid: String): RuleOutputModel

    /**
     *按 RUID 查询 ID
     * @param rUid String
     * @return Int
     */
    @Query("select id from  ruleOutput where rUid = :rUid limit 1")
    suspend fun queryIdByRUID(rUid: String): Int
}