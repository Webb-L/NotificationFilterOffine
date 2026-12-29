package top.webb_l.notificationfilter.offline.paging.local.notifications

import android.content.Context
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.sqlite.db.SimpleSQLiteQuery
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.model.notifications.NotificationButtonModel
import top.webb_l.notificationfilter.offline.model.notifications.NotificationProgressModel
import top.webb_l.notificationfilter.offline.ui.component.NotificationBaseData
import top.webb_l.notificationfilter.offline.ui.component.NotificationCardData
import top.webb_l.notificationfilter.offline.ui.component.PackageSimpleData
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.DateUtils


class NotificationPagingSource(
    private val context: Context,
    private val packageIds: List<Int>,
    private val searchContent: String,
    private val notificationType: Int,
    private val notificationGroup: Int,
    private val sortColumnType: Int,
    private val sortType: Int,
) :
    PagingSource<Int, NotificationCardData>() {
    private var startCount = 0

    private companion object {
        const val INITIAL_PAGE_INDEX = 0
    }

    override fun getRefreshKey(state: PagingState<Int, NotificationCardData>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, NotificationCardData> {
        val position = params.key ?: INITIAL_PAGE_INDEX
        val notifications = mutableListOf<NotificationCardData>()

        val columGroup = when (notificationGroup) {
            1 -> "title"
            2 -> "subtitle"
            3 -> "content"
            4 -> "buttons"
            5 -> "channelId"
            6 -> "packageId"
            else -> "id"
        }

        val columnSort = when (sortColumnType) {
            0 -> "title"
            1 -> "subtitle"
            2 -> "content"
            3 -> "buttons"
            4 -> "channelId"
            else -> "createDate"
        }

        val filterType = when (notificationType) {
            1 -> "(1)"
            2 -> "(0)"
            else -> "(0, 1)"
        }

        var packageIdSql = ""

        if (packageIds.isNotEmpty()) {
            val packageString = packageIds.toString()
            val substring = packageString.substring(1, packageString.length - 1)
            packageIdSql = "AND packageId IN ($substring) "
        }

        val queryNotifications = SimpleSQLiteQuery(
            "SELECT *,max(createDate) as max FROM notification WHERE " +
                    "(title LIKE ? OR subtitle LIKE ? OR content LIKE ? OR buttons LIKE ? OR channelId LIKE ?) " +
                    packageIdSql +
                    "AND isFilter in $filterType " +
                    "GROUP BY $columGroup " +
                    "ORDER BY $columnSort ${if (sortType == 0) "asc" else "desc"} " +
                    "LIMIT ?, ?",
            arrayOf<Any>(
                "%$searchContent%",
                "%$searchContent%",
                "%$searchContent%",
                "%$searchContent%",
                "%$searchContent%",
                startCount,
                params.loadSize
            )
        )

        for (notification in notificationDataBaseDao.notificationDao.queryNotificationsBySearch(
            queryNotifications
        )) {
            val packageModel =
                packageDataBaseDao.packageDao.querySimplePackageById(notification.packageId)
            val applicationUtils = ApplicationUtils(context, packageModel.packageName)

            val rUiDs =
                notificationDataBaseDao.notificationUseRuleDao.queryNotificationIdByRUid(
                    notification.id
                )

            val listType = TypeToken.getParameterized(
                List::class.java,
                NotificationButtonModel::class.java
            ).type
            notifications.add(
                NotificationCardData(
                    id = notification.id,
                    notificationId = notification.notificationId,
                    packageSimple = PackageSimpleData(
                        packageModel.id,
                        applicationUtils.getLogo(),
                        packageModel.name,
                        packageModel.packageName,
                    ),
                    notification = NotificationBaseData(
                        id = notification.id,
                        title = notification.title,
                        channelId = notification.channelId,
                        subtitle = notification.subtitle,
                        content = notification.content,
                        smallIcon = notification.smallIcon,
                        largeIcon = notification.largeIcon,
                        picture = notification.picture,
                        buttons = mutableListOf<NotificationButtonModel>().apply {
                            try {
                                (Gson().fromJson(
                                    notification.buttons,
                                    listType
                                ) as List<NotificationButtonModel>).forEach {
                                    try {
                                        it.icon.isNotEmpty() || it.title.isNotEmpty()
                                        add(it)
                                    } catch (_: Exception) {
                                    }
                                }
                            } catch (_: Exception) {
                            }
                        },
                        progress = try {
                            if (notification.progress.isNotEmpty()) Gson().fromJson(
                                notification.progress,
                                NotificationProgressModel::class.java
                            ) else null
                        } catch (_: Exception) {
                            null
                        },
                        createDate = DateUtils.dateAgo(context, notification.createDate),
                    ),
                    count = notificationDataBaseDao.notificationDao.queryNotificationCountBySearch(
                        SimpleSQLiteQuery(
                            "SELECT COUNT(*) FROM notification WHERE " +
                                    "$columGroup = ? " +
                                    "AND isFilter IN $filterType " +
                                    packageIdSql +
                                    "GROUP BY $columGroup " +
                                    "ORDER BY $columnSort ${if (sortType == 0) "ASC" else "DESC"} ",
                            arrayOf<Any>(
                                when (notificationGroup) {
                                    0 -> notification.id
                                    1 -> notification.title
                                    2 -> notification.subtitle
                                    3 -> notification.content
                                    4 -> notification.buttons
                                    5 -> notification.channelId
                                    else -> notification.packageId.toString()
                                },
                            )
                        )
                    ) - 1,
                    rules = ruleDataBaseDao.ruleDao.querySimpleListByRuIds(rUiDs),
                    source = notification.sourcePath,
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