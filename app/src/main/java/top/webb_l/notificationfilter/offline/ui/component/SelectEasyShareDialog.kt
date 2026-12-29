package top.webb_l.notificationfilter.offline.ui.component

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.component.SelectEasyShareAdapter
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.databinding.ComponentSelectPackagesBinding
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleEasyShareActionConfigViewModel

class SelectEasyShareDialog(context: Context) :
    MaterialAlertDialogBuilder(context) {
    private val easyShareAdapter = SelectEasyShareAdapter()
    private val binding: ComponentSelectPackagesBinding by lazy {
        DataBindingUtil.inflate(
            LayoutInflater.from(context), R.layout.component_select_packages, null, false
        )
    }

    init {
        binding.searchContainer.visibility = View.GONE
        loadEasyShares(context)
        binding.recyclerView.apply {
            layoutManager = WrapContentLinearLayoutManager(context)
            adapter = easyShareAdapter
        }
        setTitle(R.string.select_share)
        setView(binding.root)
        setNegativeButton(android.R.string.cancel) { _, _ -> }
    }

    /**
     * 加载数据
     * @param context Context
     */
    private fun loadEasyShares(context: Context) {
        easyShareAdapter.easyShares.clear()
        easyShareAdapter.selectEasyShare.clear()
        for (activity in context.packageManager.queryIntentActivities(
            Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/*"
            }, 0
        )) {
            val activityInfo = activity.activityInfo
            easyShareAdapter.easyShares.add(
                PackageModel(
                    name = activityInfo.loadLabel(context.packageManager).toString(),
                    packageName = activityInfo.name,
                    channels = activityInfo.packageName,
                    uid = 0,
                )
            )
        }
        easyShareAdapter.notifyItemChanged(0, easyShareAdapter.itemCount)
        binding.loading.visibility = View.GONE
    }

    /**
     * 获取选择的打开的页面。
     * @return List<PackageModel>
     */
    fun getSelected() = mutableListOf<PackageModel>().apply {
        for (easyShare in easyShareAdapter.easyShares) {
            if (easyShareAdapter.selectEasyShare.contains(easyShare.packageName)) {
                add(easyShare)
            }
        }
    }

    /**
     * 设置选中的打开的页面。
     * @param list List<RuleOpenAppActionConfigViewModel>
     */
    fun setSelected(list: List<RuleEasyShareActionConfigViewModel>) {
        easyShareAdapter.selectEasyShare.clear()
        for (model in list) {
            easyShareAdapter.selectEasyShare.add(model.activity)
        }
        val temp = mutableSetOf<PackageModel>()
        temp.addAll(getSelected())
        temp.addAll(easyShareAdapter.easyShares)
        easyShareAdapter.easyShares.apply {
            clear()
            addAll(temp)
        }
        easyShareAdapter.notifyItemChanged(0, easyShareAdapter.itemCount)
    }
}