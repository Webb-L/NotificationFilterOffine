package top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config

import android.view.View

interface BasePackageViewModel {
    val label: String
    val packageName: String
    val activity: String
    var config: String
    val isEnabled: Boolean

    /**
     * 测试动作。
     * @param view View
     */
    fun testAction(view: View)

    /**
     * 显示分享参数页面
     * @param view View
     */
    fun settingShareArguments(view: View)

    /**
     * ViewModel TO Model
     * @param rUid String
     * @return Any
     */
    fun toModel(rUid: String): Any
}