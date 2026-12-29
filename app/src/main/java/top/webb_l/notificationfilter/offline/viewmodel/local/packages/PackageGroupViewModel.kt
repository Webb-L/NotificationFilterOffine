package top.webb_l.notificationfilter.offline.viewmodel.local.packages

import android.annotation.SuppressLint
import android.util.Log
import android.view.View
import androidx.databinding.BindingAdapter
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.material.chip.ChipGroup
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.extensions.loadLocalPackages
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupWithPackageModel
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.ui.component.SelectPackagesDialog

class PackageGroupViewModel : ViewModel() {
    var id = 0L
    val description: MutableStateFlow<String> = MutableStateFlow("")
    var packageIds = listOf<Int>()
    val selectPackages = mutableSetOf<PackageModel>()
    val updateSelectPackage = MutableStateFlow(0)


    /**
     * 创建应用组。
     * @param packageIds Set<Int>
     */
    fun create(packageIds: Set<Int>) {
        this@PackageGroupViewModel.packageIds = packageIds.toList()
        viewModelScope.launch {
            val packages = packageDataBaseDao.packageDao.queryListByIds(packageIds.toList())
            selectPackages.addAll(packages)
            updateSelectPackage.value++
        }
    }

    /**
     * PackageGroupModel To PackageGroupViewModel
     * @param packageGroupId Long
     */
    fun bind(packageGroupId: Long) {
        id = packageGroupId
        viewModelScope.launch {
            val packageGroupModel =
                packageDataBaseDao.packageGroupDao.queryPackageGroupById(packageGroupId)
            description.value = packageGroupModel.description
            this@PackageGroupViewModel.packageIds = packageGroupModel.getPackageIds()
            if (packageIds.isNotEmpty()) {
                val packages = packageDataBaseDao.packageDao.queryListByIds(
                    packageIds
                )
                selectPackages.addAll(packages)
                updateSelectPackage.value++
            }
        }
    }

    /**
     * 添加应用。
     * @param view View
     */
    fun addPackage(view: View) {
        SelectPackagesDialog(view.context).apply {
            setPositiveButton(android.R.string.ok) { _, _ ->
                if (getSelectPackageIds().isEmpty()) return@setPositiveButton
                selectPackages.clear()
                selectPackages.addAll(selectPackage)
                updateSelectPackage.value++
            }
            viewModelScope.launch {
                selectPackage.clear()
                selectPackage.addAll(selectPackages)
                cancel()
                show()
            }
        }
    }

    /**
     * 保存应用组。
     * @param view View
     */
    fun savePackageGroup(view: View) {
        Log.e("TAG", "savePackageGroup: $packageIds")
        viewModelScope.launch {
            val packageGroupId: Long
            // 创建
            if (id == 0L && packageIds.isNotEmpty()) {
                packageGroupId = packageDataBaseDao.packageGroupDao.insert(
                    PackageGroupModel(
                        type = 0,
                        name = "",
                        description = description.value,
                        isAllPackage = false,
                        rUIDs = "",
                    )
                )
                for (packageId in packageIds) {
                    packageDataBaseDao.packageGroupWithPackageDao.insert(
                        PackageGroupWithPackageModel(
                            packageGroupId = packageGroupId,
                            packageId = packageId
                        )
                    )
                }
            } else {
                val packageGroupModel = packageDataBaseDao.packageGroupDao.queryPackageGroupById(id)
                packageGroupModel.description = description.value
                packageGroupId = packageGroupModel.id
                packageDataBaseDao.packageGroupDao.update(packageGroupModel)
                packageDataBaseDao.packageGroupWithPackageDao.deleteByPackageGroupId(packageGroupId)
            }
            if (packageGroupId >= 0L) {
                for (packageId in packageIds) {
                    packageDataBaseDao.packageGroupWithPackageDao.insert(
                        PackageGroupWithPackageModel(
                            packageGroupId = packageGroupId,
                            packageId = packageId
                        )
                    )
                }
            }
            Snackbar.make(view, R.string.save_success, Snackbar.LENGTH_SHORT).show()
        }
    }

    companion object {
        @SuppressLint("SetTextI18n")
        @BindingAdapter("packageIdsListener")
        @JvmStatic
        fun packageIdsListener(chipGroup: ChipGroup, packageGroupViewModel: PackageGroupViewModel) {
            packageGroupViewModel.viewModelScope.launch {
                packageGroupViewModel.updateSelectPackage.collect {
                    if (it > 0) {
                        val packageGroupNames = mutableSetOf<String>()
                        val tempIds = mutableSetOf<Int>()
                        chipGroup.removeAllViews()
                        chipGroup.loadLocalPackages(
                            packageGroupViewModel.selectPackages.toList(),
                            packageGroupViewModel.selectPackages.size
                        )
                        packageGroupViewModel.selectPackages.map { packageGroupModel ->
                            tempIds.add(packageGroupModel.id)
                            packageGroupNames.add(packageGroupModel.buildName())
                        }
                        packageGroupViewModel.packageIds = tempIds.toList()
                        val packageGroupNamesString = packageGroupNames.toString()
                        if (packageGroupViewModel.description.value.isEmpty()) {
                            packageGroupViewModel.description.value =
                                packageGroupNamesString.substring(
                                    1,
                                    packageGroupNamesString.length - 1
                                )
                        }
                    }
                }
            }
        }
    }
}
