package top.webb_l.notificationfilter.offline.local.rules

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.RuleEventModel

@Dao
interface RuleEventDao {
    /**
     * 插入单条规则
     * @param data RuleEventModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleEventModel): Long

    /**
     * 插入多条规则
     * @param data RuleEventModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleEventModel): List<Long>

    /**
     * 插入多条规则
     * @param data RuleEventModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(data: List<RuleEventModel>): List<Long>

    /**
     * 删除单条数据
     * @param data RuleEventModel
     */
    @Delete
    suspend fun delete(data: RuleEventModel)

    /**
     * 删除多条数据
     * @param data RuleEventModel
     */
    @Delete
    suspend fun delete(vararg data: RuleEventModel)

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleEvent where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleEvent")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RuleEventModel
     */
    @Update
    suspend fun update(data: RuleEventModel)

    /**
     * 更新多条数据
     * @param data RuleEventModel
     */
    @Update
    suspend fun update(vararg data: RuleEventModel)

    /**
     * 查询某个规则下所有事件
     * @param rUid String
     * @return List<RuleEventModel>
     */
    @Query("select * from ruleEvent where rUid = :rUid")
    suspend fun queryRUidByList(rUid: String): List<RuleEventModel>

    /**
     * 根据某个规则rUid和事件Id查询所有数据。
     * @param rUid String
     * @param eventList List<Short>
     * @return List<RuleEventModel>
     */
    @Query("select * from ruleEvent where rUid = :rUid and event in (:eventList)")
    suspend fun queryRUidAndEventByList(rUid: String, eventList: List<Short>): List<RuleEventModel>

    /**
     * 查询某个规则下所有事件，返回事件ID。
     * @param rUid String
     * @return List<Short>
     */
    @Query("select event from ruleEvent where rUid = :rUid")
    suspend fun queryRUidByEvent(rUid: String): List<Short>

    /**
     * 根据动作标识查询数据。
     * @param event Short
     * @return MutableList<String>
     */
    @Query("select rUid from ruleEvent where event = :event")
    suspend fun queryEventByRUID(event: Short): MutableList<String>

    /**
     * 根据RUid和动作id查询是否存在该动作。
     * @param rUid String
     * @param event List<Short>
     */
    @Query("select count(*) from ruleEvent where rUid = :rUid and event in (:event)")
    suspend fun hasRuleEvent(rUid: String, event: List<Short>): Int

    /**
     * 根据事件Id查询RUid。
     * @param event Short
     * @return List<String>
     */
    @Query("select rUid from ruleEvent where event = :event")
    suspend fun queryRuIdsByEvent(event: Short): List<String>
}