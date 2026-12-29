package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemTestRuleNotificationBinding
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.TestRuleNotificationViewModel

class TestRuleNotificationAdapter :
    RecyclerView.Adapter<TestRuleNotificationAdapter.ViewHolder>() {
    var isOpen = true
    var data: MutableList<TestRuleNotificationViewModel> = mutableListOf()

    class ViewHolder(val binding: ItemTestRuleNotificationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder = ViewHolder(
        DataBindingUtil.inflate(
            LayoutInflater.from(parent.context),
            R.layout.item_test_rule_notification,
            parent, false
        )
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        try {
            val vm = data[position]
            holder.binding.vm = vm
            holder.binding.logo.setImageDrawable(
                ApplicationUtils(
                    holder.itemView.context,
                    vm.packageName.value
                ).getLogo()
            )
            /**
             * 初始化通知按钮
             */
            holder.binding.chipGroup.removeAllViews()
            vm.buttonGroup.value.forEachIndexed { index, button ->
                if (!TextUtils.isEmpty(button.trim())) {
                    holder.binding.chipGroup.apply {
                        addView(Chip(holder.itemView.context).apply {
                            id = index
                            isCheckable = false
                            text = button.trim()
                            isClickable = false
                        })
                    }
                }
            }
        }catch(e:Exception){
            Log.e("TAG", "onBindViewHolder: $e", )
        }
    }

    override fun getItemCount(): Int = data.size

}