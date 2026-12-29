package top.webb_l.notificationfilter.offline.adapter.component

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemSelectPackageGroupsBinding
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils

class SelectPackageGroupsAdapter(
    val packageGroups: List<PackageGroupModel>,
    val selectPackage: MutableSet<PackageGroupModel>,
    var singleStatus: Boolean
) : RecyclerView.Adapter<SelectPackageGroupsAdapter.ViewHolder>() {
    private val mainScope = MainScope()

    class ViewHolder(val binding: ItemSelectPackageGroupsBinding) :
        RecyclerView.ViewHolder(binding.root)

    var lastPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_select_package_groups,
                parent,
                false
            )
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val packageGroup = packageGroups[position]
        val binding = holder.binding
        binding.packageGroup = packageGroup

        val imageGroup = listOf(
            binding.packageGroup0,
            binding.packageGroup1,
            binding.packageGroup2,
            binding.packageGroup3,
        )
        repeat(4) {
            imageGroup[it].visibility = View.GONE
        }
        mainScope.launch {
            val packagesDataBase =
                packageDataBaseDao.packageDao.queryListByIds(packageGroup.getPackageIds())
            val packages =
                packagesDataBase.subList(
                    0,
                    if (packagesDataBase.size >= 4) 4 else packagesDataBase.size
                )
            repeat(packages.size) {
                imageGroup[it].visibility = View.VISIBLE
                imageGroup[it].setImageDrawable(
                    ApplicationUtils(
                        context,
                        packages[it].packageName
                    ).getLogo()
                )
            }
            cancel()
        }


        binding.selectApp.apply {
            visibility = if (singleStatus) View.GONE else View.VISIBLE
            isChecked = selectPackage.contains(packageGroup)
            setOnClickListener {
                if (selectPackage.contains(packageGroup)) {
                    selectPackage.remove(packageGroup)
                } else {
                    selectPackage.add(packageGroup)
                }
                isChecked = selectPackage.contains(packageGroup)
            }
        }

        binding.radioButton.apply {
            visibility = if (!singleStatus) View.GONE else View.VISIBLE
            isChecked = selectPackage.contains(packageGroup)
            setOnClickListener {
                notifyItemChanged(lastPosition)
                selectPackage.clear()
                if (selectPackage.contains(packageGroup)) {
                    selectPackage.remove(packageGroup)
                } else {
                    selectPackage.add(packageGroup)
                }
                isChecked = selectPackage.contains(packageGroup)
                lastPosition = position
            }
        }
    }

    override fun getItemCount(): Int = packageGroups.size
}