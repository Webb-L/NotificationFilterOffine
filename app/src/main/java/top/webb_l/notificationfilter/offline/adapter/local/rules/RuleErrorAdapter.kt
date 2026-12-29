package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentManager
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemRuleErrorBinding
import top.webb_l.notificationfilter.offline.ui.fragment.RuleChildBottomSheetFragment
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.ItemRuleErrorViewModel

class RuleErrorAdapter :
    PagingDataAdapter<ItemRuleErrorViewModel, RuleErrorAdapter.ViewHolder>(DIFF_CALLBACK) {
    lateinit var fragment: FragmentManager

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ItemRuleErrorViewModel>() {
            override fun areItemsTheSame(
                oldItem: ItemRuleErrorViewModel,
                newItem: ItemRuleErrorViewModel
            ): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(
                oldItem: ItemRuleErrorViewModel,
                newItem: ItemRuleErrorViewModel
            ): Boolean {
                return oldItem.errorState == newItem.errorState
            }
        }
    }

    class ViewHolder(val binding: ItemRuleErrorBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("ResourceAsColor")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position) ?: return
        holder.binding.vm = item
        holder.binding.imageView.setImageResource(
            when (item.errorType.toInt()) {
                0 -> R.drawable.ic_baseline_error
                1 -> R.drawable.ic_baseline_warning
                else -> R.drawable.ic_baseline_info
            }
        )

        /**
         * 显示规则信息。
         */
        holder.binding.rule.setOnClickListener {
            MainScope().launch {
                try {
                    val ruleBottomSheetFragment =
                        RuleChildBottomSheetFragment(item.rule.rUid)
                    ruleBottomSheetFragment.show(
                        fragment,
                        "RuleChildBottomSheetFragment"
                    )
                } catch (_: NullPointerException) {
                }
                cancel()
            }
        }

        /**
         * 删除错误信息。
         */
        holder.binding.ignore.setOnClickListener {
            MainScope().launch {
                MyApplication.ruleDataBaseDao.ruleErrorDao.deleteId(item.id)
                refresh()
                MyApplication.ruleErrorCount.value--
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder = ViewHolder(
        DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.item_rule_error, parent, false
        )
    )
}