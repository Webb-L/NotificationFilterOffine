package top.webb_l.notificationfilter.offline.utils

import android.content.Context
import android.media.AudioManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import top.webb_l.notificationfilter.offline.MyApplication

class VibratorUtils(private val context: Context) {
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    private val settingConfig = MyApplication.sharedPreferenceUtils.shared
    private val audioManager by lazy {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    fun setVibrate(array: LongArray) {
        val selectedBroadcastType = settingConfig.getStringSet(
            "selected_vibration_type",
            setOf("0")
        )
        if (selectedBroadcastType?.size!! > 0) {
            /**
             * 判断用户是否设置所有模式。
             */
            if (selectedBroadcastType.contains("0")) {

                vibrate(array)
            }
            /**
             * 先判断用户设置铃声模式是否等于1并且获取设备模式是否勿扰模式。
             */
            if (selectedBroadcastType.contains("1") && Settings.Global.getInt(
                    context.contentResolver,
                    "zen_mode"
                ) > 0
            ) {
                vibrate(array)
            }
            /**
             * 先判断用户设置铃声模式是否等于2并且获取设备模式是否静音模式。
             */
            if (selectedBroadcastType.contains("2") && audioManager.ringerMode == AudioManager.RINGER_MODE_SILENT && Settings.Global.getInt(
                    context.contentResolver,
                    "zen_mode"
                ) == 0
            ) {
                vibrate(array)
            }
            /**
             * 先判断用户设置铃声模式是否等于3并且获取设备模式是否震动模式。
             */
            if (selectedBroadcastType.contains("3") && audioManager.ringerMode == AudioManager.RINGER_MODE_VIBRATE) {
                vibrate(array)
            }
        }

    }

    private fun vibrate(array: LongArray) {
        vibrator.vibrate(
            VibrationEffect.createWaveform(
                array,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
        )
    }

    fun cancel() {
        vibrator.cancel()
    }

    fun hasVibrator(): Boolean = vibrator.hasVibrator()

}