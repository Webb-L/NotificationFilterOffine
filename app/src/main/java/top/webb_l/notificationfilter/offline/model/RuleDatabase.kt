package top.webb_l.notificationfilter.offline.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import top.webb_l.notificationfilter.offline.local.rules.RuleDao
import top.webb_l.notificationfilter.offline.local.rules.RuleEventDao
import top.webb_l.notificationfilter.offline.local.rules.RuleOtherConfigDao
import top.webb_l.notificationfilter.offline.local.rules.RuleOutputDao
import top.webb_l.notificationfilter.offline.local.rules.RuleRangeDao
import top.webb_l.notificationfilter.offline.local.rules.RuleTestNotificationDao
import top.webb_l.notificationfilter.offline.local.rules.actions.RuleActionSettingsDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleBarrageActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleBroadcastActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleClickButtonActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleClickNotificationActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleCopyActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleEasyShareActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleFixedActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleOpenAppActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleOpenWidgetActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RulePopupActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleRemoveActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleRingtoneActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleSaveActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleShareActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleShareToAppActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleShareToServerActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleStartShortcutActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleTipActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleToastActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleVibrationActionConfigDao
import top.webb_l.notificationfilter.offline.local.rules.actions.configs.RuleWithPackageDao
import top.webb_l.notificationfilter.offline.local.rules.other.RuleErrorDao
import top.webb_l.notificationfilter.offline.local.rules.other.ShareToServerLogDao
import top.webb_l.notificationfilter.offline.model.rules.RuleEventModel
import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.model.rules.RuleOtherConfigModel
import top.webb_l.notificationfilter.offline.model.rules.RuleOutputModel
import top.webb_l.notificationfilter.offline.model.rules.RuleRangeModel
import top.webb_l.notificationfilter.offline.model.rules.RuleTestNotificationModel
import top.webb_l.notificationfilter.offline.model.rules.RuleWithPackageModel
import top.webb_l.notificationfilter.offline.model.rules.actions.RuleActionSettingsModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleBarrageActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleBroadcastActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleClickButtonActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleClickNotificationActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleCopyActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleEasyShareActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleFixedActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleOpenAppActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleOpenWidgetActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RulePopupActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleRemoveActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleRingtoneActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleSaveActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleShareActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleShareToAppActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleShareToServerActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleStartShortcutActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleTipActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleToastActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleVibrationActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.other.RuleErrorModel
import top.webb_l.notificationfilter.offline.model.rules.other.ShareToServerLogModel

/**
 * 设置数据库文件名。
 */
private const val DATABASE_NAME: String = "rules.db"

/**
 * 初始化数据配置信息。
 */
