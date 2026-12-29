package top.webb_l.notificationfilter.offline.viewmodel.local.rules.action

import android.annotation.SuppressLint
import android.app.Application
import android.util.Log
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.LoadState
import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.MyLoadStateAdapter
import top.webb_l.notificationfilter.offline.adapter.local.rules.TestNotificationSelectAdapter
import top.webb_l.notificationfilter.offline.databinding.BottomSheetExportNotificationBinding
import top.webb_l.notificationfilter.offline.paging.local.rules.TestNotificationSelectPagingSource

class TestRuleNotificationViewModel(
    application: Application,
) : AndroidViewModel(application) {
    lateinit var bottomSheet: BottomSheetDialog
    val name: MutableStateFlow<String> = MutableStateFlow("")
    val packageName: MutableStateFlow<String> = MutableStateFlow("")
    val title: MutableStateFlow<String> = MutableStateFlow("")
    val subtitle: MutableStateFlow<String> = MutableStateFlow("")
    val content: MutableStateFlow<String> = MutableStateFlow("")
    val channel: MutableStateFlow<String> = MutableStateFlow("")
    val buttonGroup: MutableStateFlow<HashSet<String>> = MutableStateFlow(HashSet())
    var isSave = false

    @SuppressLint("StaticFieldLeak")
    val context = getApplication<Application>().applicationContext!!

    // 用于提示用户标题和内容不能为空。
    fun saveTestNotification() {
        if (channel.value.isEmpty()) {
            Toast.makeText(context, R.string.tip_notification_channel_not_null, Toast.LENGTH_SHORT)
                .show()
            return
        }

        try {
            isSave = true
            bottomSheet.dismiss()
        } catch (_: NullPointerException) {
        }
    }

    /**
     *
     */
    fun showExportNotification() {
        val searchContent = MutableStateFlow("")
        BottomSheetDialog(bottomSheet.context).apply {
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            val binding = BottomSheetExportNotificationBinding.inflate(layoutInflater)
            setContentView(binding.root)
            show()

            val refreshAndMore = binding.refreshAndMore
            val adapter = TestNotificationSelectAdapter()
            val myLoadStateAdapter = MyLoadStateAdapter { adapter.retry() }
            refreshAndMore.getRecyclerView().adapter =
                adapter.withLoadStateFooter(myLoadStateAdapter)

            refreshAndMore.getRecyclerView().isNestedScrollingEnabled = false

            viewModelScope.launch {
                refreshAndMore.showList()
                Pager(PagingConfig(10)) {
                    TestNotificationSelectPagingSource(getApplication(), searchContent.value)
                }.flow.collect { source ->
                    adapter.submitData(source)
                }
            }

            adapter.addLoadStateListener { loadState ->
                if (loadState.source.refresh is LoadState.NotLoading && loadState.append.endOfPaginationReached && adapter.itemCount <= 0) {
                    refreshAndMore.showNoData()
                }
            }

            refreshAndMore.getSwipeRefreshLayout().also {
                it.setOnRefreshListener {
                    it.isRefreshing = false
                }
            }
            adapter.bottomSheet = this

            binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    onQueryTextChange(query)
                    return false
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    refreshAndMore.showLoad()
                    searchContent.value = newText.toString()
                    adapter.refresh()
                    refreshAndMore.showList()
                    return false
                }
            })

            setOnDismissListener {
                adapter.selectNotification?.let {
                    Log.e("TAG", "showExportNotification: ${it.buttonGroup.value}")
                    name.value = it.name.value
                    packageName.value = it.packageName.value
                    title.value = it.title.value
                    subtitle.value = it.subtitle.value
                    content.value = it.content.value
                    channel.value = it.channel.value
                    buttonGroup.value = it.buttonGroup.value
                }
            }

        }
    }
}