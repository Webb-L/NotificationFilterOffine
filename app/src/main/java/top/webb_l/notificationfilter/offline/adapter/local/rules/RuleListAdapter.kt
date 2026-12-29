package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentManager
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleInfoData
import top.webb_l.notificationfilter.offline.databinding.ItemRuleListBinding
import top.webb_l.notificationfilter.offline.ui.fragment.RuleChildBottomSheetFragment

class RuleListAdapter(val fragment: FragmentManager) :
    PagingDataAdapter<RuleInfoData, RuleListAdapter.ViewHolder>(DIFF_CALLBACK) {
    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<RuleInfoData>() {
            override fun areItemsTheSame(
                oldItem: RuleInfoData,
                newItem: RuleInfoData
            ): Boolean = oldItem == newItem

            override fun areContentsTheSame(
                oldItem: RuleInfoData,
                newItem: RuleInfoData
            ): Boolean = oldItem.rule.uuid == newItem.rule.uuid
        }
    }

    class ViewHolder(val binding: ItemRuleListBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_rule_list, parent, false
            )
        )

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ruleInfo = getItem(position) ?: return
        holder.binding.viewModel = ruleInfo
        holder.binding.index.text = (position + 1).toString()
        holder.binding.root.setOnClickListener {
            val ruleBottomSheetFragment =
                RuleChildBottomSheetFragment(ruleInfo.rule.rUid)
            ruleBottomSheetFragment.show(fragment, "RuleChildBottomSheetFragment")
        }
    }
}