package top.webb_l.notificationfilter.offline.local.rules.other

import androidx.room.Dao
import androidx.room.Query

@Dao
interface ShareToServerLogDao {
    @Query("delete from shareToServerLog where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    @Query("delete from shareToServerLog")
    suspend fun deleteAll()
}
