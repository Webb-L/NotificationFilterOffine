package top.webb_l.notificationfilter.offline.extensions

import android.annotation.SuppressLint
import android.content.Intent
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageInfoActivity
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils


/**
 * 加载本地应用。
 * @param packages List<PackageModel>
 * @param maxCount Int
 */
@SuppressLint("SetTextI18n")
fun ChipGroup.loadLocalPackages(packages: List<PackageModel>, maxCount: Int) {
    removeAllViews()

    packages.forEachIndexed { index, packageModel ->
        if (index >= maxCount) return@forEachIndexed
        addView(Chip(context).apply {
            text =
                packageModel.name + if (packageModel.uid != 0)
                    "(${context.getString(R.string.double_open)})"
                else
                    ""
            chipStrokeWidth = 0F
            chipCornerRadius = 100F
            elevation = 3F
            chipIcon = ApplicationUtils(context, packageModel.packageName).getLogo()
            setOnClickListener {
                context.startActivity(
                    Intent(
                        context,
                        PackageInfoActivity::class.java
                    ).apply {
                        putExtra("id", packageModel.id)
                    })
            }
        })
    }

    if (packages.size > maxCount) {
        addView(Chip(context).apply {
            text = context.getString(R.string.load_more)
            setChipIconResource(R.drawable.ic_baseline_more_horiz)
            chipStrokeWidth = 0F
            chipCornerRadius = 100F
            elevation = 3F
        })
    }
}