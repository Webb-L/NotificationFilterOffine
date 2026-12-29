package top.webb_l.notificationfilter.offline.paging.local.rules

import android.content.Context
import android.os.Environment
import androidx.paging.PagingSource
import androidx.paging.PagingState
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.SaveNotificationItemData
import java.io.File

class RuleSaveNotificationPagingSource(private val context: Context) :
    PagingSource<Int, SaveNotificationItemData>() {
    private val files = mutableListOf<File>()

    private var startCount = 0

    private companion object {
        const val INITIAL_PAGE_INDEX = 0
    }

    override fun getRefreshKey(state: PagingState<Int, SaveNotificationItemData>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SaveNotificationItemData> {
        loadFiles()
        val position = params.key ?: INITIAL_PAGE_INDEX

        val saves = mutableListOf<SaveNotificationItemData>()
        for (file in files.subList(
            if (startCount > files.size) files.size else startCount,
            if (params.loadSize > files.size) files.size else params.loadSize
        )) {
            saves.add(
                SaveNotificationItemData(
                    name = MyApplication.ruleDataBaseDao.ruleDao.queryNameByRuId(file.name.split(".")[0])
                        ?: file.name.split(".")[0],
                    file = file
                )
            )
        }

        startCount += params.loadSize
        return try {
            LoadResult.Page(
                data = saves,
                prevKey = if (position == INITIAL_PAGE_INDEX) null else position - 1,
                nextKey = if (saves.isEmpty()) null else position + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    private fun loadFiles() {
        val externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_DOCUMENTS
        )
        val file = File(externalStoragePublicDirectory.absolutePath + "/action/save")
        if (!file.exists())
            file.mkdirs()
        val internalStorage = File(context.filesDir.absolutePath + "/action/save")
        if (!internalStorage.exists())
            internalStorage.mkdirs()

        files.clear()
        internalStorage.listFiles()?.let { files.addAll(it) }
        context.getExternalFilesDir("action/save")?.listFiles()?.let { files.addAll(it) }
        file.listFiles()?.let { files.addAll(it) }
        files.sort()
    }
}