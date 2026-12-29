package top.webb_l.notificationfilter.offline

import android.Manifest
import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OfflinePackageTest {
    @Test
    fun installedPackageHasNoNetworkPermissions() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("top.webb_l.notificationfilter.offline", context.packageName)
        val permissions = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions.orEmpty()
        assertFalse(Manifest.permission.INTERNET in permissions)
        assertFalse(Manifest.permission.ACCESS_NETWORK_STATE in permissions)
        assertFalse(Manifest.permission.ACCESS_WIFI_STATE in permissions)
    }
}