@Database(
    version = 8,
    entities = [
        RuleModel::class,
        RuleEventModel::class,
        RuleOtherConfigModel::class,
        RuleOutputModel::class,
        RuleRangeModel::class,
        RuleTestNotificationModel::class,
        RuleErrorModel::class,
        ShareToServerLogModel::class,
        RuleActionSettingsModel::class,
        RuleBarrageActionConfigModel::class,
        RuleBroadcastActionConfigModel::class,
        RuleClickButtonActionConfigModel::class,
        RuleClickNotificationActionConfigModel::class,
        RuleCopyActionConfigModel::class,
        RuleFixedActionConfigModel::class,
        RuleOpenAppActionConfigModel::class,
        RulePopupActionConfigModel::class,
        RuleRemoveActionConfigModel::class,
        RuleRingtoneActionConfigModel::class,
        RuleShareActionConfigModel::class,
        RuleShareToAppActionConfigModel::class,
        RuleShareToServerActionConfigModel::class,
        RuleTipActionConfigModel::class,
        RuleVibrationActionConfigModel::class,
        RuleEasyShareActionConfigModel::class,
        RuleStartShortcutActionConfigModel::class,
        RuleSaveActionConfigModel::class,
        RuleToastActionConfigModel::class,
        RuleOpenWidgetActionConfigModel::class,
        RuleWithPackageModel::class,
    ],
    exportSchema = true
)
abstract class RuleDatabase : RoomDatabase() {
    abstract fun ruleDao(): RuleDao
    abstract fun ruleEventDao(): RuleEventDao
    abstract fun ruleOtherConfigDao(): RuleOtherConfigDao
    abstract fun ruleOutputDao(): RuleOutputDao
    abstract fun ruleRangeDao(): RuleRangeDao
    abstract fun ruleTestNotificationDao(): RuleTestNotificationDao
    abstract fun ruleErrorDao(): RuleErrorDao
    abstract fun shareToServerLogDao(): ShareToServerLogDao
    abstract fun ruleActionSettingsDao(): RuleActionSettingsDao
    abstract fun ruleBarrageActionConfigDao(): RuleBarrageActionConfigDao
    abstract fun ruleBroadcastActionConfigDao(): RuleBroadcastActionConfigDao
    abstract fun ruleClickButtonActionConfigDao(): RuleClickButtonActionConfigDao
    abstract fun ruleClickNotificationActionConfigDao(): RuleClickNotificationActionConfigDao
    abstract fun ruleCopyActionConfigDao(): RuleCopyActionConfigDao
    abstract fun ruleFixedActionConfigDao(): RuleFixedActionConfigDao
    abstract fun ruleOpenAppActionConfigDao(): RuleOpenAppActionConfigDao
    abstract fun rulePopupActionConfigDao(): RulePopupActionConfigDao
    abstract fun ruleRemoveActionConfigDao(): RuleRemoveActionConfigDao
    abstract fun ruleRingtoneActionConfigDao(): RuleRingtoneActionConfigDao
    abstract fun ruleShareActionConfigDao(): RuleShareActionConfigDao
    abstract fun ruleShareToAppActionConfigDao(): RuleShareToAppActionConfigDao
    abstract fun ruleShareToServerActionConfigDao(): RuleShareToServerActionConfigDao
    abstract fun ruleTipActionConfigDao(): RuleTipActionConfigDao
    abstract fun ruleVibrationActionConfigDao(): RuleVibrationActionConfigDao
    abstract fun ruleEasyShareActionConfigDao(): RuleEasyShareActionConfigDao
    abstract fun ruleStartShortcutActionConfigDao(): RuleStartShortcutActionConfigDao
    abstract fun ruleSaveActionConfigDao(): RuleSaveActionConfigDao
    abstract fun ruleToastActionConfigDao(): RuleToastActionConfigDao
    abstract fun ruleOpenWidgetActionConfigDao(): RuleOpenWidgetActionConfigDao
    abstract fun ruleWithPackageDao(): RuleWithPackageDao

