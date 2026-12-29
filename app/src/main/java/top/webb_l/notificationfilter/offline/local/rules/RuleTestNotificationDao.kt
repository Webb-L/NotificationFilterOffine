package top.webb_l.notificationfilter.offline.local.rules

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.RuleTestNotificationModel

@Dao
interface RuleTestNotificationDao {
    /**
     * 插入单条数据
     * @param data RuleTestNotificationModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: RuleTestNotificationModel): Long

    /**
     * 插入多条数据
     * @param data RuleTestNotificationModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: RuleTestNotificationModel): List<Long>

    /**
     * 插入多条数据
     * @param data RuleTestNotificationModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(data: List<RuleTestNotificationModel>): List<Long>

    /**
     * 删除单条数据
     * @param data RuleTestNotificationModel
     */
    @Delete
    suspend fun delete(data: RuleTestNotificationModel)

    /**
     * 删除多条数据
     * @param data RuleTestNotificationModel
     */
    @Delete
    suspend fun delete(vararg data: RuleTestNotificationModel)

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleTestNotification where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleTestNotification")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data RuleTestNotificationModel
     */
    @Update
    suspend fun update(data: RuleTestNotificationModel)

    /**
     * 更新多条数据
     * @param data RuleTestNotificationModel
     */
    @Update
    suspend fun update(vararg data: RuleTestNotificationModel)

    /**
     * 根据RUid返回规则测试通知。
     *
     * @param rUid String
     * @return RuleTestNotificationModel
     */
    @Query("select * from ruleTestNotification where rUid = :rUid limit 1")
    suspend fun queryRUidByRuleTestNotification(rUid: String): RuleTestNotificationModel

    /**
     * 根据rUId返回多条规则测试通知
     *
     * @param rUid String
     * @return RuleTestNotificationModel
     */
    @Query("select * from ruleTestNotification where rUid = :rUid")
    suspend fun queryRUidByList(rUid: String): List<RuleTestNotificationModel>
}