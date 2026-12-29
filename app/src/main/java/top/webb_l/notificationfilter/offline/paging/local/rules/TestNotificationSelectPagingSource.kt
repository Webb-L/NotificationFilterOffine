package top.webb_l.notificationfilter.offline.paging.local.rules

import android.app.Application
import androidx.paging.PagingSource
import androidx.paging.PagingState
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.model.notifications.NotificationModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.TestRuleNotificationViewModel

data class TestNotificationSelectPagingSource(
    val application: Application,
    val search: String = "%",
) : PagingSource<Int, TestRuleNotificationViewModel>() {
    private var startCount = 0

    private companion object {
        const val INITIAL_PAGE_INDEX = 0
    }

    override fun getRefreshKey(state: PagingState<Int, TestRuleNotificationViewModel>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TestRuleNotificationViewModel> {
        val position = params.key ?: INITIAL_PAGE_INDEX
        val notificationList = NotificationModel.toTestRuleNotificationViewModule(
            notificationDataBaseDao.notificationDao.queryTitleOrSubTitleOrContentByList(
                "%$search%",
                startCount,
                params.loadSize
            ),
            application
        )
        startCount += params.loadSize
        return try {
            LoadResult.Page(
                data = notificationList,
                prevKey = if (position == INITIAL_PAGE_INDEX) null else position - 1,
                nextKey = if (notificationList.isEmpty()) null else position + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}