package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.databinding.ItemClearDataBinding
import top.webb_l.notificationfilter.offline.model.rules.RuleModel

class ClearRuleDataAdapter(
    private val clearData: MutableList<RuleModel>,
    val isChecked: MutableList<Boolean>
) :
    RecyclerView.Adapter<ClearRuleDataAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemClearDataBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemClearDataBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ruleModel = clearData[position]
        val context = holder.itemView.context
        val binding = holder.binding
        binding.logo.visibility = View.GONE
        binding.textView.text = ruleModel.ruleName

        binding.checkBox.let {
            it.isChecked = isChecked[position]
            it.setOnClickListener {
                isChecked[position] = !isChecked[position]
            }
        }

    }

    override fun getItemCount(): Int = clearData.size
}