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

class NoDataView : LinearLayout {
    var view: View = View.inflate(context, R.layout.tip_no_data_page, this)

    constructor(context: Context?) : this(context, null)
    constructor(context: Context?, attrs: AttributeSet?) : this(context, attrs, 0)

    @SuppressLint("Recycle")
    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        val obtainStyledAttributes = context?.obtainStyledAttributes(attrs, R.styleable.NoDataView)
        setText(obtainStyledAttributes?.getString(R.styleable.NoDataView_android_text)!!)
    }


    /**
     * 设置加载文本内容。
     * @param text String
     */
    fun setText(text: String) {
        view.findViewById<TextView>(R.id.textView)?.text = text
    }

    /**
     * 设置加载文本内容。
     * @param resource Int
     */
    fun setText(resource: Int) {
        view.findViewById<TextView>(R.id.textView)?.text = context.getString(resource)
    }

    /**
     * 隐藏控件。
     */
    fun hide() {
        val loadRoot = view.findViewById<View>(R.id.loadRoot)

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
        val loadRoot = view.findViewById<View>(R.id.loadRoot)
        loadRoot?.visibility = View.VISIBLE
    }
}