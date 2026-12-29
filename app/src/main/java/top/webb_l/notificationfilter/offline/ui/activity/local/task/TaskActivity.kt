package top.webb_l.notificationfilter.offline.ui.activity.local.task

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.paging.Pager
import androidx.paging.PagingConfig
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.MyLoadStateAdapter
import top.webb_l.notificationfilter.offline.adapter.local.tasks.TaskAdapter
import top.webb_l.notificationfilter.offline.databinding.ActivityTaskBinding
import top.webb_l.notificationfilter.offline.paging.local.tasks.TaskPagingSource
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity

class TaskActivity : BaseActivity() {
    private val binding: ActivityTaskBinding by lazy {
        DataBindingUtil.setContentView(this, R.layout.activity_task)
    }
    private val taskAdapter = TaskAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.topAppBar.setNavigationOnClickListener { finish() }
        taskAdapter.floatingactionbutton = binding.add
        binding.add.setOnClickListener {
            startActivity(Intent(this, TaskEditActivity::class.java))
        }

        val refreshAndMore = binding.refreshAndMore
        // 初始化Adapter数据
        refreshAndMore.getRecyclerView().adapter =
            taskAdapter.withLoadStateFooter(MyLoadStateAdapter { taskAdapter.retry() })
        taskAdapter.addLoadStateListener { loadState ->
            when (val currentState = loadState.refresh) {
                is LoadState.Loading -> binding.maskPage.showLoading()
                is LoadState.Error -> binding.maskPage.showError(currentState.error as Exception)
                else -> binding.maskPage.visibility = View.GONE
            }
            if (
                loadState.source.refresh is LoadState.NotLoading &&
                taskAdapter.itemCount <= 0
            ) {
                binding.maskPage.apply {
                    visibility = View.VISIBLE
                    showError(KotlinNullPointerException(getString(R.string.no_data)))
                }
            }
            refreshAndMore.setRefreshing(false)
        }
        // 初始化下拉刷新
        val swipeRefreshLayout = refreshAndMore.getSwipeRefreshLayout()
        swipeRefreshLayout.setOnRefreshListener {
            taskAdapter.refresh()
        }

        lifecycleScope.launch {
            val tasks = Pager(PagingConfig(10)) {
                TaskPagingSource()
            }.flow
            tasks.collect { task ->
                taskAdapter.submitData(task)
            }
        }
    }

    override fun onStart() {
        taskAdapter.refresh()
        super.onStart()
    }
}