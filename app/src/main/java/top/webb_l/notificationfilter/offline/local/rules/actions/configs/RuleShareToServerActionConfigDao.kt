package top.webb_l.notificationfilter.offline.local.rules.actions.configs

import androidx.room.Dao
import androidx.room.Query

@Dao
interface RuleShareToServerActionConfigDao {
    @Query("delete from ruleShareToServerActionConfig where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    @Query("delete from ruleShareToServerActionConfig")
    suspend fun deleteAll()
}
