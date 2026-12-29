package top.webb_l.notificationfilter.offline.ui.activity.local

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity
import top.webb_l.notificationfilter.offline.utils.UpgradeUtils

class UpgradeActivity : BaseActivity() {
    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upgrade)
        val upgradeDescription = findViewById<TextView>(R.id.description)
        val sharedPreferenceUtils = MyApplication.sharedPreferenceUtils

        val ruleVersionCode =
            sharedPreferenceUtils.shared.getInt("upgradeVersion", MyApplication.ruleVersionCode)

        lifecycleScope.launch {
            if (ruleVersionCode <= 20) {
                Snackbar.make(upgradeDescription, R.string.upgrade, Snackbar.LENGTH_LONG).show()
                UpgradeUtils.upgradeV20(upgradeDescription)

                sharedPreferenceUtils.edit.apply {
                    putInt("upgradeVersion", MyApplication.ruleVersionCode)
                    apply()
                }
            }

            if (ruleVersionCode <= 30) {
                Snackbar.make(upgradeDescription, R.string.upgrade, Snackbar.LENGTH_LONG).show()
                UpgradeUtils.upgradeV30(upgradeDescription)

                sharedPreferenceUtils.edit.apply {
                    putInt("upgradeVersion", MyApplication.ruleVersionCode)
                    apply()
                }
            }

            startActivity(Intent(this@UpgradeActivity, MainActivity::class.java))
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        Toast.makeText(this, getString(R.string.upgrade_activity_tip), Toast.LENGTH_SHORT).show()
    }
}