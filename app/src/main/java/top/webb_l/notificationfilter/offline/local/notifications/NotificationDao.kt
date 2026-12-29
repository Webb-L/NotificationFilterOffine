package top.webb_l.notificationfilter.offline.local.notifications

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.MapInfo
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.RoomWarnings
import androidx.sqlite.db.SupportSQLiteQuery
import top.webb_l.notificationfilter.offline.model.notifications.NotificationModel
import top.webb_l.notificationfilter.offline.model.notifications.NotificationPieDataModel

/**
 * 管理用户设备上所有的通知。
 */
@Dao
interface NotificationDao {
    @Insert
    suspend fun insertNotification(notificationModel: NotificationModel): Long

    @Query("UPDATE notification SET isFilter = :type WHERE id = :id")
    suspend fun updateNotificationFilterStatus(type: Boolean, id: Long): Int

    @Delete
    suspend fun deleteNotification(notificationModel: NotificationModel)

    @Query("delete from notification where id = :id")
    suspend fun deleteById(id: Long): Int

    /**
     * 根据应用Id删除通知。
     * @param packageId Int
     */
    @Query("delete from notification where packageId = :packageId")
    suspend fun deleteByPackageId(packageId: Int): Int

    @Query("select * from notification where packageId = :packageId and isFilter = :type and (title like :title or content like :content)")
    suspend fun queryAllNotification(
        packageId: Int,
        type: Boolean,
        title: String,
        content: String
    ): List<NotificationModel>

    @Query("select * from notification where packageId in (:deleteNotification)")
    suspend fun queryPackageAllNotification(deleteNotification: MutableList<Int>): List<NotificationModel>

    @Query("select * from notification where id = :id limit 0, 1")
    suspend fun findIdNotification(id: Long): NotificationModel?

    @SuppressWarnings(RoomWarnings.CURSOR_MISMATCH)
    @Query("select *,max(createDate) as _ from notification where isFilter = :type group by packageId order by createDate desc limit :start, :end")
    suspend fun queryNotificationsDescByFilerStatus(
        type: Boolean,
        start: Int,
        end: Int
    ): List<NotificationModel>

    /**
     * 根据应用id查询该应用拥有多少通知。
     * @param packageId Int
     * @return Int
     */
    @Query("select count(*) from notification where packageId = :packageId")
    suspend fun queryPackageIdBySize(packageId: Int): Int

    @Query("SELECT id FROM notification WHERE packageId = :packageId LIMIT 0, :endLimit")
    suspend fun queryPackageIdBySize(packageId: Int, endLimit: Int): List<Long>

    @Query("select count(*) from notification where packageId = :packageId and isFilter = :type")
    suspend fun queryPackageIdBySize(packageId: Int, type: Boolean): Int

    @Query("select count(*) from notification where packageId = :packageId and isFilter = :type limit 0, :endLimit")
    suspend fun queryPackageIdBySize(packageId: Int, type: Boolean, endLimit: Int): Int

    /**
     * 查询可以删除的通知。
     * @param packageIds MutableList<Int>
     * @param saveDay Long
     */
    @Query("select * from notification where not packageId in (:packageIds) and createDate <= :saveDay limit 0, 6000")
    suspend fun queryAllOverdueNotification(
        packageIds: MutableList<Int>,
        saveDay: Long
    ): List<NotificationModel>

    /**
     * 查询有通知的应用。
     * @return List<Int>
     */
    @Query("select packageId from notification group by packageId")
    suspend fun queryPackageIdsByNotification(): List<Int>

    /**
     * 按 PackageIds 查询计数
     * @param packageIds List<Int>
     * @return List<Int>
     */
    @Query("select packageId,count(packageId) size from notification where packageId in (:packageIds) group by packageId order by size desc")
    @MapInfo(keyColumn = "packageId", valueColumn = "size")
    suspend fun queryCountByPackageIds(packageIds: List<Int>): Map<Int, Int>

    /**
     * 模糊查询通知。
     * @param text String
     * @param startCount Int
     * @param endCount Int
     * @return List<NotificationModel>
     */
    @SuppressWarnings(RoomWarnings.CURSOR_MISMATCH)
    @Query("select *,max(createDate) as _ from notification where title like :text or subtitle like :text or content like :text group by title,subtitle,content order by createDate desc limit :startCount, :endCount")
    suspend fun queryTitleOrSubTitleOrContentByList(
        text: String,
        startCount: Int,
        endCount: Int
    ): List<NotificationModel>

    /**
     * 根据时间范围查询已过滤的通知。
     * @param startDate Long
     * @param endDate Long
     * @return Int
     */
    @Query("select count(*) from notification where isFilter = 1 and createDate >= :startDate and createDate < :endDate")
    suspend fun queryCountByDateRange(startDate: Long, endDate: Long): Int

    /**
     *
     */
    @Query("select isFilter from notification where id = :notificationId")
    suspend fun queryFilterById(notificationId: Long): Boolean

    @Query(
        "select * from notification where " +
                "(title like :searchContent or subtitle like :searchContent or content like :searchContent or buttons like :searchContent or channelId like :searchContent)" +
                " group by title limit :start,:end"
    )
    suspend fun queryAll(
        searchContent: String = "%",
        start: Int,
        end: Int,
    ): List<NotificationModel>

    @RawQuery()
    suspend fun queryNotificationsBySearch(query: SupportSQLiteQuery): List<NotificationModel>

    @RawQuery()
    suspend fun queryNotificationCountBySearch(query: SupportSQLiteQuery): Int

    @RawQuery()
    suspend fun deleteNotifications(query: SupportSQLiteQuery): BooleanArray

    @Query("select smallIcon from notification where id = :notificationId limit 1")
    suspend fun querySmallIconById(notificationId: Long): String?

    @Query("select largeIcon from notification where id = :notificationId limit 1")
    suspend fun queryLargeIconById(notificationId: Long): String?

    @Query("select picture from notification where id = :notificationId limit 1")
    suspend fun queryPictureById(notificationId: Long): String?

    @Query("select packageId,count(*) count from notification group by packageId order by count desc")
    suspend fun queryPackageIdCounts(): List<NotificationPieDataModel>
}