package top.webb_l.notificationfilter.offline.paging.local.packages

import android.app.Application
import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.viewmodel.local.packages.PackageViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.AlertLocalPackageSearchViewModel

class ViewPagerPackagePagingSource(
    private val viewModel: AlertLocalPackageSearchViewModel,
    private val notPackageList: ArrayList<String>,
    private val application: Application
) :
    PagingSource<Int, PackageViewModel>() {
    private var startCount = 0

    private companion object {
        const val INITIAL_PAGE_INDEX = 0
    }

    override fun getRefreshKey(state: PagingState<Int, PackageViewModel>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PackageViewModel> {
        val position = params.key ?: INITIAL_PAGE_INDEX
        val searchContent = viewModel.searchContent.value

        val list = withContext(Dispatchers.IO) {
            when (viewModel.showType.value) {
                0 -> packageDataBaseDao.packageDao.queryAllPackage(
                    "%$searchContent%",
                    startCount,
                    params.loadSize
                )

                1 -> packageDataBaseDao.packageDao.queryAllNotByList(
                    "%$searchContent%",
                    notPackageList,
                    startCount,
                    params.loadSize
                )

                2 -> packageDataBaseDao.packageDao.queryAllUidByList(
                    "%$searchContent%",
                    0,
                    startCount,
                    params.loadSize
                )

                3 -> packageDataBaseDao.packageDao.queryAllPackageNotification(
                    "%$searchContent%",
                    notificationDataBaseDao.notificationDao.queryPackageIdsByNotification(),
                    startCount,
                    params.loadSize
                )

                4 -> packageDataBaseDao.packageDao.queryAllPackageGroup(
                    "%$searchContent%",
                    startCount,
                    params.loadSize
                )

                5 -> packageDataBaseDao.packageDao.queryAllPackageChannel(
                    "%$searchContent%",
                    startCount,
                    params.loadSize
                )

                6 -> packageDataBaseDao.packageDao.queryAllPackageSystem(
                    "%$searchContent%",
                    true,
                    startCount,
                    params.loadSize
                )

                7 -> packageDataBaseDao.packageDao.queryAllPackageSystem(
                    "%$searchContent%",
                    false,
                    startCount,
                    params.loadSize
                )

                else -> packageDataBaseDao.packageDao.queryAllPackage(
                    "%$searchContent%",
                    startCount,
                    params.loadSize
                )
            }
        }

        val arrayList = ArrayList<PackageViewModel>()

        for (packageModel in list) {
            // 模糊查询匹配的数据
            arrayList.add(
                PackageViewModel(
                    packageModel.id,
                    packageModel.name + if (packageModel.uid != 0)
                        "(${MyApplication.myContext.getString(R.string.double_open)})"
                    else
                        "",
                    packageModel.packageName,
                    0,
                    0,
                    0,
                    if (packageModel.channels.isNotEmpty()) packageModel.channels.split(",").size else 0,
                    packageModel.uid,
                    application
                )
            )
        }

        startCount += params.loadSize
        return try {
            LoadResult.Page(
                data = arrayList,
                prevKey = null,
                nextKey = if (arrayList.isEmpty()) null else position + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}