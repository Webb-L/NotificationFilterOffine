package top.webb_l.notificationfilter.offline.local.rules

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.RuleRangeModel

@Dao
interface RuleRangeDao {
    /**
     * 插入单条规则
     * @param rule RuleRangeModel
     * @return Long
     */
    @Insert
    suspend fun insert(rule: RuleRangeModel): Long

    /**
     * 插入多条规则
     * @param rule RuleRangeModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg rule: RuleRangeModel): List<Long>

    /**
     * 插入多条规则
     * @param rule RuleRangeModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(rule: List<RuleRangeModel>): List<Long>

    /**
     * 删除单条数据
     * @param rule RuleRangeModel
     */
    @Delete
    suspend fun delete(rule: RuleRangeModel)

    /**
     * 删除多条数据
     * @param rule RuleRangeModel
     */
    @Delete
    suspend fun delete(vararg rule: RuleRangeModel)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleRange")
    suspend fun deleteAll()

    /**
     * 根据RUid删除所有数据
     *
     * @param rUid String
     */
    @Query("delete from ruleRange where rUid = :rUid")
    suspend fun deleteByRUidAll(rUid: String)

    /**
     * 更新单条数据
     * @param rule RuleRangeModel
     */
    @Update
    suspend fun update(rule: RuleRangeModel)

    /**
     * 更新多条数据
     * @param rule RuleRangeModel
     */
    @Update
    suspend fun update(vararg rule: RuleRangeModel)

    /**
     * 查询某个规则下选中的通知信道，返回Id。
     * @param rUid String
     * @return MutableList<Long>
     */
    @Query("select range from ruleRange where rUid = :rUid")
    suspend fun queryRUidByRangeList(rUid: String): MutableList<Short>

    /**
     * 根据规则RUID查找数据
     * @param rUid String
     * @return MutableList<RuleRangeModel>
     */
    @Query("select * from ruleRange where rUid = :rUid")
    suspend fun queryRUidByList(rUid: String): MutableList<RuleRangeModel>

    /**
     * 按照规则范围查询RUid。
     * @param ruleRange List<Short>
     * @return MutableList<String>
     */
    @Query("select rUid from ruleRange where range in (:ruleRange) group by rUid")
    suspend fun queryRUidByRange(ruleRange: List<Short>): MutableList<String>
}