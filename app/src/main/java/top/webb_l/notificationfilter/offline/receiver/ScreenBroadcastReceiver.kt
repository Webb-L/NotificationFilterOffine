package top.webb_l.notificationfilter.offline.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import top.webb_l.notificationfilter.offline.MyApplication.Companion.blackStatus
import top.webb_l.notificationfilter.offline.MyApplication.Companion.lockStatus
import top.webb_l.notificationfilter.offline.MyApplication.Companion.unlockStatus

const val TAG = "ScreenBroadcastReceiver"

class ScreenBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_SCREEN_OFF -> {
                blackStatus = true
                lockStatus = false
                unlockStatus = false
                Log.e(TAG, "onReceive: 息屏")
            }
            Intent.ACTION_SCREEN_ON -> {
                if (!unlockStatus) {
                    lockStatus = true
                    blackStatus = false
                    unlockStatus = false
                    Log.e(TAG, "onReceive: 锁屏")
                }
            }
            Intent.ACTION_USER_PRESENT -> {
                blackStatus = false
                lockStatus = false
                unlockStatus = true
                Log.e(TAG, "onReceive: 解锁")
            }
        }
    }
}