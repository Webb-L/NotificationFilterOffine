package top.webb_l.notificationfilter.offline.ui.component

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.databinding.DataBindingUtil
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.component.SelectPackageGroupsAdapter
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.databinding.ComponentSelectPackagesBinding
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageGroupEditActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleEditActivity

class SelectPackageGroupDialog(context: Context) :
    MaterialAlertDialogBuilder(context) {
    private val mainScope = MainScope()
    val selectPackageGroups = mutableSetOf<PackageGroupModel>()
    private val packageGroups = mutableListOf<PackageGroupModel>()
    private var selectPackageGroupsAdapter: SelectPackageGroupsAdapter? = null

    init {
        selectPackageGroupsAdapter =
            SelectPackageGroupsAdapter(packageGroups, selectPackageGroups, false)
        val binding = DataBindingUtil.inflate<ComponentSelectPackagesBinding>(
            LayoutInflater.from(context), R.layout.component_select_packages, null, false
        )
        mainScope.launch {
            packageGroups.addAll(packageDataBaseDao.packageGroupDao.queryPackageGroupsByName("%"))
            selectPackageGroupsAdapter!!.notifyItemChanged(
                0,
                selectPackageGroupsAdapter!!.itemCount
            )
            binding.loading.visibility = View.GONE
            cancel()
        }
        binding.searchContainer.hint = context.getString(R.string.package_group_name)
        binding.search.addTextChangedListener {
            binding.loading.visibility = View.VISIBLE
            packageGroups.clear()
            val text = it.toString()
            mainScope.launch {
                packageGroups.addAll(packageDataBaseDao.packageGroupDao.queryPackageGroupsByName("%${text}%"))
                selectPackageGroupsAdapter!!.notifyItemChanged(0, packageGroups.size)
                binding.loading.visibility = View.GONE
                cancel()
            }
        }
        binding.recyclerView.apply {
            layoutManager = WrapContentLinearLayoutManager(context)
            adapter = selectPackageGroupsAdapter
        }


        setTitle(R.string.select_package_group)
        setView(binding.root)
        setNegativeButton(android.R.string.cancel) { _, _ -> }
        // 创建应用组。
        setNeutralButton(R.string.create_package_group) { dialog, _ ->
            SelectPackagesDialog(context).apply {
                setPositiveButton(android.R.string.ok) { _, _ ->
                    if (selectPackage.isEmpty()) {
                        Toast.makeText(
                            context, context.getString(R.string.tips_please_select_application),
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }
                    if (getSelectPackageIds().size < 2) {
                        Toast.makeText(
                            context, context.getString(R.string.tips_choose_one_more_app),
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }
                    context.startActivity(
                        Intent(
                            context,
                            PackageGroupEditActivity::class.java
                        ).apply {
                            putExtra("packageIds", getSelectPackageIds())
                        })
                }
                show()
            }
            dialog.dismiss()
        }
    }


    /**
     * 获取选中应用的Id。
     * @return List<Int>
     */
    fun getSelectPackageGroupIds(): LongArray {
        val mutableSetOf = mutableSetOf<Long>()
        for (packageModule in selectPackageGroups) {
            mutableSetOf.add(packageModule.id)
        }
        return mutableSetOf.toLongArray()
    }

    /**
     * 跳转到规则创建页面。
     */
    fun toCreateRule(packageGroupId: List<Long> = listOf()) {
        val intent = Intent(context, RuleEditActivity::class.java).apply {
            putExtra("type", 0)
            putExtra(
                "packageGroupIds",
                if (packageGroupId.isEmpty()) getSelectPackageGroupIds() else packageGroupId.toLongArray()
            )
        }
        context.startActivity(intent)
    }
}