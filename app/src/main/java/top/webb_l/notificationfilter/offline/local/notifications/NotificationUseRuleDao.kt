package top.webb_l.notificationfilter.offline.local.notifications

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.notifications.NotificationUseRuleModel

@Dao
interface NotificationUseRuleDao {
    /**
     * 插入单条规则
     * @param data NotificationUseRuleModel
     * @return Long
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(data: NotificationUseRuleModel): Long

    /**
     * 插入多条规则
     * @param data NotificationUseRuleModel
     * @return List<Long>
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg data: NotificationUseRuleModel): List<Long>

    /**
     * 删除单条数据
     * @param data NotificationUseRuleModel
     */
    @Delete
    suspend fun delete(data: NotificationUseRuleModel)

    /**
     * 删除多条数据
     * @param data NotificationUseRuleModel
     */
    @Delete
    suspend fun delete(vararg data: NotificationUseRuleModel)

    /**
     * 删除所有数据
     */
    @Query("delete from notificationUseRule")
    suspend fun deleteAll()

    /**
     * 根据rUid删除数据。
     * @param rUid String
     */
    @Query("delete from notificationUseRule where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 根据notificationId删除数据。
     * @param notificationId Long
     */
    @Query("delete from notificationUseRule where notificationId = :notificationId")
    suspend fun deleteByNotification(notificationId: Long)

    /**
     * 更新单条数据
     * @param data NotificationUseRuleModel
     */
    @Update
    suspend fun update(data: NotificationUseRuleModel)

    /**
     * 更新多条数据
     * @param data NotificationUseRuleModel
     */
    @Update
    suspend fun update(vararg data: NotificationUseRuleModel)

    /**
     * 根据通知Id查找所有使用到的规则。
     *
     * @param notificationId Long
     * @return List<NotificationUseRuleModel>
     */
    @Query("select * from notificationUseRule where notificationId = :notificationId")
    suspend fun queryNotificationIdByList(notificationId: Long): List<NotificationUseRuleModel>

    /**
     * 根据通知Id查找所有使用到的规则rUid。
     *
     * @param notificationId Long
     * @return List<String>
     */
    @Query("select rUid from notificationUseRule where notificationId = :notificationId")
    suspend fun queryNotificationIdByRUid(notificationId: Long): List<String>

    /**
     * 根据rUID查询该规则使用了多少次。
     * @param rUid String
     * @return Int
     */
    @Query("select count(*) from notificationUseRule where rUid = :rUid")
    suspend fun queryRUidBySize(rUid: String): Int
}