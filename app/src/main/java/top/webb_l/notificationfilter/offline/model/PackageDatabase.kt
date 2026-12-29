package top.webb_l.notificationfilter.offline.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import top.webb_l.notificationfilter.offline.local.packages.PackageDao
import top.webb_l.notificationfilter.offline.local.packages.PackageGroupDao
import top.webb_l.notificationfilter.offline.local.packages.PackageGroupWithPackageDao
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupWithPackageModel
import top.webb_l.notificationfilter.offline.model.packages.PackageModel

/**
 * 设置数据库文件名。
 */
private const val DATABASE_NAME: String = "packages.db"

/**
 * 初始化数据配置信息。
 */
@Database(
    version = 3,
    entities = [
        PackageModel::class,
        PackageGroupModel::class,
        PackageGroupWithPackageModel::class
    ],
    exportSchema = false
)
abstract class PackageDatabase : RoomDatabase() {
    abstract fun packageDao(): PackageDao
    abstract fun packageGroupDao(): PackageGroupDao
    abstract fun packageGroupWithPackageDao(): PackageGroupWithPackageDao

    companion object {
        private var instance: PackageDatabase? = null
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE packageGroup ADD COLUMN 'isFixed' INTEGER NOT NULL DEFAULT 0")
            }
        }
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE package ADD COLUMN 'isSystem' INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Synchronized
        fun getDatabase(context: Context): PackageDatabase {
            instance?.let {
                return it
            }
            return Room.databaseBuilder(
                context,
                PackageDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3
                )
                .build()
                .apply {
                    instance = this
                }
        }
    }
}

class PackageDataBaseDao(context: Context) {
    private val packageDataBase = PackageDatabase.getDatabase(context)
    val packageDao: PackageDao = packageDataBase.packageDao()
    val packageGroupDao: PackageGroupDao = packageDataBase.packageGroupDao()
    val packageGroupWithPackageDao: PackageGroupWithPackageDao =
        packageDataBase.packageGroupWithPackageDao()
}
