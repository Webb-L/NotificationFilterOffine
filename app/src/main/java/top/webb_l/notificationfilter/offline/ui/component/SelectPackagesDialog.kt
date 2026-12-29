package top.webb_l.notificationfilter.offline.ui.component

import android.annotation.SuppressLint
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import androidx.core.widget.addTextChangedListener
import androidx.databinding.DataBindingUtil
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.component.SelectPackagesAdapter
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.databinding.ComponentSelectPackagesBinding
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleEditActivity

@SuppressLint("NotifyDataSetChanged")
class SelectPackagesDialog(context: Context, singleStatus: Boolean = false) :
    MaterialAlertDialogBuilder(context) {
    private val mainScope = MainScope()
    val selectPackage = mutableSetOf<PackageModel>()
    private val packages = mutableListOf<PackageModel>()
    private var selectPackagesAdapter: SelectPackagesAdapter? = null
    private var packageType = listOf(0, 1)
    private var searchContent = "%"

    init {
        selectPackagesAdapter = SelectPackagesAdapter(packages, selectPackage, singleStatus)
        val binding = DataBindingUtil.inflate<ComponentSelectPackagesBinding>(
            LayoutInflater.from(context), R.layout.component_select_packages, null, false
        )
        mainScope.launch {
            packages.addAll(
                packageDataBaseDao.packageDao.queryListByName(
                    searchContent,
                    packageType
                )
            )
            selectPackagesAdapter!!.notifyItemChanged(0, selectPackagesAdapter!!.itemCount)
            binding.loading.visibility = View.GONE
            cancel()
        }
        binding.search.addTextChangedListener {
            binding.loading.visibility = View.VISIBLE
            packages.clear()
            val text = it.toString()
            searchContent = text
            mainScope.launch {
                packages.addAll(
                    packageDataBaseDao.packageDao.queryListByName(
                        "%${text}%",
                        packageType
                    )
                )
                selectPackagesAdapter!!.notifyDataSetChanged()
                binding.loading.visibility = View.GONE
                cancel()
            }
        }

        binding.packageType.visibility = View.VISIBLE
        binding.packageType.setOnCheckedStateChangeListener { _, checkedIds ->
            packageType = when (checkedIds[0]) {
                R.id.system -> listOf(1)
                R.id.ordinary -> listOf(0)
                else -> listOf(0, 1)
            }
            binding.loading.visibility = View.VISIBLE
            packages.clear()
            mainScope.launch {
                packages.addAll(
                    packageDataBaseDao.packageDao.queryListByName(
                        "%${searchContent}%",
                        packageType
                    )
                )
                selectPackagesAdapter!!.notifyDataSetChanged()
                binding.loading.visibility = View.GONE
                cancel()
            }
        }
        binding.recyclerView.apply {
            layoutManager = WrapContentLinearLayoutManager(context)
            adapter = selectPackagesAdapter
        }
        setTitle(R.string.select_apps)
        setView(binding.root)
        setNegativeButton(android.R.string.cancel) { _, _ -> }
        setNeutralButton(R.string.reverse_election) { _, _ -> }
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun show(): androidx.appcompat.app.AlertDialog {
        val dialog = create()
        dialog.show()
        dialog.getButton(DialogInterface.BUTTON_NEUTRAL).setOnClickListener {
            selectPackagesAdapter?.apply {
                val temp = selectPackage.toSet()
                selectPackage.clear()
                selectPackage.addAll(packages.subtract(temp))
                notifyDataSetChanged()
            }
            return@setOnClickListener
        }
        return dialog
    }

    /**
     * 获取选中应用的Id。
     * @return List<Int>
     */
    fun getSelectPackageIds(): IntArray {
        val mutableSetOf = mutableSetOf<Int>()
        for (packageModule in selectPackage) {
            mutableSetOf.add(packageModule.id)
        }
        return mutableSetOf.toIntArray()
    }


    /**
     * 跳转到规则创建页面。
     */
    fun toCreateRule() {
        val intent = Intent(context, RuleEditActivity::class.java).apply {
            putExtra("type", 0)
            putExtra("packageIds", getSelectPackageIds())
        }
        context.startActivity(intent)
    }
}