package top.webb_l.notificationfilter.offline.ui.component

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.databinding.DataBindingUtil
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.component.SelectStartShortcutAdapter
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.databinding.ComponentSelectPackagesBinding
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleStartShortcutActionConfigViewModel

class SelectStartShortcutDialog(
    registerForActivityResultShortcut: ActivityResultLauncher<Intent>,
    context: Context
) :
    MaterialAlertDialogBuilder(context) {
    val shortcutAdapter = SelectStartShortcutAdapter(registerForActivityResultShortcut)

    init {
        val binding = DataBindingUtil.inflate<ComponentSelectPackagesBinding>(
            LayoutInflater.from(context), R.layout.component_select_packages, null, false
        )
        loadShortcut()
        binding.loading.visibility = View.GONE
        binding.searchContainer.visibility = View.GONE
        binding.recyclerView.apply {
            layoutManager = WrapContentLinearLayoutManager(context)
            adapter = shortcutAdapter
        }
        setTitle(R.string.select_shortcut)
        setView(binding.root)
    }

    /**
     * 加载快捷方式。
     */
    private fun loadShortcut() {
        shortcutAdapter.shortcuts.clear()
        for (activity in context.packageManager.queryIntentActivities(Intent().apply {
            action = Intent.ACTION_CREATE_SHORTCUT
        }, 0)) {
            val activityInfo = activity.activityInfo
            shortcutAdapter.shortcuts.add(
                RuleStartShortcutActionConfigViewModel(
                    label = activityInfo.loadLabel(context.packageManager).toString(),
                    action = "",
                    categories = setOf(),
                    packageName = activityInfo.packageName,
                    activity = activityInfo.name,
                    data = "",
                    flags = listOf(Intent.FLAG_ACTIVITY_NEW_TASK),
                    type = "",
                    config = ""
                )
            )
        }
        shortcutAdapter.notifyItemChanged(0, shortcutAdapter.itemCount)
    }
}