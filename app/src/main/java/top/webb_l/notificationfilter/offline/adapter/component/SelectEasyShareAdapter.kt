package top.webb_l.notificationfilter.offline.adapter.component

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemSelectPackagesBinding
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils

class SelectEasyShareAdapter : RecyclerView.Adapter<SelectEasyShareAdapter.ViewHolder>() {
    val easyShares: MutableList<PackageModel> = mutableListOf()
    val selectEasyShare: MutableSet<String> = mutableSetOf()
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val packageModel = easyShares[position]
        val binding = holder.binding
        binding.icon.setImageDrawable(
            ApplicationUtils(
                context,
                packageModel.channels
            ).getLogo()
        )
        packageModel.name = packageModel.name + if (packageModel.uid != 0)
            "(${MyApplication.myContext.getString(R.string.double_open)})"
        else
            ""
        binding.vm = packageModel
        binding.selectApp.apply {
            val activity = packageModel.packageName
            isChecked = selectEasyShare.contains(activity)
            setOnClickListener {
                if (selectEasyShare.contains(activity)) {
                    selectEasyShare.remove(activity)
                } else {
                    selectEasyShare.add(activity)
                }
                isChecked = selectEasyShare.contains(activity)
            }
        }

        binding.radioButton.visibility = View.GONE
    }

    class ViewHolder(val binding: ItemSelectPackagesBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_select_packages,
                parent,
                false
            )
        )

    override fun getItemCount(): Int = easyShares.size
}