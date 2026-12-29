package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.databinding.ItemRuleBinding
import top.webb_l.notificationfilter.offline.ui.fragment.RuleChildBottomSheetFragment
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleViewModel

class RuleAdapter(private val rules: List<RuleViewModel>, private val fragment: FragmentManager?) :
    RecyclerView.Adapter<RuleAdapter.ViewHolder>() {
    @SuppressLint("SetTextI16n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val binding = holder.binding
        val item = rules[position]
        binding.rule = item

        fragment?.let { fragmentManager ->
            holder.binding.root.setOnClickListener {
                RuleChildBottomSheetFragment(item.info.simple.rUid)
                    .show(fragmentManager, "RuleChildBottomSheetFragment")
            }
        }

        val ruleEvent = mutableListOf<Short>()
        item.info.actions.forEach { ruleEvent.add(it) }
        holder.binding.event.removeAllViews()
        if (ruleEvent.isNotEmpty() && !ruleEvent.contains(RuleEventData.NONE)) {
            ruleEvent.forEachIndexed { index, event ->
                // 如果事件大于6就结束显示事件。
                if (index == 6) {
                    ImageView(holder.itemView.context).apply {
                        setImageResource(R.drawable.ic_baseline_more_horiz)
                        holder.binding.event.addView(this)
                    }
                    return@forEachIndexed
                }

                if (index <= 6) {
                    if (event != RuleEventData.NONE) {
                        ImageView(holder.itemView.context).apply {
                            setImageResource(
                                RuleEventData.eventIcon[RuleEventData.eventList.indexOf(
                                    event
                                )]
                            )
                            holder.binding.event.addView(this)
                        }
                    } else {
                        ImageView(holder.itemView.context).apply {
                            setImageResource(R.drawable.ic_baseline_error_outline)
                            holder.binding.event.addView(this)
                        }
                    }
                }
            }
        } else {
            ImageView(holder.itemView.context).apply {
                setImageResource(R.drawable.ic_baseline_error_outline)
                holder.binding.event.addView(this)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder = ViewHolder(
        DataBindingUtil.inflate(
            LayoutInflater.from(parent.context),
            R.layout.item_rule,
            parent,
            false
        )
    )

    override fun getItemCount() = rules.size
    class ViewHolder(val binding: ItemRuleBinding) : RecyclerView.ViewHolder(binding.root)
}