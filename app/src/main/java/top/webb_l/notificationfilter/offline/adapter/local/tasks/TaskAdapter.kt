package top.webb_l.notificationfilter.offline.adapter.local.tasks

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.taskDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemTaskBinding
import top.webb_l.notificationfilter.offline.model.tasks.TaskModel
import top.webb_l.notificationfilter.offline.ui.activity.local.task.TaskEditActivity

class TaskAdapter :
    PagingDataAdapter<TaskModel, TaskAdapter.ViewHolder>(DIFF_CALLBACK) {
    lateinit var floatingactionbutton: ExtendedFloatingActionButton
    private val mainScope = MainScope()

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<TaskModel>() {
            override fun areItemsTheSame(
                oldItem: TaskModel,
                newItem: TaskModel
            ) = oldItem == newItem

            override fun areContentsTheSame(
                oldItem: TaskModel,
                newItem: TaskModel
            ) = oldItem.id == newItem.id
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val task = getItem(position) ?: return
        val binding = holder.binding
        binding.task = task
        binding.root.setOnClickListener {
            it.context.startActivity(Intent(it.context, TaskEditActivity::class.java).apply {
                putExtra("id", task.id)
            })
        }
        binding.operate.text =
            context.resources.getStringArray(R.array.task_operate_rule).getOrNull(task.operate)
                ?: context.getString(R.string.unavailable_task_action)

        binding.delete.setOnClickListener {
            Snackbar.make(floatingactionbutton, R.string.delete_tip, Snackbar.LENGTH_SHORT)
                .setAction(android.R.string.ok) {
                    mainScope.launch {
                        taskDataBaseDao.taskDao.delete(task)
                        refresh()
                        cancel()
                    }
                }
                .setAnchorView(floatingactionbutton)
                .show()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context), R.layout.item_task, parent, false
            )
        )

    class ViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)
}
