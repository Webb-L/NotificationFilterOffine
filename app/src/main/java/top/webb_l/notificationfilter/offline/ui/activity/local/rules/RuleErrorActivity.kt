package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.os.Bundle
import android.view.View
import androidx.core.view.children
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.viewModelScope
import androidx.paging.LoadState
import com.google.android.material.chip.Chip
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.MyLoadStateAdapter
import top.webb_l.notificationfilter.offline.adapter.local.rules.RuleErrorAdapter
import top.webb_l.notificationfilter.offline.databinding.ActivityRuleErrorBinding
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleErrorViewModel

class RuleErrorActivity : BaseActivity() {
    val adapter = RuleErrorAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = DataBindingUtil.setContentView<ActivityRuleErrorBinding>(
            this,
            R.layout.activity_rule_error
        )
        adapter.fragment = supportFragmentManager
        val viewModel = RuleErrorViewModel(intent.getStringExtra("rUid"), application)
        binding.vm = viewModel
        binding.lifecycleOwner = this
        binding.topAppBar.setNavigationOnClickListener {
            finish()
        }
        binding.ruleErrorGroup.apply {
            children.forEachIndexed { index, view ->
                val chip = view as Chip
                chip.isChecked = viewModel.checkErrorType.value.contains(index.toShort())
                chip.setOnCheckedChangeListener { _, _ ->
                    if (viewModel.checkErrorType.value.contains(index.toShort())) {
                        viewModel.checkErrorType.value.remove(index.toShort())
                    } else {
                        viewModel.checkErrorType.value.add(index.toShort())
                    }
                    adapter.refresh()
                }
            }
        }

        binding.refreshList.apply {
            getRecyclerView().adapter =
                adapter.withLoadStateFooter(MyLoadStateAdapter { adapter.retry() })
            /**
             * 监听规则加载。
             */
            adapter.addLoadStateListener { loadState ->
                /**
                 * 没有数据就显示空提示。
                 */
                if (loadState.source.refresh is LoadState.NotLoading && loadState.append.endOfPaginationReached && adapter.itemCount <= 0) {
                    binding.maskPage.showError(KotlinNullPointerException(getString(R.string.no_data)))
                } else {
                    if (adapter.itemCount > 0) binding.maskPage.visibility = View.GONE
                }
                binding.refreshList.setRefreshing(false)
            }
            getSwipeRefreshLayout().setOnRefreshListener {
                adapter.refresh()
            }
        }

        viewModel.viewModelScope.launch {
            viewModel.ruleList.collectLatest {
                adapter.submitData(it)
            }
        }
    }
}