package top.webb_l.notificationfilter.offline.ui.activity.local

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity
import top.webb_l.notificationfilter.offline.ui.activity.InitActivity

val Context.initDataStore by preferencesDataStore(name = "init")

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initIntent = Intent(this, InitActivity::class.java)
        val mainIntent = Intent(this, MainActivity::class.java)
        val upgradeIntent = Intent(this, UpgradeActivity::class.java)
        val upgradeVersion =
            sharedPreferenceUtils.shared.getInt("upgradeVersion", MyApplication.ruleVersionCode)
        lifecycleScope.launch {
            initDataStore.data.first { preference ->
                startActivity(
                    if (preference[booleanPreferencesKey("init")] == true) {
                        if (upgradeVersion < MyApplication.ruleVersionCode) {
                            upgradeIntent
                        } else {
                            mainIntent
                        }
                    } else {
                        sharedPreferenceUtils.edit.apply {
                            putInt("upgradeVersion", MyApplication.ruleVersionCode)
                            apply()
                        }
                        initIntent
                    }
                )
                finish()
                true
            }
        }
    }
}