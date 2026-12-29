package top.webb_l.notificationfilter.offline.local.tasks

import androidx.room.*
import top.webb_l.notificationfilter.offline.model.tasks.TaskModel

@Dao
interface TaskDao {
    /**
     * 插入单条规则
     * @param data TaskModel
     * @return Long
     */
    @Insert
    suspend fun insert(data: TaskModel): Long

    /**
     * 插入多条规则
     * @param data TaskModel
     * @return List<Long>
     */
    @Insert
    suspend fun insert(vararg data: TaskModel): List<Long>

    /**
     * 删除单条数据
     * @param data TaskModel
     */
    @Delete
    suspend fun delete(data: TaskModel)

    /**
     * 删除多条数据
     * @param data TaskModel
     */
    @Delete
    suspend fun delete(vararg data: TaskModel)

    /**
     * 删除所有数据
     */
    @Query("delete from task")
    suspend fun deleteAll()

    /**
     * 更新单条数据
     * @param data TaskModel
     */
    @Update
    suspend fun update(data: TaskModel)

    /**
     * 更新多条数据
     * @param data TaskModel
     */
    @Update
    suspend fun update(vararg data: TaskModel)

    /**
     * 查询任务。
     * @return List<TaskModel>
     */
    @Query("select * from task order by name")
    suspend fun queryAll(): List<TaskModel>

    /**
     * 查询任务。
     * @param start Int
     * @param end Int
     * @return List<TaskModel>
     */
    @Query("select * from task order by name limit :start, :end")
    suspend fun queryAll(start: Int, end: Int): List<TaskModel>

    /**
     * 根据Id查询任务。
     * @param id Long
     * @return TaskModel
     */
    @Query("select * from task where id = :id")
    suspend fun queryTaskById(id: Long): TaskModel

    /**
     * 根据operate和packageGroupId和rUIds。
     * @param packageGroupId Long
     * @param rUIds String
     * @return List<TaskModel>
     */
    @Query("select * from task where operate = 1 and packageGroupId = :packageGroupId and rUIds = :rUIds")
    suspend fun queryTaskByLiftPackageGroupIdRUIds(
        packageGroupId: Long,
        rUIds: String
    ): List<TaskModel>

    /**
     * 根据RuId查询任务
     * @param rUId String
     * @return TaskModel?
     */
    @Query("select * from task where rUIds like :rUId")
    suspend fun queryTaskByRuId(rUId: String): TaskModel?

    /**
     * 根据operate。
     * @return List<TaskModel>
     */
    @Query("select * from task where operate = 0")
    suspend fun queryTaskByUseRule(): List<TaskModel>

    /**
     * 根据type。
     * @return List<TaskModel>
     */
    @Query("select * from task where type = :type")
    suspend fun queryTaskByType(type: Int): List<TaskModel>
}