package top.webb_l.notificationfilter.offline.ui.component

import android.content.Context
import android.content.pm.PackageManager
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.addTextChangedListener
import androidx.databinding.DataBindingUtil
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.component.SelectOpenAppAdapter
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.databinding.ComponentSelectPackagesBinding
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleOpenAppActionConfigViewModel
import kotlin.concurrent.thread

class SelectOpenAppDialog(context: Context) :
    MaterialAlertDialogBuilder(context) {
    private val openAppAdapter = SelectOpenAppAdapter()
    private val mainScope = MainScope()
    private val binding: ComponentSelectPackagesBinding by lazy {
        DataBindingUtil.inflate(
            LayoutInflater.from(context), R.layout.component_select_packages, null, false
        )
    }

    init {
        binding.searchContainer.editText?.addTextChangedListener {
            val text = it.toString()
            openAppAdapter.openPages.clear()
            if (text.isEmpty()) {
                openAppAdapter.openPages.addAll(openAppAdapter.openPagesHide)
            } else {
                openAppAdapter.openPages.addAll(openAppAdapter.openPagesHide.filter { viewModel ->
                    viewModel.label.contains(text) ||
                            viewModel.packageName.contains(text)
                })
            }
            openAppAdapter.notifyItemRangeChanged(0, openAppAdapter.openPagesHide.size)
        }
        binding.recyclerView.apply {
            layoutManager = WrapContentLinearLayoutManager(context)
            adapter = openAppAdapter
        }
        setTitle(R.string.select_open_page)
        setView(binding.root)
        setCancelable(true)
    }

    /**
     * 获取选择的打开的页面。
     * @return List<RuleOpenAppActionConfigViewModel>
     */
    fun getSelectOpenApps(): List<RuleOpenAppActionConfigViewModel> =
        openAppAdapter.selectOpenApps.toList()

    /**
     * 设置选中的打开的页面。
     * @param list List<RuleOpenAppActionConfigViewModel>
     */
    fun setSelected(list: List<RuleOpenAppActionConfigViewModel>) {
        mainScope.launch {
            val loadData = MutableStateFlow(false)
            openAppAdapter.openPagesHide.clear()
            thread {
                for (installedApplication in context.packageManager.getInstalledApplications(0)) {
                    val activities =
                        context.packageManager.getPackageInfo(
                            installedApplication.packageName,
                            PackageManager.GET_ACTIVITIES
                        ).activities
                    if (!activities.isNullOrEmpty()) {
                        for (activity in activities) {
                            if (activity.exported) {
                                openAppAdapter.openPagesHide.add(
                                    RuleOpenAppActionConfigViewModel(
                                        label = activity.loadLabel(context.packageManager)
                                            .toString(),
                                        packageName = activity.packageName,
                                        activity = activity.name,
                                        config = ""
                                    )
                                )
                            }
                        }
                    }
                }
                openAppAdapter.apply {
                    selectOpenApps.addAll(list)
                    val temp = mutableSetOf<RuleOpenAppActionConfigViewModel>()
                    temp.addAll(list)
                    temp.addAll(openPagesHide)
                    openPages.clear()
                    openPages.addAll(temp)
                    temp.clear()
                }
                loadData.value = true
            }
            loadData.collectLatest {
                if (it) {
                    binding.loading.visibility = View.GONE
                    openAppAdapter.notifyItemChanged(0, openAppAdapter.itemCount)
                }
            }
            cancel()
        }
    }

    fun setDialog(dialog: AlertDialog?) {
        openAppAdapter.dialog = dialog
    }
}