package top.webb_l.notificationfilter.offline.ui.activity.local.packages

import android.os.Bundle
import androidx.databinding.DataBindingUtil
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ActivityPackageGroupEditBinding
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity
import top.webb_l.notificationfilter.offline.viewmodel.local.packages.PackageGroupViewModel

class PackageGroupEditActivity : BaseActivity() {
    private val packageGroupViewModel = PackageGroupViewModel()
    val binding: ActivityPackageGroupEditBinding by lazy {
        DataBindingUtil.setContentView(this, R.layout.activity_package_group_edit)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val packageGroupId = intent.getLongExtra("packageGroupId", 0)
        val packageIds = intent.getIntArrayExtra("packageIds") ?: IntArray(0)

        binding.topAppBar.setNavigationOnClickListener {
            finish()
        }

        binding.packageGroup = packageGroupViewModel
        binding.lifecycleOwner = this
        if (packageIds.isEmpty() && packageGroupId == 0L) finish()

        if (packageGroupId == 0L && packageIds.isNotEmpty()) {
            packageGroupViewModel.create(packageIds.toSet())
        }

        if (packageGroupId > 0L && packageIds.isEmpty()) {
            binding.topAppBar.setTitle(R.string.edit_package_group)
            packageGroupViewModel.bind(packageGroupId)
        }
    }
}