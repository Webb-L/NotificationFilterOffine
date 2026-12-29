package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.paging.Pager
import androidx.paging.PagingConfig
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.MyLoadStateAdapter
import top.webb_l.notificationfilter.offline.adapter.local.rules.RuleListAdapter
import top.webb_l.notificationfilter.offline.databinding.ActivityRuleListBinding
import top.webb_l.notificationfilter.offline.paging.local.rules.RuleListPagingSource
import top.webb_l.notificationfilter.offline.repository.local.RuleRepository
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity
import top.webb_l.notificationfilter.offline.ui.component.FilterLocalRuleDialog
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.AlertLocalRuleSearchViewModel

class RuleListActivity : BaseActivity() {
    private val viewModel = AlertLocalRuleSearchViewModel()
    private val ruleAdapter by lazy {
        RuleListAdapter(supportFragmentManager)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val packageId = intent.getIntExtra("packageId", 0)
        if (packageId == 0) finish()

        val binding = DataBindingUtil.setContentView<ActivityRuleListBinding>(
            this,
            R.layout.activity_rule_list
        )

        binding.toolbar.setNavigationOnClickListener { finish() }

        lifecycleScope.launch {
            binding.ruleCount.text =
                ruleDataBaseDao.ruleWithPackageDao.queryRuIdsByPackageId(packageId).size.toString()
        }

        // 初始化菜单点击事件。
        initMenu(binding, packageId)

        val refreshAndMore = binding.refreshAndMore
        // 初始化Adapter数据
        refreshAndMore.getRecyclerView().adapter =
            ruleAdapter.withLoadStateFooter(MyLoadStateAdapter { ruleAdapter.retry() })
        ruleAdapter.addLoadStateListener { loadState ->
            if (
                loadState.source.refresh is LoadState.NotLoading &&
                loadState.append.endOfPaginationReached &&
                ruleAdapter.itemCount <= 0
            ) {
                binding.maskPage.showError(KotlinNullPointerException(getString(R.string.no_data)))
            } else {
                if (ruleAdapter.itemCount > 0) binding.maskPage.visibility = View.GONE
            }
            refreshAndMore.setRefreshing(false)
        }

        // 初始化下拉刷新
        val swipeRefreshLayout = refreshAndMore.getSwipeRefreshLayout()
        swipeRefreshLayout.setOnRefreshListener {
            ruleAdapter.refresh()
        }

        // 初始化搜索。
        binding.search.setOnClickListener {
            FilterLocalRuleDialog(this, viewModel, ruleAdapter).show()
        }

        // 加载数据。
        lifecycleScope.launch {
            val rules = Pager(PagingConfig(0, initialLoadSize = 1)) {
                RuleListPagingSource(
                    packageId,
                    "%${viewModel.searchContent}%",
                    viewModel.selectRanges,
                    viewModel.selectEvents,
                )
            }.flow

            rules.collect { rule ->
                ruleAdapter.submitData(rule)
            }
        }
    }

    override fun onRestart() {
        super.onRestart()
        ruleAdapter.refresh()
    }

    /**
     * 初始化菜单点击事件。
     * @param binding ActivityRuleListBinding
     * @param packageId Int
     */
    private fun initMenu(
        binding: ActivityRuleListBinding,
        packageId: Int,
    ) {
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            lifecycleScope.launch {
                when (menuItem.itemId) {
                    R.id.createRule -> startActivity(
                        Intent(
                            this@RuleListActivity,
                            RuleEditActivity::class.java
                        ).apply {
                            putExtra("type", 0)
                            putExtra("packageId", packageId)
                        })
                    R.id.testRule -> startActivity(Intent(
                        this@RuleListActivity,
                        RuleTestActivity::class.java
                    ).apply {
                        putExtra("packageId", packageId)
                    })
                    R.id.exportRule -> startActivity(Intent(
                        this@RuleListActivity,
                        ImportExportRulesActivity::class.java
                    ).apply {
                        putExtra("type", false)
                        putExtra("packageGroupId", packageId)
                    })
                }
                cancel()
            }
            true
        }
    }
}