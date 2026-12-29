package top.webb_l.notificationfilter.offline.ui.activity.local

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.NotificationManagerCompat
import androidx.preference.EditTextPreference
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import net.lingala.zip4j.ZipFile
import top.webb_l.notificationfilter.offline.BuildConfig
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.service.DeleteOverdueNotificationService
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity
import java.io.File

private const val TITLE_TAG = "settingsActivityTitle"

class SettingsActivity : BaseActivity(),
    PreferenceFragmentCompat.OnPreferenceStartFragmentCallback {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTitle(R.string.settings)
        setContentView(R.layout.settings_activity)
        val headerFragment = HeaderFragment(this)
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.settings, headerFragment)
                .commit()
        } else {
            title = savedInstanceState.getCharSequence(TITLE_TAG)
        }
        supportFragmentManager.addOnBackStackChangedListener {
            if (supportFragmentManager.backStackEntryCount == 0) {
                setTitle(R.string.settings)
                findViewById<MaterialToolbar>(R.id.topAppBar).setNavigationIcon(R.drawable.ic_baseline_close)
            } else {
                findViewById<MaterialToolbar>(R.id.topAppBar).setNavigationIcon(R.drawable.ic_baseline_arrow_back)
            }
        }
        findViewById<MaterialToolbar>(R.id.topAppBar).setNavigationOnClickListener {
            if (supportFragmentManager.backStackEntryCount == 0) finish() else supportFragmentManager.popBackStack()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Save current activity title so we can set it again after a configuration change
        outState.putCharSequence(TITLE_TAG, title)
    }

    override fun onSupportNavigateUp(): Boolean {
        if (supportFragmentManager.popBackStackImmediate()) {
            return true
        }
        return super.onSupportNavigateUp()
    }

    override fun onPreferenceStartFragment(
        caller: PreferenceFragmentCompat,
        pref: Preference
    ): Boolean {
        // Instantiate the new Fragment
        val args = pref.extras
        val fragment = supportFragmentManager.fragmentFactory.instantiate(
            classLoader,
            pref.fragment.toString()
        ).apply {
            arguments = args
            setTargetFragment(caller, 0)
        }
        // Replace the existing Fragment with the new Fragment
        supportFragmentManager.beginTransaction()
            .replace(R.id.settings, fragment)
            .addToBackStack(null)
            .commit()
        title = pref.title
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (supportFragmentManager.backStackEntryCount == 0 && item.itemId == android.R.id.home) finish()
        return super.onOptionsItemSelected(item)
    }

    class HeaderFragment(activity: SettingsActivity) :
        PreferenceFragmentCompat() {
        private val files = mutableListOf<File>()
        private val selectFiles = mutableListOf<File>()
        private val fileBooleans = mutableListOf<Boolean>()

        private val exportSettings =
            activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                val intent = it.data ?: return@registerForActivityResult
                val uri = intent.data ?: return@registerForActivityResult
                val cacheExportSettings = File(requireContext().cacheDir, "export_settings.zip")
                ZipFile(cacheExportSettings).apply {
                    addFiles(selectFiles)
                }

                activity.contentResolver.openOutputStream(uri, "w")?.use { output ->
                    output.write(cacheExportSettings.readBytes())
                }
                cacheExportSettings.delete()
            }

        private val importSettings =
            activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                val intent = it.data ?: return@registerForActivityResult
                val uri = intent.data ?: return@registerForActivityResult
                val readBytes =
                    requireActivity().contentResolver.openInputStream(uri)
                        ?.readBytes()
                        ?: return@registerForActivityResult
                val importSettings =
                    File(requireContext().cacheDir.absolutePath, "import_settings.zip")
                importSettings.writeBytes(readBytes)
                val tempSettings = File(requireContext().cacheDir.absolutePath + "/settings/")
                if (!tempSettings.exists()) tempSettings.mkdir()
                ZipFile(importSettings).extractAll(tempSettings.absolutePath)
                val datastore = mutableListOf<File>()
                val shared = mutableListOf<File>()
                tempSettings.listFiles()?.forEach { file ->
                    if (file.absolutePath.endsWith(".preferences_pb")) {
                        datastore.add(file)
                    }
                    if (file.absolutePath.endsWith(".xml")) {
                        shared.add(file)
                    }
                }

                for (dataFile in datastore) {
                    dataFile.copyTo(
                        File("${requireContext().filesDir}/datastore/${dataFile.name}"),
                        true
                    )
                }

                for (shareFile in shared) {
                    shareFile.copyTo(
                        File("${requireContext().dataDir}/shared_prefs/${shareFile.name}"),
                        true
                    )
                }
                importSettings.delete()
                tempSettings.delete()
                Toast.makeText(requireContext(), R.string.restart_tip, Toast.LENGTH_SHORT).show()
            }

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.header_preferences, rootKey)
            findPreference<Preference>("setting_about")?.setOnPreferenceClickListener {
                startActivity(Intent(it.context, AboutActivity::class.java))
                true
            }

            val isHideActivity = findPreference<SwitchPreferenceCompat>("is_hide_activity")
            isHideActivity?.setOnPreferenceChangeListener { preference, newValue ->
                val activityManager =
                    preference.context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                activityManager.apply {
                    if (!appTasks.isNullOrEmpty()) {
                        appTasks[0].setExcludeFromRecents((newValue as Boolean? == true))
                    }
                }
                true
            }

            findPreference<Preference>("setting_clear_data")?.setOnPreferenceClickListener {
                startActivity(Intent(it.context, ClearDataActivity::class.java))
                true
            }

            findPreference<ListPreference>("theme_mode")?.apply {
                val stringArray = context.resources.getStringArray(R.array.theme_entries)
                summary = stringArray[this.value.toString().toInt()]
                setOnPreferenceChangeListener { preference, newValue ->
                    val index = newValue.toString()
                    preference.summary = stringArray[index.toInt()]
                    AppCompatDelegate.setDefaultNightMode(
                        when (index.toInt()) {
                            1 -> AppCompatDelegate.MODE_NIGHT_NO
                            2 -> AppCompatDelegate.MODE_NIGHT_YES
                            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                        }
                    )
                    true
                }
            }

            findPreference<Preference>("import_settings")?.setOnPreferenceClickListener {
                importSettings.launch(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    type = "application/zip"
                })
                true
            }

            findPreference<Preference>("export_settings")?.setOnPreferenceClickListener {
                files.clear()
                selectFiles.clear()
                fileBooleans.clear()
                files.addAll(File("${requireContext().filesDir}/datastore").listFiles()!!)
                files.remove(File("${requireContext().filesDir}/datastore/user.preferences_pb"))
                files.add(File("${requireContext().dataDir}/shared_prefs/config.xml"))
                files.add(File("${requireContext().dataDir}/shared_prefs/${requireContext().packageName}_preferences.xml"))
                repeat(files.size) {
                    fileBooleans.add(false)
                }
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.export_settings)
                    .setMultiChoiceItems(
                        files.map { it.name }.toTypedArray(),
                        fileBooleans.toBooleanArray()
                    ) { _, which, check ->
                        if (check) {
                            selectFiles.add(files[which])
                        } else {
                            selectFiles.remove(files[which])
                        }
                    }
                    .setNegativeButton(android.R.string.cancel) { _, _ -> }
                    .setPositiveButton(android.R.string.ok) { _, _ ->
                        exportSettings.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                            type = "application/zip"
                            putExtra(
                                Intent.EXTRA_TITLE,
                                "settings_${BuildConfig.VERSION_NAME}_${System.currentTimeMillis()}.zip"
                            )
                        })
                    }
                    .show()
                true
            }
        }
    }

    class RuleCreateEditFragment : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.rule_create_edit_page_preferences, rootKey)
        }
    }

    class RuleExportFragment : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.rule_export_preferences, rootKey)
            findPreference<EditTextPreference>("rule_save_file_name").also {
                it?.summary =
                    it?.sharedPreferences?.getString("rule_save_file_name", "rule_\$time.json")
                it?.setOnPreferenceChangeListener { _, newValue ->
                    it.summary = newValue.toString()
                    true
                }
            }
            findPreference<EditTextPreference>("rule_save_path").also {
                it?.summary = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOCUMENTS
                ).toString()
                it?.setOnPreferenceChangeListener { preference, newValue ->
                    it.summary = newValue.toString()
                    true
                }
            }
        }
    }

    class NotificationHistoryManageFragment : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.notification_history_manage_preferences, rootKey)
            findPreference<ListPreference>("notification_save_time")?.apply {
                summary = entries[value.toInt()]
                setOnPreferenceChangeListener { _, newValue ->
                    val index = newValue.toString().toInt()
                    summary = entries[index]
                    true
                }
            }
        }
    }

    class ServiceManageFragment : PreferenceFragmentCompat() {
        private var notificationListening: SwitchPreferenceCompat? = null
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.service_manage_preferences, rootKey)
            /**
             * 通知监听服务。
             */
            notificationListening = findPreference("notification_listening_service")
            notificationListening?.setOnPreferenceClickListener {
                startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                true
            }

            setPreferenceChangeListener(
                "is_use_scheduled_cleanup_notification_service",
                DeleteOverdueNotificationService::class.java
            )

        }

        private fun <T : Any> setPreferenceChangeListener(
            preferenceKey: String,
            className: Class<T>
        ) {
            findPreference<SwitchPreferenceCompat>(preferenceKey)
                ?.setOnPreferenceChangeListener { _, newValue ->
                    if ((newValue as Boolean)) {
                        requireActivity().startService(Intent(requireContext(), className))
                    } else {
                        requireActivity().stopService(Intent(requireContext(), className))
                    }
                    true
                }
        }

        override fun onResume() {
            notificationListening?.isChecked = isNotificationListenersEnabled()
            super.onResume()
        }

        /**
         * 判断权限是否开启。
         * @return 返回权限状态。
         */
        private fun isNotificationListenersEnabled(): Boolean =
            NotificationManagerCompat.getEnabledListenerPackages(requireContext())
                .contains(requireContext().packageName)
    }

    class FilterRuleFragment : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.filter_rule_preferences, rootKey)
        }
    }
}