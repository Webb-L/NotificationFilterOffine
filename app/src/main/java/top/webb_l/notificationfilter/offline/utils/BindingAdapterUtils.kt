package top.webb_l.notificationfilter.offline.utils

import android.view.View
import android.widget.ImageView
import androidx.databinding.BindingAdapter
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import com.google.android.material.slider.Slider
import top.webb_l.notificationfilter.offline.R

object BindingAdapterUtils {
    @BindingAdapter("srcResource")
    @JvmStatic
    fun loadImage(imageView: ImageView, resource: Int = R.drawable.ic_baseline_check) {
        imageView.setImageResource(resource)
    }
}


@BindingAdapter("android:visibility")
fun View.setVisibility(visible: Boolean) {
    visibility = if (visible) {
        View.VISIBLE
    } else {
        View.GONE
    }
}

@InverseBindingAdapter(attribute = "android:value")
fun Slider.getSliderValue() = value

@BindingAdapter("android:valueAttrChanged")
fun Slider.setSliderListeners(attrChange: InverseBindingListener) {
    addOnChangeListener { _, _, _ ->
        attrChange.onChange()
    }
}