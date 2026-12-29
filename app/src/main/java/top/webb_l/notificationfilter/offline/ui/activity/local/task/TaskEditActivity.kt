package top.webb_l.notificationfilter.offline.ui.activity.local.task

import android.os.Bundle
import androidx.core.view.children
import androidx.core.view.forEachIndexed
import androidx.core.widget.addTextChangedListener
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.taskDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleSimpleInfo
import top.webb_l.notificationfilter.offline.databinding.ActivityTaskEditBinding
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity
import top.webb_l.notificationfilter.offline.viewmodel.local.tasks.TaskViewModel

class TaskEditActivity : BaseActivity() {
    private val binding: ActivityTaskEditBinding by lazy {
        DataBindingUtil.setContentView(this, R.layout.activity_task_edit)
    }

    private val taskViewModel = TaskViewModel()
    private val rules = mutableListOf<RuleSimpleInfo.RuleSimple>()

    init {
        super.isShowPageClose = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.topAppBar.setNavigationOnClickListener { finish() }
        binding.task = taskViewModel
        binding.lifecycleOwner = this

        (binding.type.editText as MaterialAutoCompleteTextView).apply {
            setSimpleItems(R.array.task_type)
            setOnItemClickListener { _, _, position, _ ->
                taskViewModel.type = position
                taskViewModel.updateRuleState.value++
                binding.runCount.isEnabled = position == 0
                binding.delay.isEnabled = position == 0
                binding.selectRule.isEnabled = position == 0
                (binding.operate.editText as MaterialAutoCompleteTextView)
                    .setSimpleItems(
                        when (position) {
                            0 -> R.array.task_operate_rule
                            else -> R.array.task_operate_rule_broadcast_mode
                        }
                    )
            }
        }

        (binding.operate.editText as MaterialAutoCompleteTextView).apply {
            setSimpleItems(R.array.task_operate_rule)
            setOnItemClickListener { _, _, position, _ ->
                taskViewModel.operate = position
                taskViewModel.updateRuleState.value++
                if (taskViewModel.type == 0) {
                    binding.runCount.isEnabled = position == 1
                }
            }
        }

        binding.runTimeRanges.addTextChangedListener {
            val temp = mutableSetOf<String>()
            if (it.toString().isNotEmpty()) {
                val regex =
                    Regex("(20|21|22|23|[0-1]\\d):([0-5]\\d)-(20|21|22|23|[0-1]\\d):([0-5]\\d)")
                for (matchResult in regex.findAll(it.toString())) {
                    temp.add(matchResult.value)
                }
                if (temp.isEmpty()) return@addTextChangedListener
            }
            val tempString = temp.toString()
            taskViewModel.runTimeRanges =
                tempString.substring(1, tempString.length - 1)
            // 显示正确的时间。
            binding.runTimeRangeContainer.apply {
                removeAllViews()
                for (title in temp) {
                    addView(Chip(context).apply {
                        text = title
                    })
                }
            }
        }

        binding.saveRule.setOnClickListener {
            if (checkEmpty()) return@setOnClickListener
            lifecycleScope.launch {
                if (taskViewModel.id > 0) {
                    taskDataBaseDao.taskDao.update(taskViewModel.toModel())
                } else {
                    taskDataBaseDao.taskDao.insert(taskViewModel.toModel())
                }
                Snackbar.make(binding.root, R.string.save_success, Snackbar.LENGTH_SHORT)
                    .setAnchorView(it)
                    .show()
                super.isShowPageClose = false
                cancel()
            }
        }

        lifecycleScope.launch {
            val id = intent.getLongExtra("id", 0)
            if (id != 0L) {
                taskViewModel.bind(taskDataBaseDao.taskDao.queryTaskById(id))

                val operations = resources.getStringArray(R.array.task_operate_rule)
                val label = operations.getOrNull(taskViewModel.operate)
                if (label == null) taskViewModel.operate = -1
                (binding.operate.editText as MaterialAutoCompleteTextView).setText(label.orEmpty(), false)

                binding.runCount.isEnabled = taskViewModel.operate == 0

                binding.runTimeRanges.setText(taskViewModel.runTimeRanges)
                taskViewModel.updateRuleState.value++
            }

            // 快速选择执行日期。
            val times =
                if (taskViewModel.runDateRanges.isNotEmpty())
                    taskViewModel.runDateRanges.split(", ")
                else
                    listOf()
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
                        isChecked =
                            if (times.isEmpty()) true else times.contains(index.toString())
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
                    taskViewModel.runDateRanges =
                        tempString.substring(1, tempString.length - 1)
                }
            }


            (binding.selectRule.editText as MaterialAutoCompleteTextView).apply {
                rules.apply {
                    clear()
                    addAll(ruleDataBaseDao.ruleDao.querySimples())
                }

                setSimpleItems(rules.map { it.name }.toTypedArray())

                setOnItemClickListener { _, _, position, l ->
                    taskViewModel.rUId = rules[position].rUid
                }

                if (taskViewModel.rUId.isNotEmpty()) {
                    for (rule in rules) {
                        if (rule.rUid == taskViewModel.rUId) {
                            (binding.selectRule.editText as MaterialAutoCompleteTextView).setText(
                                rule.name, false
                            )
                        }
                    }
                }
            }

        }
    }

    /**
     * 检测是否为空。
     * @return Boolean
     */
    private fun checkEmpty(): Boolean {
        var status = false
        if (taskViewModel.name.value.trim().isEmpty()) {
            binding.name.apply {
                isErrorEnabled = true
                error = getString(R.string.not_null)
            }
            status = true
        } else {
            binding.name.isErrorEnabled = false
        }
        if (taskViewModel.operate == -1) {
            binding.operate.apply {
                isErrorEnabled = true
                error = getString(R.string.not_null)
            }
            status = true
        } else {
            binding.operate.isErrorEnabled = false
        }

        if (taskViewModel.type == 0) {
            if (taskViewModel.rUId.isEmpty()) {
                binding.selectRule.apply {
                    isErrorEnabled = true
                    error = getString(R.string.not_null)
                }
                status = true
            } else {
                binding.selectRule.isErrorEnabled = false
            }
        }
        return status
    }
}