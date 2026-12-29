package top.webb_l.notificationfilter.offline.viewmodel.local.tasks

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import top.webb_l.notificationfilter.offline.model.tasks.TaskModel

data class TaskViewModel(
    var id: Long = 0,
    var type: Int = -1,
    var operate: Int = -1,
    var packageGroupId: Long = -1,
    var runDateRanges: String = "",
    var runTimeRanges: String = "",
    var rUId: String = "",
) : ViewModel() {
    val rUIds = mutableListOf<String>()
    var name = MutableStateFlow("")
    val delay = MutableStateFlow(0F)
    val runCount = MutableStateFlow(0F)
    val updateRuleState = MutableStateFlow(0)

    fun toModel(): TaskModel {
        return TaskModel(
            id = id,
            name = name.value,
            type = type,
            operate = operate,
            packageGroupId = packageGroupId,
            rUIds = rUId,
            delay = delay.value.toInt(),
            count = runCount.value.toInt(),
            runCount = runCount.value.toInt(),
            runDateRanges = runDateRanges,
            runTimeRanges = runTimeRanges,
        )
    }

    fun bind(task: TaskModel) {
        id = task.id
        name.value = task.name
        type = task.type
        operate = task.operate
        packageGroupId = task.packageGroupId
        rUId = task.rUIds
        delay.value = task.delay.toFloat()
        runCount.value = task.runCount.toFloat()
        runTimeRanges = task.runTimeRanges
        runDateRanges = task.runDateRanges
    }
}
