package top.webb_l.notificationfilter.offline.data.export_and_import

import android.app.Application
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.TestRuleNotificationViewModel

data class RuleTestNotificationData(
    val title: String,
    val subtitle: String,
    val content: String,
    val channel: String,
    val buttonGroup: String,
    val packageData: PackageData,
) {
    fun toViewModel(application: Application) = TestRuleNotificationViewModel(application).apply {
        name.value = packageData.name
        packageName.value = packageData.packageName
        title.value = try {
            this@RuleTestNotificationData.title.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        }
        subtitle.value = try {
            this@RuleTestNotificationData.subtitle.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        }
        content.value = try {
            this@RuleTestNotificationData.content.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        }
        channel.value = try {
            this@RuleTestNotificationData.channel.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        }
        buttonGroup.value = try {
            this@RuleTestNotificationData.buttonGroup.split(", ").toHashSet()
        } catch (_: Exception) {
            hashSetOf()
        }
    }

    companion object {
        fun toViewModels(
            application: Application,
            testNotificationList: List<RuleTestNotificationData>
        ): MutableList<TestRuleNotificationViewModel> {
            return mutableListOf<TestRuleNotificationViewModel>().apply {
                for (ruleTestNotificationData in testNotificationList) {
                    add(ruleTestNotificationData.toViewModel(application))
                }
            }
        }
    }
}