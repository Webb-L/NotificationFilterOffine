package top.webb_l.notificationfilter.offline.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import top.webb_l.notificationfilter.offline.local.notifications.NotificationDao
import top.webb_l.notificationfilter.offline.local.notifications.NotificationUseRuleDao
import top.webb_l.notificationfilter.offline.model.notifications.NotificationModel
import top.webb_l.notificationfilter.offline.model.notifications.NotificationUseRuleModel

/**
 * 设置数据库文件名。
 */
private const val DATABASE_NAME: String = "notifications.db"

/**
 * 初始化数据配置信息。
 */
@Database(
    version = 2,
    entities = [
        NotificationModel::class,
        NotificationUseRuleModel::class,
    ],
//    autoMigrations = [
//        AutoMigration(
//            from = 1,
//            to = 2,
//        )
//    ],
    exportSchema = true
)
abstract class NotificationDatabase : RoomDatabase() {
    abstract fun notificationDao(): NotificationDao
    abstract fun notificationUseRuleDao(): NotificationUseRuleDao

    companion object {
        private var instance: NotificationDatabase? = null
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    database.query("select template,smallIcon,largeIcon,progress,summaryText,picture,chat from notification limit 1")
                } catch (_: Exception) {
                    database.execSQL("ALTER TABLE notification ADD COLUMN 'template' TEXT NOT NULL DEFAULT ''")
                    database.execSQL("ALTER TABLE notification ADD COLUMN 'smallIcon' TEXT NOT NULL DEFAULT ''")
                    database.execSQL("ALTER TABLE notification ADD COLUMN 'largeIcon' TEXT NOT NULL DEFAULT ''")
                    database.execSQL("ALTER TABLE notification ADD COLUMN 'progress' TEXT NOT NULL DEFAULT ''")
                    database.execSQL("ALTER TABLE notification ADD COLUMN 'summaryText' TEXT NOT NULL DEFAULT ''")
                    database.execSQL("ALTER TABLE notification ADD COLUMN 'picture' TEXT NOT NULL DEFAULT ''")
                    database.execSQL("ALTER TABLE notification ADD COLUMN 'chat' TEXT NOT NULL DEFAULT ''")
                }
            }
        }

        @Synchronized
        fun getDatabase(context: Context): NotificationDatabase {
            instance?.let {
                return it
            }
            return Room.databaseBuilder(
                context,
                NotificationDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigration()
                .build()
                .apply {
                    instance = this
                }
        }
    }
}

class NotificationDataBaseDao(
    context: Context
) {
    private val notificationDataBase = NotificationDatabase.getDatabase(context)
    val notificationDao: NotificationDao = notificationDataBase.notificationDao()
    val notificationUseRuleDao: NotificationUseRuleDao =
        notificationDataBase.notificationUseRuleDao()
}