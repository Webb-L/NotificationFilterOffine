package top.webb_l.notificationfilter.offline.utils

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.util.Log
import top.webb_l.notificationfilter.offline.R

class ApplicationUtils(
    val context: Context,
    val packageName: String
) {
    private var applicationInfo: ApplicationInfo? = null

    init {
        try {
            applicationInfo = context.packageManager.getApplicationInfo(packageName, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            Log.e("TAG", "$e")
        }
    }

    /**
     * 获取应用Logo
     * @return Drawable?
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    fun getLogo(): Drawable = applicationInfo?.loadIcon(context.packageManager)
        ?: context.getDrawable(R.drawable.ic_baseline_image_not_supported)!!

    /**
     * 获取应用名称
     * @return CharSequence?
     */
    fun getName() = applicationInfo?.loadLabel(context.packageManager)?:""

    /**
     * 获取应用uid
     * @return Int?
     */
    fun getUid() = applicationInfo?.uid?:0


}