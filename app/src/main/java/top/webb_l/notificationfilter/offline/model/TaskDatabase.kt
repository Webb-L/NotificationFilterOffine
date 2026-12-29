package top.webb_l.notificationfilter.offline.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import top.webb_l.notificationfilter.offline.local.tasks.TaskDao
import top.webb_l.notificationfilter.offline.model.tasks.TaskModel

/**
 * 设置数据库文件名。
 */
private const val DATABASE_NAME: String = "tasks.db"

/**
 * 初始化数据配置信息。
 */
@Database(
    version = 1,
    entities = [
        TaskModel::class,
    ],
    exportSchema = false
)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        private var instance: TaskDatabase? = null

        @Synchronized
        fun getDatabase(context: Context): TaskDatabase {
            instance?.let {
                return it
            }
            return Room.databaseBuilder(
                context,
                TaskDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(
                )
                .fallbackToDestructiveMigration()
                .build()
                .apply {
                    instance = this
                }
        }
    }
}

class TaskDataBaseDao(context: Context) {
    private val tdb: TaskDatabase = TaskDatabase.getDatabase(context)
    val taskDao = tdb.taskDao()
}