package top.webb_l.notificationfilter.offline.paging.local.tasks

import androidx.paging.PagingSource
import androidx.paging.PagingState
import top.webb_l.notificationfilter.offline.MyApplication.Companion.taskDataBaseDao
import top.webb_l.notificationfilter.offline.model.tasks.TaskModel

class TaskPagingSource : PagingSource<Int, TaskModel>() {
    private var startCount = 0

    private companion object {
        const val INITIAL_PAGE_INDEX = 0
    }

    override fun getRefreshKey(state: PagingState<Int, TaskModel>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TaskModel> {
        val position = params.key ?: INITIAL_PAGE_INDEX
        val result = mutableListOf<TaskModel>()
        result.addAll(
            taskDataBaseDao.taskDao.queryAll(
                startCount,
                params.loadSize
            )
        )
        startCount += params.loadSize
        return LoadResult.Page(
            data = result,
            prevKey = if (position == INITIAL_PAGE_INDEX) null else position - 1,
            nextKey = if (result.isEmpty()) null else position + 1
        )
    }
}