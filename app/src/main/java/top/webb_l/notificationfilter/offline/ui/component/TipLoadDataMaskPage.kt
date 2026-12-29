package top.webb_l.notificationfilter.offline.ui.component

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import top.webb_l.notificationfilter.offline.R

class TipLoadDataMaskPage : LinearLayout {
    private var view: View = View.inflate(context, R.layout.tip_load_data_mask_page, this)
    private val loading: LinearLayout = view.findViewById(R.id.loading)
    private val notData: LinearLayout = view.findViewById(R.id.notData)
    private val error: LinearLayout = view.findViewById(R.id.error)

    constructor(context: Context?) : this(context, null)
    constructor(context: Context?, attrs: AttributeSet?) : this(context, attrs, 0)

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        showLoading()
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean = super.dispatchTouchEvent(ev)

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean = super.onInterceptTouchEvent(ev)

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent?): Boolean = true

    /**
     * 显示加载页面。
     * @param tip String
     */
    fun showLoading(tip: String = "") {
        loading.visibility = View.VISIBLE
        loading.findViewById<TextView>(R.id.tip).text =
            tip.ifEmpty { context.getString(R.string.loading) }
        notData.visibility = View.GONE
        error.visibility = View.GONE
    }

    /**
     * 显示没有数据页面。
     * @param tip String
     */
    private fun showNotData(tip: String = "") {
        loading.visibility = View.GONE
        notData.visibility = View.VISIBLE
        notData.findViewById<TextView>(R.id.tip).text =
            tip.ifEmpty { context.getString(R.string.no_data) }
        error.visibility = View.GONE
    }

    /**
     * 显示错误页面。
     * @param tip String
     * @param icon Int?
     */
    private fun showOtherError(tip: String, icon: Int? = null) {
        loading.visibility = View.GONE
        notData.visibility = View.GONE
        error.visibility = View.VISIBLE
        error.findViewById<TextView>(R.id.tip).text = tip
        icon ?: return
        error.findViewById<ImageView>(R.id.imageView).setImageResource(icon)
    }

    /**
     * 显示错误页面。
     * @param exception Exception
     */
    fun showError(exception: Exception) = when (exception) {
        is KotlinNullPointerException -> {
            showNotData(exception.message.toString())
        }

        else -> showOtherError(exception.message ?: "")
    }
}