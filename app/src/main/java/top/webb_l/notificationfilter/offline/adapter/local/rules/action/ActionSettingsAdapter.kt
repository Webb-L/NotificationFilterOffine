package top.webb_l.notificationfilter.offline.adapter.local.rules.action

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.children
import androidx.core.view.forEachIndexed
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemActionSettingsBinding
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.ActionSettingsViewModel

class ActionSettingsAdapter(val actionSettings: MutableList<ActionSettingsViewModel> = mutableListOf()) :
    RecyclerView.Adapter<ActionSettingsAdapter.ViewHolder>() {

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val binding = holder.binding
        val actionSettingsViewModel = actionSettings[position]
        binding.vm = actionSettingsViewModel
        binding.actionName.setChipIconResource(actionSettingsViewModel.actionIcon)

        // 根据执行次数修改。执行失败次数。
        binding.runCount.addOnChangeListener { _, value, _ ->
            if (binding.runCountFail.value < value - 1) {
                binding.runCountFail.valueTo = value - 1
            } else {
                binding.runCountFail.valueTo = value - 1
                binding.runCountFail.value--
            }
        }

        // 快速选择执行日期。
        val times = actionSettingsViewModel.runDateRanges.split(", ")
        if (times.size == 7 && times.containsAll(listOf("0", "1", "2", "3", "4", "5", "6")))
            binding.execDate.check(R.id.allDate)
        if (times.size == 5 && times.containsAll(listOf("0", "1", "2", "3", "4")))
            binding.execDate.check(R.id.mondayToFridayDate)
        if (times.size == 2 && times.containsAll(listOf("5", "6")))
            binding.execDate.check(R.id.saturdayAndSundayDate)

        binding.execDate.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            for (child in binding.execDateContainer.children) {
                val chip = child as Chip
                chip.isChecked = false
            }
            val childs = binding.execDateContainer.children.toList()
            when (checkedIds[0]) {
                R.id.allDate -> {
                    for (child in binding.execDateContainer.children) {
                        val chip = child as Chip
                        chip.isChecked = true
                    }
                }
                R.id.mondayToFridayDate -> {
                    for (child in childs.subList(0, 5)) {
                        val chip = child as Chip
                        chip.isChecked = true
                    }
                }
                R.id.saturdayAndSundayDate -> {
                    for (child in childs.subList(5, 7)) {
                        val chip = child as Chip
                        chip.isChecked = true
                    }
                }
            }
        }
        // 执行日期
        binding.execDateContainer.apply {
            removeAllViews()
            resources.getStringArray(R.array.exec_date).forEachIndexed { index, title ->
                addView(Chip(context).apply {
                    isClickable = true
                    isCheckable = true
                    isEnabled = actionSettingsViewModel.isEnabled
                    isChecked = if (times.isEmpty()) true else times.contains(index.toString())
                    text = title
                })
            }
            // 根据选择的执行日期修改ViewModel的值。
            setOnCheckedStateChangeListener { group, _ ->
                val temp = mutableListOf<Int>()
                group.forEachIndexed { index, view ->
                    val chip = view as Chip
                    if (chip.isChecked) temp.add(index)
                }
                val tempString = temp.toString()
                actionSettingsViewModel.runDateRanges =
                    tempString.substring(1, tempString.length - 1)
            }
        }

        binding.runTimeRanges.addTextChangedListener {
            val temp = mutableListOf<String>()
            if (it.toString().isNotEmpty()) {
                val regex =
                    Regex("(20|21|22|23|[0-1]\\d):([0-5]\\d)-(20|21|22|23|[0-1]\\d):([0-5]\\d)")
                for (matchResult in regex.findAll(it.toString())) {
                    temp.add(matchResult.value)
                }
                if (temp.isEmpty()) return@addTextChangedListener
            }
            val tempString = temp.toString()
            actionSettingsViewModel.runTimeRanges =
                tempString.substring(1, tempString.length - 1)
            // 显示正确的时间。
            binding.runTimeRangeContainer.apply {
                removeAllViews()
                for (title in temp) {
                    addView(Chip(context).apply {
                        text = title
                        isEnabled = actionSettingsViewModel.isEnabled
                    })
                }
            }
        }
    }

    class ViewHolder(val binding: ItemActionSettingsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            ItemActionSettingsBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    override fun getItemCount(): Int = actionSettings.size
}