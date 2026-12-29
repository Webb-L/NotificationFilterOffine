package top.webb_l.notificationfilter.offline.local.rules.other

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.rules.other.RuleErrorModel

@Dao
interface RuleErrorDao {
    /**
     * 插入单条规则
     * @param data RuleErrorModel
     * @return Long
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(data: RuleErrorModel): Long

    /**
     * 插入多条规则
     * @param data RuleErrorModel
     * @return List<Long>
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg data: RuleErrorModel): List<Long>


    /**
     * 插入多条规则
     * @param data RuleErrorModel
     * @return List<Long>
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(data: List<RuleErrorModel>): List<Long>

    /**
     * 删除单条数据
     * @param data RuleErrorModel
     */
    @Delete
    suspend fun delete(data: RuleErrorModel)

    /**
     * 删除多条数据
     * @param data RuleErrorModel
     */
    @Delete
    suspend fun delete(vararg data: RuleErrorModel)

    /**
     * 删除所有数据
     */
    @Query("delete from ruleError")
    suspend fun deleteAll()

    @Query("delete from ruleError where id = :id")
    suspend fun deleteId(id: Long)

    /**
     * 更新单条数据
     * @param data RuleErrorModel
     */
    @Update
    suspend fun update(data: RuleErrorModel)

    /**
     * 更新多条数据
     * @param data RuleErrorModel
     */
    @Update
    suspend fun update(vararg data: RuleErrorModel)

    /**
     * 查询所有返回列表
     *
     * @return List<RuleErrorModel>
     */
    @Query("select * from ruleError")
    suspend fun queryAllByList(): List<RuleErrorModel>

    /**
     * 根据规则错误类型查询数据。
     *
     * @param errorType List<Short>
     * @param start Int
     * @param end Int
     * @return List<RuleErrorModel>
     */
    @Query("select * from ruleError where errorType in (:errorType) order by createDate desc limit :start, :end")
    suspend fun queryErrorTypeByList(
        errorType: List<Short>,
        start: Int,
        end: Int
    ): List<RuleErrorModel>

    /**
     * 根据规则错误类型和规则rUid查询数据。
     *
     * @param errorType List<Short>
     * @param rUid String
     * @param start Int
     * @param end Int
     * @return List<RuleErrorModel>
     */
    @Query("select * from ruleError where rUid = :rUid and errorType in (:errorType) order by createDate desc limit :start, :end")
    suspend fun queryErrorAndRUidTypeByList(
        errorType: List<Short>,
        rUid: String,
        start: Int,
        end: Int
    ): List<RuleErrorModel>

    /**
     * 查询所有数据返回数据量
     */
    @Query("select count(*) from ruleError")
    suspend fun queryAllByLong(): Long

    /**
     * 根据rUid查询所有数据
     *
     * @param rUid String
     * @return List<RuleErrorModel>
     */
    @Query("select * from ruleError where rUid = :rUid")
    suspend fun queryRUidByList(rUid: String): List<RuleErrorModel>

    /**
     * 根据rUid查询所有数据数量
     *
     * @param rUid String
     * @return List<RuleErrorModel>
     */
    @Query("select count(*) from ruleError where rUid = :rUid")
    suspend fun queryRUidByLong(rUid: String): Long
}