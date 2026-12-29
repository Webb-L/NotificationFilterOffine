package top.webb_l.notificationfilter.offline.paging.local.rules

import android.app.Application
import android.text.TextUtils
import androidx.paging.PagingSource
import androidx.paging.PagingState
import top.webb_l.notificationfilter.offline.MyApplication.Companion.myContext
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.notifications.NotificationModel
import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.ItemRuleErrorViewModel

data class RuleErrorPagingSource(
    val errorType: MutableSet<Short>,
    val rUid: String?,
    val application: Application
) : PagingSource<Int, ItemRuleErrorViewModel>() {
    private var startCount = 0

    private companion object {
        const val INITIAL_PAGE_INDEX = 0
    }

    override fun getRefreshKey(state: PagingState<Int, ItemRuleErrorViewModel>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ItemRuleErrorViewModel> {
        val position = params.key ?: INITIAL_PAGE_INDEX
        val list = mutableListOf<ItemRuleErrorViewModel>()
        if (TextUtils.isEmpty(rUid)) {
            ruleDataBaseDao.ruleErrorDao.queryErrorTypeByList(
                errorType.toList(),
                startCount,
                params.loadSize
            ).forEach {
                val rule = ruleDataBaseDao.ruleDao.queryRUidByRule(it.rUid) ?: RuleModel(
                    rUid = it.rUid,
                    ruleName = myContext.getString(
                        R.string.rule_not_exist
                    ),
                    uuid = "",
                    ruleDescription = "",
                )
                val notification =
                    notificationDataBaseDao.notificationDao.findIdNotification(it.notificationId)
                        ?: NotificationModel(
                            id = 0, notificationId = 0, packageId = 0, myContext.getString(
                                R.string.notification_not_exist
                            ), myContext.getString(
                                R.string.notification_not_exist
                            ), myContext.getString(
                                R.string.notification_not_exist
                            ), "", createDate = ""
                        )
                list.add(
                    ItemRuleErrorViewModel(
                        it.id,
                        rule,
                        notification,
                        it.errorType,
                        it.errorCode,
                        it.errorMessage,
                        it.createDate,
                        it.updateDate,
                        it.state,
                        application
                    )
                )
            }
        } else {
            ruleDataBaseDao.ruleErrorDao.queryErrorAndRUidTypeByList(
                errorType.toList(),
                rUid.toString(),
                startCount,
                params.loadSize
            ).forEach {
                val rule = ruleDataBaseDao.ruleDao.queryRUidByRule(it.rUid) ?: RuleModel(
                    rUid = it.rUid,
                    ruleName = myContext.getString(
                        R.string.rule_not_exist
                    ),
                    uuid = "",
                    ruleDescription = "",
                )
                val notification =
                    notificationDataBaseDao.notificationDao.findIdNotification(it.notificationId)
                        ?: NotificationModel(
                            0, 0, 0, myContext.getString(
                                R.string.notification_not_exist
                            ), myContext.getString(
                                R.string.notification_not_exist
                            ), myContext.getString(
                                R.string.notification_not_exist
                            ), "", createDate = ""
                        )
                list.add(
                    ItemRuleErrorViewModel(
                        it.id,
                        rule,
                        notification,
                        it.errorType,
                        it.errorCode,
                        it.errorMessage,
                        it.createDate,
                        it.updateDate,
                        it.state,
                        application
                    )
                )
            }
        }
        startCount += params.loadSize
        return try {
            LoadResult.Page(
                data = list,
                prevKey = if (position == INITIAL_PAGE_INDEX) null else position - 1,
                nextKey = if (list.isEmpty()) null else position + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

}
