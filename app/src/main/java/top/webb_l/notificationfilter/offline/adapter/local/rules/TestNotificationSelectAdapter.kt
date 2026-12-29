package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemTestRuleNotificationBinding
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.TestRuleNotificationViewModel

class TestNotificationSelectAdapter :
    PagingDataAdapter<TestRuleNotificationViewModel, TestNotificationSelectAdapter.ViewHolder>(
        DIFF_CALLBACK
    ) {
    lateinit var bottomSheet: BottomSheetDialog
    var selectNotification: TestRuleNotificationViewModel? = null

    companion object {
        private val DIFF_CALLBACK = object :
            DiffUtil.ItemCallback<TestRuleNotificationViewModel>() {
            override fun areItemsTheSame(
                oldConcert: TestRuleNotificationViewModel,
                newConcert: TestRuleNotificationViewModel
            ) = oldConcert == newConcert

            override fun areContentsTheSame(
                oldConcert: TestRuleNotificationViewModel,
                newConcert: TestRuleNotificationViewModel
            ) = oldConcert.title.value == newConcert.title.value
        }
    }


    class ViewHolder(val binding: ItemTestRuleNotificationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val vm = getItem(position)
        holder.binding.vm = vm
        holder.binding.logo.setImageDrawable(
            ApplicationUtils(
                holder.itemView.context,
                vm?.packageName?.value!!
            ).getLogo()
        )
        holder.binding.root.setOnClickListener {
            selectNotification = vm
            bottomSheet.dismiss()
        }
        holder.binding.chipGroup.removeAllViews()
        vm.buttonGroup.value.forEach { content ->
            if (content.isNotEmpty()) {
                holder.binding.chipGroup.addView(Chip(holder.itemView.context).apply {
                    text = content.trim()
                })
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_test_rule_notification,
                parent,
                false
            )
        )

}