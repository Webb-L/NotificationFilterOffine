package top.webb_l.notificationfilter.offline.ui.activity.local

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.core.app.NotificationManagerCompat
import androidx.databinding.DataBindingUtil
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationManager
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ActivityMainBinding
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.notifications.ImportNotificationActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.*
import top.webb_l.notificationfilter.offline.userDataStore


class MainActivity : BaseActivity() {
    private lateinit var binding: ActivityMainBinding

    private var notificationStatus: MaterialSwitch? = null
    private var filterTipNotification: MaterialSwitch? = null

    @SuppressLint("WrongThread")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
            val navView: BottomNavigationView = binding.navView
            val navHostController =
                supportFragmentManager.findFragmentById(R.id.nav_host_fragment_activity_main2) as NavHostFragment
            val navController = navHostController.navController
            navView.selectedItemId = R.id.navigation_notification
            navController.addOnDestinationChangedListener { _, destination, _ ->
                binding.topAppBar.title = destination.label
            }
            navView.setupWithNavController(navController)

        } catch (e: Exception) {
            MaterialAlertDialogBuilder(this).setMessage(e.toString()).show()
        }

        newbieTips()
        initNavigationView()

        binding.topAppBar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.settings -> startActivity(Intent(this, SettingsActivity::class.java))
                else -> {}
            }
            true
        }

        lifecycleScope.launch {
            userDataStore.data.collect { preference ->
                MyApplication.uuid = preference[stringPreferencesKey("uuid")].toString()
            }
        }
    }

    private fun initNavigationView() {
        binding.topAppBar.setNavigationOnClickListener {
            binding.drawerLayout.open()
        }

        val menu = binding.navigationView.menu
        notificationStatus =
            menu.findItem(R.id.app_bar_switch).actionView?.findViewById(R.id.notification_status)
        notificationStatus?.isChecked = isNotificationListenersEnabled()
        notificationStatus?.setOnClickListener {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        }

        filterTipNotification =
            menu.findItem(R.id.filter_tip_notification).actionView?.findViewById(R.id.notification_status)
        filterTipNotification?.isChecked =
            sharedPreferenceUtils.shared.getBoolean("filter_tip_notification", true)
        filterTipNotification?.setOnCheckedChangeListener { _, status ->
            if (!status) {
                notificationManager.cancel(20667832)
            }
            sharedPreferenceUtils.edit.apply {
                putBoolean("filter_tip_notification", status)
                apply()
            }
        }

        binding.navigationView.setNavigationItemSelectedListener { menuItem ->
            val intent = Intent(this, ImportExportRulesActivity::class.java)
            when (menuItem.itemId) {
                R.id.app_bar_switch -> startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                R.id.import_rules -> {
                    intent.putExtra("type", true)
                    startActivity(intent)
                }

                R.id.export_rules -> {
                    intent.putExtra("type", false)
                    startActivity(intent)
                }

                R.id.test_rules -> startActivity(
                    Intent(
                        this, RuleTestActivity::class.java
                    )
                )

                R.id.regex_template -> startActivity(
                    Intent(
                        this, RuleRegexTemplateManageActivity::class.java
                    )
                )

                R.id.save_notification -> startActivity(
                    Intent(
                        this, RuleSaveNotificationActivity::class.java
                    )
                )

                R.id.rule_broadcast_mode -> startActivity(
                    Intent(
                        this, RuleBroadcastModeActivity::class.java
                    )
                )

                R.id.filter_tip_notification -> filterTipNotification?.isChecked =
                    !filterTipNotification?.isChecked!!

                R.id.import_notification -> startActivity(
                    Intent(
                        this, ImportNotificationActivity::class.java
                    )
                )

                R.id.quit -> finish()
                else -> {}
            }

            if (menuItem.itemId != R.id.app_bar_switch && menuItem.itemId != R.id.filter_tip_notification) binding.drawerLayout.close()

            true
        }
    }

    /**
     * 新手提示。
     */
    private fun newbieTips() {
        if (!sharedPreferenceUtils.shared.getBoolean("isNewbieTips", false)) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.newbie_tips)
                .setMessage(R.string.newbie_tips_description)
                .setCancelable(false)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    sharedPreferenceUtils.edit.putBoolean("isNewbieTips", true).apply()
                }
                .show()
        }
    }

    /**
     * 判断权限是否开启。
     * @return 返回权限状态。
     */
    private fun isNotificationListenersEnabled(): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName!!)

    override fun onResume() {
        super.onResume()
        notificationStatus?.isChecked = isNotificationListenersEnabled()
    }
}