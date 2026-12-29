package top.webb_l.notificationfilter.offline.paging.local.notifications

import android.app.Application
import androidx.paging.PagingSource
import androidx.paging.PagingState
import top.webb_l.notificationfilter.offline.MyApplication.Companion.myContext
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.DateUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.notificaitons.NotificationHistoryViewModel


class NotificationHistoryPagingSource(
    val status: Boolean,
    val application: Application
) : PagingSource<Int, NotificationHistoryViewModel>() {
    private var startCount = 0

    private companion object {
        const val INITIAL_PAGE_INDEX = 0
    }

    override fun getRefreshKey(state: PagingState<Int, NotificationHistoryViewModel>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, NotificationHistoryViewModel> {
        val position = params.key ?: INITIAL_PAGE_INDEX

        val notifications = mutableListOf<NotificationHistoryViewModel>()
        for (notification in notificationDataBaseDao.notificationDao.queryNotificationsDescByFilerStatus(
            status,
            startCount,
            params.loadSize
        )) {
            val packageModel =
                packageDataBaseDao.packageDao.findPackageById(notification.packageId) ?: continue
            val applicationUtils = ApplicationUtils(myContext, packageModel.packageName)
            val name = packageModel.name + if (packageModel.uid != 0)
                "(${myContext.getString(R.string.double_open)})"
            else
                ""
            notifications.add(
                NotificationHistoryViewModel(
                    id = notification.id,
                    packageId = notification.packageId,
                    title = notification.title,
                    subtitle = notification.subtitle,
                    content = notification.content,
                    createDate = DateUtils.dateAgo(
                        application.applicationContext,
                        notification.createDate
                    ),
                    name = name,
                    packageIcon = applicationUtils.getLogo(),
                    isFilter = notification.isFilter
                )
            )
        }

        startCount += params.loadSize
        return try {
            LoadResult.Page(
                data = notifications,
                prevKey = if (position == INITIAL_PAGE_INDEX) null else position - 1,
                nextKey = if (notifications.isEmpty()) null else position + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}