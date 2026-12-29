package top.webb_l.notificationfilter.offline.adapter.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemComponentSelectPackagesBinding
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleOpenAppActionConfigViewModel

class SelectOpenAppAdapter : RecyclerView.Adapter<SelectOpenAppAdapter.ViewHolder>() {
    val openPagesHide: MutableList<RuleOpenAppActionConfigViewModel> = mutableListOf()
    val openPages: MutableList<RuleOpenAppActionConfigViewModel> = mutableListOf()
    val selectOpenApps: MutableSet<RuleOpenAppActionConfigViewModel> = mutableSetOf()
    var dialog: AlertDialog? = null

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val viewModel = openPages[position]
        val binding = holder.binding
        binding.icon.setImageDrawable(
            ApplicationUtils(
                context,
                viewModel.packageName
            ).getLogo()
        )
        binding.vm = viewModel
        binding.root.setOnClickListener {
            selectOpenApps.clear()
            selectOpenApps.add(viewModel)
            dialog?.dismiss()
        }
    }

    class ViewHolder(val binding: ItemComponentSelectPackagesBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_component_select_packages,
                parent,
                false
            )
        )

    override fun getItemCount(): Int = openPages.size
}