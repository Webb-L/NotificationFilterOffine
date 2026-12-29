package top.webb_l.notificationfilter.offline.adapter.component

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemSelectPackagesBinding
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageInfoActivity
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils

class SelectPackagesAdapter(
    val packages: List<PackageModel>,
    val selectPackage: MutableSet<PackageModel>,
    var singleStatus: Boolean
) : RecyclerView.Adapter<SelectPackagesAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemSelectPackagesBinding) : RecyclerView.ViewHolder(binding.root)

    var lastPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_select_packages,
                parent,
                false
            )
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val packageModel = packages[position]
        val binding = holder.binding
        binding.icon.apply {
            setImageDrawable(
                ApplicationUtils(
                    context,
                    packageModel.packageName
                ).getLogo()
            )
            setOnClickListener {
                context.startActivity(Intent(context, PackageInfoActivity::class.java).apply {
                    putExtra("id", packageModel.id)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                })
            }
        }

        packageModel.name = packageModel.name + if (packageModel.uid != 0)
            "(${MyApplication.myContext.getString(R.string.double_open)})"
        else
            ""

        binding.vm = packageModel
        binding.selectApp.apply {
            visibility = if (singleStatus) View.GONE else View.VISIBLE
            isChecked = selectPackage.contains(packageModel)
            setOnClickListener {
                if (selectPackage.contains(packageModel)) {
                    selectPackage.remove(packageModel)
                } else {
                    selectPackage.add(packageModel)
                }
                isChecked = selectPackage.contains(packageModel)
            }
        }

        binding.radioButton.apply {
            visibility = if (!singleStatus) View.GONE else View.VISIBLE
            isChecked = selectPackage.contains(packageModel)
            setOnClickListener {
                notifyItemChanged(lastPosition)
                selectPackage.clear()
                if (selectPackage.contains(packageModel)) {
                    selectPackage.remove(packageModel)
                } else {
                    selectPackage.add(packageModel)
                }
                isChecked = selectPackage.contains(packageModel)
                lastPosition = position
            }
        }
    }

    override fun getItemCount(): Int = packages.size
}