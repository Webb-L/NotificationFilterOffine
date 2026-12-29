package top.webb_l.notificationfilter.offline.paging.local.packages

import androidx.paging.PagingSource
import androidx.paging.PagingState
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel
import top.webb_l.notificationfilter.offline.model.packages.PackageSimpleModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.AlertLocalPackageSearchViewModel

class ViewPagerPackageGroupPagingSource(
    private val viewModel: AlertLocalPackageSearchViewModel,
) :
    PagingSource<Int, Pair<PackageGroupModel, List<PackageSimpleModel>>>() {
    private var startCount = 0

    private companion object {
        const val INITIAL_PAGE_INDEX = 0
    }

    override fun getRefreshKey(state: PagingState<Int, Pair<PackageGroupModel, List<PackageSimpleModel>>>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Pair<PackageGroupModel, List<PackageSimpleModel>>> {
        val position = params.key ?: INITIAL_PAGE_INDEX
        val searchContent = viewModel.searchContent.value

        val packageGroups = mutableMapOf<PackageGroupModel, List<PackageSimpleModel>>()


        val temp = when (viewModel.showType.value) {
            1 -> packageDataBaseDao.packageGroupDao.queryPackageGroupsByNameAndIsAllPackage(
                "%${searchContent}%",
                true,
                startCount,
                params.loadSize
            )
            2 -> packageDataBaseDao.packageGroupDao.queryPackageGroupsByNameAndIsAllPackage(
                "%${searchContent}%",
                false,
                startCount,
                params.loadSize
            )
            3 -> packageDataBaseDao.packageGroupDao.queryPackageGroupsByNameAndType(
                "%${searchContent}%",
                0,
                startCount,
                params.loadSize
            )
            4 -> packageDataBaseDao.packageGroupDao.queryPackageGroupsByNameAndType(
                "%${searchContent}%",
                1,
                startCount,
                params.loadSize
            )
            else -> packageDataBaseDao.packageGroupDao.queryPackageGroupsByName(
                "%${searchContent}%",
                startCount,
                params.loadSize
            )
        }

        for (packageGroupModel in temp) {
            packageGroups[packageGroupModel] =
                packageDataBaseDao.packageDao.querySimplesByIds(packageGroupModel.getPackageIds())
        }

        startCount += params.loadSize
        return try {
            LoadResult.Page(
                data = packageGroups.toList(),
                prevKey = null,
                nextKey = if (packageGroups.isEmpty()) null else position + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}