package top.webb_l.notificationfilter.offline

import android.annotation.SuppressLint
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.os.PowerManager
import androidx.appcompat.app.AppCompatActivity
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.model.NotificationDataBaseDao
import top.webb_l.notificationfilter.offline.model.PackageDataBaseDao
import top.webb_l.notificationfilter.offline.model.RuleDataBaseDao
import top.webb_l.notificationfilter.offline.model.TaskDataBaseDao
import top.webb_l.notificationfilter.offline.repository.local.PackageRepository
import top.webb_l.notificationfilter.offline.repository.local.RuleRepository
import top.webb_l.notificationfilter.offline.utils.*
import java.util.*

val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user")
val Context.regexTemplateDataStore by preferencesDataStore(name = "regexTemplate")

class MyApplication : Application() {
    companion object {
        const val ruleVersion = "4.0.00"
        const val ruleVersionCode = 45

        var filterServerCount = 0

        @SuppressLint("StaticFieldLeak")
        lateinit var myContext: Context
        val serviceStatus = MutableStateFlow(false)
        val errorMessage = MutableStateFlow("")

        const val ruleOutputTitleVariable = "\$t_all"
        const val ruleOutputSubTitleVariable = "\$s_all"
        const val ruleOutputContentVariable = "\$c_all"

        var blackStatus = false
        var lockStatus = false
        var unlockStatus = true

        lateinit var sharedPreferenceUtils: MySharedPreferenceUtils

        @SuppressLint("StaticFieldLeak")
        lateinit var notificationHistoryUtils: NotificationHistoryUtils

        @SuppressLint("StaticFieldLeak")
        lateinit var reductionNotificationUtils: ReductionNotificationUtils

        var uuid: String = ""

        @JvmStatic
        val upgradeRule = mutableSetOf<String>()

        @JvmStatic
        val ruleErrorCount = MutableStateFlow(0L)

        val clipboardUtils by lazy {
            ClipboardUtils.getInstance(myContext)
        }
        val textToSpeechUtils by lazy {
            TextToSpeechUtils(myContext)
        }
        val vibratorUtils by lazy {
            VibratorUtils(myContext)
        }
        val powerManager: PowerManager by lazy {
            myContext.getSystemService(Context.POWER_SERVICE) as PowerManager
        }
        val notificationManager: NotificationManager by lazy {
            myContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        }

        val packageDataBaseDao by lazy {
            PackageDataBaseDao(myContext)
        }
        val notificationDataBaseDao by lazy {
            NotificationDataBaseDao(myContext)
        }
        val ruleDataBaseDao by lazy {
            RuleDataBaseDao(myContext)
        }
        val taskDataBaseDao by lazy {
            TaskDataBaseDao(myContext)
        }

    }

    var activity: AppCompatActivity? = null
    override fun onCreate() {
        myContext = applicationContext
        sharedPreferenceUtils = MySharedPreferenceUtils(applicationContext)
        notificationHistoryUtils = NotificationHistoryUtils(applicationContext)

        serviceStatus.value = false
        super.onCreate()

        reductionNotificationUtils = ReductionNotificationUtils.getInstance(applicationContext)

        val wakeLock: PowerManager.WakeLock =
            powerManager.run {
                newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "NotificationFilter::NotificationFilterServerTag"
                ).apply {
                    acquire(10 * 60 * 1000L /*10 minutes*/)
                }
            }
        wakeLock.release()
    }
}