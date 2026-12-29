package top.webb_l.notificationfilter.offline.viewmodel.local.packages

import android.annotation.SuppressLint
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.ui.activity.local.notifications.NotificationActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageInfoActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleEditActivity

class PackageViewModel(
    val id: Int,
    val name: String,
    val packageName: String,
    private var rules: Int,
    private var filters: Int,
    private var groups: Int,
    private val channelIds: Int,
    val uid: Int,
    application: Application
) : AndroidViewModel(application) {
    @SuppressLint("StaticFieldLeak")
    private val context: Context = getApplication<Application>().applicationContext
    var icon: Drawable? = null
    var isInstall: Boolean = true

    /**
     * 规则数量。
     */
    fun ruleCount(): String = context.getString(R.string.rule_count_text)
        .replace("#c", rules.toString())

    /**
     * 通知数量。
     */
    fun filterCount(): String =
        context.getString(R.string.notification_count_text)
            .replace("#c", filters.toString())

    // 应用组数量。
    fun groupCount(): String = context.getString(R.string.package_group_count_text, groups)

    // 通知渠道数量。
    fun channelIdCount(): String =
        context.getString(R.string.notification_channel_count_text, channelIds)

    /**
     * 跳转到应用信息页面。
     */
    fun toAppInfo() {
        val intent = Intent(context, PackageInfoActivity::class.java)
        intent.putExtra("id", id)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /**
     * 跳转到应用设置页面。
     */
    fun toSelfSetting() {
        val intent = Intent()
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.action = "android.settings.APPLICATION_DETAILS_SETTINGS"
        intent.data = Uri.fromParts("package", packageName, null)
        context.startActivity(intent)
    }

    /**
     * 跳转到自身通知分组。
     */
    fun toSelfNotificationGroup() {
        val intent = Intent(context, NotificationActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.putExtra("packageId", id)
        intent.putExtra("type", false)
        context.startActivity(intent)
    }

    /**
     * 跳转到自身过滤规则列表。
     */
    fun toSelfRules() {
        val intent = Intent(context, RuleEditActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.putExtra("type", 0)
        intent.putExtra("packageId", id)
        context.startActivity(intent)
    }

    /**
     * 将字符串写入剪切板。
     * @param content String
     */
    fun writeToClipboard(content: String) {
        val clipboardManager =
            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboardManager.setPrimaryClip(
            ClipData.newPlainText(
                "app_info",
                content
            )
        )
    }

    /**
     * 打开某个应用。
     * @param packageName String
     */
    fun openApp(packageName: String) {
        try {
            context.startActivity(
                context.packageManager.getLaunchIntentForPackage(
                    packageName
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                context,
                context.getString(R.string.open_failure),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    suspend fun loadCount() {
        rules = MyApplication.ruleDataBaseDao.ruleWithPackageDao.queryRuIdsByPackageId(id).size
        groups = MyApplication.packageDataBaseDao.packageGroupWithPackageDao
            .queryPackageGroupSizeByPackageId(id) ?: 0
        filters = MyApplication.notificationDataBaseDao.notificationDao.queryPackageIdBySize(id)
    }
}