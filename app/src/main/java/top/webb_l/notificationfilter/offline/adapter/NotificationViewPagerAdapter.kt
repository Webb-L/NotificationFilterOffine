package top.webb_l.notificationfilter.offline.adapter

import android.app.Application
import android.content.Context
import android.service.notification.StatusBarNotification
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.paging.LoadState
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.NotificationViewPagerAdapter.ViewHolder
import top.webb_l.notificationfilter.offline.adapter.local.notifications.NotificationFixedAdapter
import top.webb_l.notificationfilter.offline.adapter.local.notifications.NotificationHistoryAdapter
import top.webb_l.notificationfilter.offline.databinding.ViewPagerNotificationBinding
import top.webb_l.notificationfilter.offline.paging.local.notifications.NotificationHistoryPagingSource
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.ui.component.RefreshAndMoreRecyclerView
import top.webb_l.notificationfilter.offline.viewmodel.local.notificaitons.NotificationItemViewModel

class NotificationViewPagerAdapter(private val application: Application) :
    RecyclerView.Adapter<ViewHolder>() {
    private var loadState = false
    private val mainScope = MainScope()
    val sharedPreferenceUtils = MyApplication.sharedPreferenceUtils.shared

    // 通知历史。
    private val unFilterAdapter = NotificationHistoryAdapter()
    private val filterAdapter = NotificationHistoryAdapter()

    // 固定通知。
    private val unFixedAdapter = NotificationFixedAdapter()
    private val fixedAdapter = NotificationFixedAdapter()

    class ViewHolder(val binding: ViewPagerNotificationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.view_pager_notification,
                parent,
                false
            )
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context

        val binding = holder.binding
        val noFilterRecyclerView = binding.noFilterRecyclerView
        val noFilterList =
            Pager(PagingConfig(5, initialLoadSize = 1)) {
                NotificationHistoryPagingSource(
                    false,
                    application
                )
            }.flow
        val filterRecyclerView = binding.filterRecyclerView
        val filterList =
            Pager(PagingConfig(5, initialLoadSize = 1)) {
                NotificationHistoryPagingSource(
                    true,
                    application
                )
            }.flow

        loadState = true
        // 未过滤的通知显示
        noFilterRecyclerView.apply {
            getRecyclerView().adapter = if (position == 0) unFilterAdapter else unFixedAdapter
            getSwipeRefreshLayout().setOnRefreshListener {
                if (position == 0) {
                    unFilterAdapter.refresh()
                } else {
                    mainScope.launch {
                        loadUnSleepNotification(context, binding, noFilterRecyclerView)
                        cancel()
                    }
                }
            }
        }


        if (position == 0) {
            binding.unFilter.text =
                context.getString(
                    R.string.notification_text_template,
                    0
                )
            binding.filter.text =
                context.getString(
                    R.string.filter_text_template,
                    0
                )
        } else {
            binding.filter.text =
                context.getString(
                    R.string.notification_sleep_text_template,
                    0
                )
            binding.unFilter.text =
                context.getString(
                    R.string.notification_fixed_text_template,
                    0
                )
        }


        if (position == 0) {
            noFilterRecyclerView.getRecyclerView().adapter =
                unFilterAdapter.withLoadStateFooter(MyLoadStateAdapter { unFilterAdapter.retry() })
            unFilterAdapter.addLoadStateListener { loadState ->
                if (
                    loadState.source.refresh is LoadState.NotLoading &&
                    loadState.append.endOfPaginationReached &&
                    unFilterAdapter.itemCount <= 0
                ) {
                    noFilterRecyclerView.getRecyclerView().visibility = View.GONE
                } else {
                    if (unFilterAdapter.itemCount > 0) {
                        noFilterRecyclerView.getRecyclerView().visibility = View.VISIBLE
                        binding.unFilter.text =
                            context.getString(
                                R.string.notification_text_template,
                                unFilterAdapter.itemCount
                            )
                    }
                }
                noFilterRecyclerView.setRefreshing(false)
            }
        }

        mainScope.launch {
            if (position == 0) {
                noFilterList.collect { source ->
                    unFilterAdapter.submitData(source)
                }
            } else {
                loadUnSleepNotification(context, binding, noFilterRecyclerView)
            }
            cancel()
        }


        /**
         * 已过滤的通知显示
         */
        filterRecyclerView.apply {
            getRecyclerView().adapter = if (position == 0) filterAdapter else fixedAdapter
            getSwipeRefreshLayout().apply {
                setOnRefreshListener {
                    if (position == 0) {
                        filterAdapter.refresh()
                    } else {
                        mainScope.launch {
                            loadFilterAndSleep(context, binding)
                            cancel()
                        }
                    }
                }
            }
        }

        if (position == 0) {
            filterRecyclerView.getRecyclerView().adapter =
                filterAdapter.withLoadStateFooter(MyLoadStateAdapter { filterAdapter.retry() })
            filterAdapter.addLoadStateListener { loadState ->
                if (loadState.source.refresh is LoadState.NotLoading && loadState.append.endOfPaginationReached && filterAdapter.itemCount <= 0) {
                    filterRecyclerView.getRecyclerView().visibility = View.GONE
                } else {
                    if (filterAdapter.itemCount > 0) {
                        filterRecyclerView.getRecyclerView().visibility = View.VISIBLE
                        binding.filter.text =
                            context.getString(
                                R.string.filter_text_template,
                                filterAdapter.itemCount
                            )
                    }
                }
            }
        }

        mainScope.launch {
            if (position == 0) {
                filterList.collectLatest { source ->
                    filterAdapter.submitData(source)
                }
            } else {
                loadFilterAndSleep(context, binding)
            }
            cancel()
        }

        binding.type.setOnCheckedChangeListener { _, checkedId ->
            showListData(binding, checkedId == R.id.un_filter)
        }

    }

    private suspend fun loadFilterAndSleep(
        context: Context,
        binding: ViewPagerNotificationBinding,
    ) {
        val notificationItemViewModels =
            statusBarNotificationsToNotificationItemViewModels(
                FilterNotificationListenerService.snoozedNotifications,
                context,
                true
            )
        fixedAdapter.updateData(notificationItemViewModels)
        binding.filter.text =
            context.getString(
                R.string.notification_sleep_text_template,
                notificationItemViewModels.size
            )
    }

    private suspend fun loadUnSleepNotification(
        context: Context,
        binding: ViewPagerNotificationBinding,
        noFilterRecyclerView: RefreshAndMoreRecyclerView
    ) {
        val notificationItemViewModels =
            statusBarNotificationsToNotificationItemViewModels(
                FilterNotificationListenerService.activeNotifications,
                context,
                false
            )
        unFixedAdapter.updateData(notificationItemViewModels)
        binding.unFilter.text =
            context.getString(
                R.string.notification_fixed_text_template,
                notificationItemViewModels.size
            )
        noFilterRecyclerView.showList()
    }

    /**
     * 使用type来控制通知列表和过滤列表
     * @param activityMainBinding FragmentNotificationBinding
     * @param type Boolean
     */
    private fun showListData(activityMainBinding: ViewPagerNotificationBinding, type: Boolean) {
        if (type) {
            activityMainBinding.noFilterRecyclerView.visibility = View.VISIBLE
            activityMainBinding.filterRecyclerView.visibility = View.GONE
        } else {
            activityMainBinding.noFilterRecyclerView.visibility = View.GONE
            activityMainBinding.filterRecyclerView.visibility = View.VISIBLE
        }
    }

    private suspend fun statusBarNotificationsToNotificationItemViewModels(
        statusBarNotifications: Array<out StatusBarNotification>?,
        context: Context,
        isSleep: Boolean
    ): ArrayList<NotificationItemViewModel> {
        val arrayList = ArrayList<NotificationItemViewModel>()
        if (statusBarNotifications.isNullOrEmpty()) {
            return arrayList
        }
        for (statusBarNotification in statusBarNotifications) {
            if (statusBarNotification.isOngoing) {
                val bind = NotificationItemViewModel.bind(
                    statusBarNotification,
                    context,
                    application,
                    isSleep
                )
                if (bind != null) {
                    arrayList.add(bind)
                }
            }
        }
        arrayList.sortDescending()
        return arrayList
    }

    override fun getItemCount(): Int = 2
}