package top.webb_l.notificationfilter.offline.ui.component

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.TextView
import top.webb_l.notificationfilter.offline.R

class ListDataLoadView :
    LinearLayout {
    private val root = View.inflate(context, R.layout.tip_loading_page, this)
    private var globalContext: Context? = null

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    @SuppressLint("Recycle")
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        globalContext = context
        val obtainStyledAttributes =
            context.obtainStyledAttributes(attrs, R.styleable.ListDataLoadView)
        obtainStyledAttributes.getString(R.styleable.ListDataLoadView_android_text)
        setText(obtainStyledAttributes.getString(R.styleable.ListDataLoadView_android_text)!!)
        obtainStyledAttributes.recycle()
    }

    /**
     * 获取加载根部布局。
     */
    fun getLoadRoot() = root?.findViewById<LinearLayout>(R.id.loadRoot)

    /**
     * 设置加载文本内容。
     * @param text String
     */
    fun setText(text: String) {
        root?.findViewById<TextView>(R.id.loadingText)?.text = text
    }

    /**
     * 设置加载文本内容。
     * @param resource Int
     */
    fun setText(resource: Int) {
        root?.findViewById<TextView>(R.id.loadingText)?.text = context.getString(resource)
    }

    /**
     * 隐藏控件。
     */
    fun hide() {
        val loadRoot = root?.findViewById<View>(R.id.loadRoot)

        val loadAnimation = AnimationUtils.loadAnimation(context, android.R.anim.fade_out)
        loadAnimation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}

            override fun onAnimationEnd(animation: Animation?) {
                loadRoot?.visibility = View.GONE
            }

            override fun onAnimationRepeat(animation: Animation?) {}
        })
        loadRoot?.startAnimation(loadAnimation)
    }

    /**
     * 显示控件。
     */
    fun show() {
        val loadRoot = root?.findViewById<View>(R.id.loadRoot)
        loadRoot?.visibility = View.VISIBLE
        loadRoot?.startAnimation(AnimationUtils.loadAnimation(context, android.R.anim.fade_in))
    }
}