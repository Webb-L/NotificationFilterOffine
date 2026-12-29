package top.webb_l.notificationfilter.offline.adapter.component

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleSimpleInfo

class SelectRuleAdapter : RecyclerView.Adapter<SelectRuleAdapter.ViewHolder>() {
    val rules = mutableListOf<RuleSimpleInfo.RuleSimple>()
    val selectRuIds = mutableSetOf<String>()

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val rule = rules[position]
        val rUid = rule.rUid
        holder.checkbox.apply {
            isChecked = selectRuIds.contains(rUid)
            text = rule.name
            setOnClickListener {
                if (selectRuIds.contains(rUid)) {
                    selectRuIds.remove(rUid)
                } else {
                    selectRuIds.add(rUid)
                }
            }
        }
    }

    class ViewHolder(val checkbox: CheckBox) : RecyclerView.ViewHolder(checkbox)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.support_simple_checkbox_dropdown_item, parent, false) as CheckBox
        )

    override fun getItemCount(): Int = rules.size

}