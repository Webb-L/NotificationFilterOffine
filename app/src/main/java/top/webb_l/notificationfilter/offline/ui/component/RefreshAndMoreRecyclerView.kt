package top.webb_l.notificationfilter.offline.ui.component

import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager

class RefreshAndMoreRecyclerView : ConstraintLayout {
    private var view = View.inflate(context, R.layout.refresh_and_more_recycler_view, this)

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        getRecyclerView().layoutManager = WrapContentLinearLayoutManager(context)
    }

    /**
     * 获取RecyclerView
     * @return RecyclerView
     */
    fun getRecyclerView(): RecyclerView = view.findViewById(R.id.recyclerView)

    /**
     * 获取SwipeRefreshLayout
     * @return SwipeRefreshLayout
     */
    fun getSwipeRefreshLayout(): SwipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout)

    /**
     * 显示列表。
     */
    fun showList() {

    }

    /**
     * 显示没有数据页面。
     */
    fun showNoData() {

    }

    /**
     * 显示加载页面。
     */
    fun showLoad() {
    }


    /**
     * 设置刷新状态。
     */
    fun setRefreshing(status: Boolean) {
        getSwipeRefreshLayout().isRefreshing = status
    }
}