    companion object {
        private var instance: RuleDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE rule ADD COLUMN 'isFixed' INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE ruleRemoveActionConfig ADD COLUMN 'isRepeat' INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE ruleRemoveActionConfig ADD COLUMN 'repeatHour' INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE ruleRemoveActionConfig ADD COLUMN 'repeatMinute' INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE ruleActionSettings ADD COLUMN 'isFailedExec' INTEGER NOT NULL DEFAULT 0")
            }
        }
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE rule ADD COLUMN 'isUse' INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE TABLE IF NOT EXISTS `ruleWithPackage` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `rUid` TEXT NOT NULL, `packageId` INTEGER NOT NULL, `type` INTEGER NOT NULL)")
            }
        }
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ruleRemoveActionConfig ADD COLUMN 'isBefore' INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE TABLE IF NOT EXISTS `ruleSaveActionConfig` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `rUid` TEXT NOT NULL, `location` INTEGER NOT NULL, `config` TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `ruleToastActionConfig` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `rUid` TEXT NOT NULL, `text` TEXT NOT NULL)")
            }
        }
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("alter table rule add screenOrientation TEXT not null default ''")
                db.execSQL("alter table ruleActionSettings add screenOrientation TEXT not null default ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ruleOpenWidgetActionConfig
                    (
                        id           integer primary key autoincrement not null,
                        rUid         text                              not null,
                        displayType  integer                           not null,
                        locationType integer                           not null,
                        alpha        integer                           not null,
                        width        integer                           not null,
                        height       integer                           not null,
                        x            integer                           not null,
                        y            integer                           not null,
                        widgetId     integer                           not null,
                        packageName  TEXT                              not null,
                        className    text                              not null
                    );
                """.trimIndent()
                )
            }
        }
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("alter table ruleBarrageActionConfig add style TEXT not null default ''")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ruleRemoveActionConfig ADD COLUMN 'isFixed' INTEGER NOT NULL DEFAULT 0")

                // 删除表中的字段
                db.execSQL(
                    """
                    create table new_rule
                    (
                        id                   INTEGER not null primary key autoincrement,
                        rUid                 TEXT    not null,
                        uuid                 TEXT    not null,
                        versionCode          INTEGER not null,
                        ruleName             TEXT    not null,
                        ruleDescription      TEXT    not null,
                        ruleChannelType      INTEGER not null,
                        ruleChannel          TEXT    not null,
                        ruleMatchType        INTEGER not null,
                        ruleNotificationType INTEGER not null,
                        ruleNotification     TEXT    not null,
                        ruleTitleType        INTEGER not null,
                        ruleTitle            TEXT    not null,
                        ruleSubTitleType     INTEGER not null,
                        ruleSubTitle         TEXT    not null,
                        ruleContentType      INTEGER not null,
                        ruleContent          TEXT    not null,
                        ruleButtonType       INTEGER not null,
                        ruleButton           TEXT    not null,
                        price                INTEGER not null,
                        delayRun             INTEGER not null,
                        runRandomCount       INTEGER not null,
                        runCount             INTEGER not null,
                        runRandomCountFail   INTEGER not null,
                        runCountFail         TEXT    not null,
                        runDateRanges        TEXT    not null,
                        runTimeRanges        TEXT    not null,
                        isUse                INTEGER not null,
                        isUpload             INTEGER not null,
                        isLocking            INTEGER not null,
                        isAutoUpgrade        INTEGER not null,
                        isFixed              INTEGER not null
                    );
                """.trimIndent()
                )
                db.execSQL(
                    "INSERT INTO new_rule (id, rUid, uuid, versionCode, ruleName, ruleDescription, ruleChannelType, ruleChannel, ruleMatchType, ruleNotificationType, ruleNotification, ruleTitleType, ruleTitle, ruleSubTitleType, ruleSubTitle, ruleContentType, ruleContent, ruleButtonType, ruleButton, price, delayRun, runRandomCount, runCount, runRandomCountFail, runCountFail, runRandomCount, runDateRanges, runTimeRanges, isUse, isUpload, isLocking, isAutoUpgrade, isFixed) " +
                            "SELECT id, rUid, uuid, versionCode, ruleName, ruleDescription, ruleChannelType, ruleChannel, ruleMatchType, ruleNotificationType, ruleNotification, ruleTitleType, ruleTitle, ruleSubTitleType, ruleSubTitle, ruleContentType, ruleContent, ruleButtonType, ruleButton, price, delayRun, runRandomCount, runCount, runRandomCountFail, runCountFail, runRandomCount, runDateRanges, runTimeRanges, isUse, isUpload, isLocking, isAutoUpgrade, isFixed FROM rule"
                )
                db.execSQL("DROP TABLE rule")
                db.execSQL("ALTER TABLE new_rule RENAME TO rule")
                db.execSQL("create unique index index_rule_rUid on rule (rUid);")


                // 删除表中的字段
                db.execSQL(
                    """
                    create table new_ruleActionSettings
                    (
                        id                 INTEGER not null primary key autoincrement,
                        rUid               TEXT    not null,
                        event              INTEGER not null,
                        delay              INTEGER not null,
                        runRandomCount     INTEGER not null,
                        runCount           INTEGER not null,
                        runRandomCountFail INTEGER not null,
                        runCountFail       TEXT    not null,
                        isFailedExec       INTEGER not null,
                        runDateRanges      TEXT    not null,
                        runTimeRanges      TEXT    not null,
                        screenType         TEXT    not null
                    );
                """.trimIndent()
                )
                db.execSQL(
                    "INSERT INTO new_ruleActionSettings (id, rUid, event, delay, runRandomCount, runCount, runRandomCountFail, runCountFail, isFailedExec, runDateRanges, runTimeRanges, screenType) " +
                            "SELECT id, rUid, event, delay, runRandomCount, runCount, runRandomCountFail, runCountFail, isFailedExec, runDateRanges, runTimeRanges, screenOrientation FROM ruleActionSettings"
                )
                db.execSQL("DROP TABLE ruleActionSettings")
                db.execSQL("ALTER TABLE new_ruleActionSettings RENAME TO ruleActionSettings")


                // 删除表中的字段
                db.execSQL(
                    """
                    create table new_ruleShareActionConfig
                    (
                        id         INTEGER not null primary key autoincrement,
                        rUid       TEXT    not null,
                        title      TEXT    not null,
                        subtitle   TEXT    not null,
                        content    TEXT    not null
                    );
                """.trimIndent()
                )
                db.execSQL(
                    "INSERT INTO new_ruleShareActionConfig (id, rUid, title, subtitle, content) " +
                            "SELECT id, rUid, title, subtitle, content FROM ruleShareActionConfig"
                )
                db.execSQL("DROP TABLE ruleShareActionConfig")
                db.execSQL("ALTER TABLE new_ruleShareActionConfig RENAME TO ruleShareActionConfig")

                db.execSQL("ALTER TABLE ruleShareActionConfig ADD COLUMN 'type' INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE ruleShareActionConfig ADD COLUMN 'second' INTEGER NOT NULL DEFAULT 5")
                db.execSQL("ALTER TABLE ruleShareActionConfig ADD COLUMN 'followType' INTEGER NOT NULL DEFAULT 0")
                db.execSQL("update ruleActionSettings set screenType = '0, 1, 2, 3, 4'")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ruleWithPackage ADD COLUMN 'packageGroupId' INTEGER NOT NULL DEFAULT 0")
            }

        }

        @Synchronized
        fun getDatabase(context: Context): RuleDatabase {
            instance?.let {
                return it
            }
            return Room.databaseBuilder(
                context,
                RuleDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                )
                .build()
                .apply {
                    instance = this
                }
        }
    }
}

class RuleDataBaseDao(context: Context) {
    private val rdb: RuleDatabase = RuleDatabase.getDatabase(context)
    val ruleDao = rdb.ruleDao()
    val ruleEventDao = rdb.ruleEventDao()
    val ruleOtherConfigDao = rdb.ruleOtherConfigDao()
    val ruleOutputDao = rdb.ruleOutputDao()
    val ruleRangeDao = rdb.ruleRangeDao()
    val ruleTestNotificationDao = rdb.ruleTestNotificationDao()
    val ruleErrorDao = rdb.ruleErrorDao()
    val shareToServerLogDao = rdb.shareToServerLogDao()
    val ruleActionSettingsDao = rdb.ruleActionSettingsDao()
    val ruleBarrageActionConfigDao = rdb.ruleBarrageActionConfigDao()
    val ruleBroadcastActionConfigDao = rdb.ruleBroadcastActionConfigDao()
    val ruleClickButtonActionConfigDao = rdb.ruleClickButtonActionConfigDao()
    val ruleClickNotificationActionConfigDao = rdb.ruleClickNotificationActionConfigDao()
    val ruleCopyActionConfigDao = rdb.ruleCopyActionConfigDao()
    val ruleFixedActionConfigDao = rdb.ruleFixedActionConfigDao()
    val ruleOpenAppActionConfigDao = rdb.ruleOpenAppActionConfigDao()
    val rulePopupActionConfigDao = rdb.rulePopupActionConfigDao()
    val ruleRemoveActionConfigDao = rdb.ruleRemoveActionConfigDao()
    val ruleRingtoneActionConfigDao = rdb.ruleRingtoneActionConfigDao()
    val ruleShareActionConfigDao = rdb.ruleShareActionConfigDao()
    val ruleShareToAppActionConfigDao = rdb.ruleShareToAppActionConfigDao()
    val ruleShareToServerActionConfigDao = rdb.ruleShareToServerActionConfigDao()
    val ruleTipActionConfigDao = rdb.ruleTipActionConfigDao()
    val ruleVibrationActionConfigDao = rdb.ruleVibrationActionConfigDao()
    val ruleEasyShareActionConfigDao = rdb.ruleEasyShareActionConfigDao()
    val ruleStartShortcutActionConfigDao = rdb.ruleStartShortcutActionConfigDao()
    val ruleSaveActionConfigDao = rdb.ruleSaveActionConfigDao()
    val ruleToastActionConfigDao = rdb.ruleToastActionConfigDao()
    val ruleOpenWidgetActionConfigDao = rdb.ruleOpenWidgetActionConfigDao()
    val ruleWithPackageDao = rdb.ruleWithPackageDao()
}