package top.webb_l.notificationfilter.offline.adapter.local.rules.action.config

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemRuleOpenAppActionConfigBinding
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleOpenAppActionConfigViewModel

class RuleOpenAppsActionConfigAdapter :
    RecyclerView.Adapter<RuleOpenAppsActionConfigAdapter.ViewHolder>() {
    val openPages: MutableList<RuleOpenAppActionConfigViewModel> = mutableListOf()

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val vm = openPages[position]
        val context = holder.itemView.context
        val binding = holder.binding
        binding.vm = vm
        binding.icon.setImageDrawable(
            ApplicationUtils(
                context,
                vm.packageName
            ).getLogo()
        )

        binding.data.editText?.addTextChangedListener {
            vm.data = it.toString()
        }

        (binding.action.editText as MaterialAutoCompleteTextView).apply {
            setSimpleItems(R.array.activity_actions_keys)
            setText(vm.action, false)
            setOnItemClickListener { _, _, position, _ ->
                vm.action = resources.getStringArray(R.array.activity_actions_keys)[position]
                binding.action.helperText =
                    resources.getStringArray(R.array.activity_actions_values)[position]
            }
        }

    }

    override fun getItemCount(): Int = openPages.size

    class ViewHolder(val binding: ItemRuleOpenAppActionConfigBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            ItemRuleOpenAppActionConfigBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
}