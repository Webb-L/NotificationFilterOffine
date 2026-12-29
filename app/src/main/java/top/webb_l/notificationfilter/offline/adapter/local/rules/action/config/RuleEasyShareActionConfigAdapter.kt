package top.webb_l.notificationfilter.offline.adapter.local.rules.action.config

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.databinding.ItemRuleEasyShareActionConfigBinding
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleEasyShareActionConfigViewModel

class RuleEasyShareActionConfigAdapter :
    RecyclerView.Adapter<RuleEasyShareActionConfigAdapter.ViewHolder>() {
    val easyShares: MutableList<RuleEasyShareActionConfigViewModel> = mutableListOf()

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val vm = easyShares[position]
        val context = holder.itemView.context
        val binding = holder.binding
        binding.vm = vm
        binding.icon.setImageDrawable(
            ApplicationUtils(
                context,
                vm.packageModel.packageName
            ).getLogo()
        )
    }

    override fun getItemCount(): Int = easyShares.size

    class ViewHolder(val binding: ItemRuleEasyShareActionConfigBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            ItemRuleEasyShareActionConfigBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
}