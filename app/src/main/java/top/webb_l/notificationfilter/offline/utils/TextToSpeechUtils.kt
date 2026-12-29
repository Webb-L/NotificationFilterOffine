package top.webb_l.notificationfilter.offline.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Toast
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.MyApplication.Companion.vibratorUtils
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService

class TextToSpeechUtils(private val context: Context) {
    private val volumeChangedReceiver = VolumeChangedReceiver()
    private val textToSpeech = TextToSpeech(context) {
        if (it == TextToSpeech.ERROR) {
            Toast.makeText(context, "TTS无法使用", Toast.LENGTH_SHORT).show()
        }
    }
    private val audioManager by lazy {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    private val settingConfig = sharedPreferenceUtils.shared

    init {
        // 注册设备音量变化监听
        val intentFilter = IntentFilter()
        intentFilter.addAction("android.media.VOLUME_CHANGED_ACTION")
        context.registerReceiver(volumeChangedReceiver, intentFilter)
    }

    fun speakString(scenes: List<Int>, text: String): Int {
        return if (scenes.isNotEmpty()) {
            // 判断用户是否设置所有模式。
            if (scenes.size >= 3) {
                textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
                Log.e("TAG", "speakString: ")
            }
            // 先判断用户设置播报模式是否等于1并且获取设备模式是否勿扰模式。
            if (scenes.contains(0) && Settings.Global.getInt(
                    context.contentResolver,
                    "zen_mode"
                ) > 0
            ) {
                textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
            }
            // 先判断用户设置播报模式是否等于2并且获取设备模式是否静音模式。
            if (scenes.contains(1) && audioManager.ringerMode == AudioManager.RINGER_MODE_SILENT && Settings.Global.getInt(
                    context.contentResolver,
                    "zen_mode"
                ) == 0
            ) {
                textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
            }
            // 先判断用户设置播报模式是否等于3并且获取设备模式是否震动模式。
            if (scenes.contains(2) && audioManager.ringerMode == AudioManager.RINGER_MODE_VIBRATE) {
                textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
            }
            TextToSpeech.ERROR
        } else {
            TextToSpeech.ERROR
        }
    }

    /**
     * 停止通知播报
     *
     * @return Int
     */
    fun stop() = textToSpeech.stop()

    /**
     * 释放文本转语音资源。
     */
    fun shutdown() {
        textToSpeech.shutdown()
        try {
            context.unregisterReceiver(volumeChangedReceiver)
        } catch (_: Exception) {
        }
    }

    /**
     * 监听用户切换音量状态，如果通知播放更好在播放内容就停止播报，如果需要取消该功能需要在设置->过滤规则->通知播报->音量改变就取消播报通知。
     */
    inner class VolumeChangedReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val cancelBroadcastState = settingConfig.getBoolean(
                "cancel_broadcast_notification",
                true
            )
            val cancelCustomRingtone = settingConfig.getBoolean("cancel_custom_ringtone", true)
            val cancelCustomVibration = settingConfig.getBoolean("cancel_custom_vibration", true)
            if (intent.action.equals("android.media.VOLUME_CHANGED_ACTION")) {
                if (textToSpeech.isSpeaking && cancelBroadcastState) {
                    textToSpeech.stop()
                }

                if (FilterNotificationListenerService.playRingtoneBinder.isPlaying() && cancelCustomRingtone) {
                    FilterNotificationListenerService.playRingtoneBinder.stop()
                }

                if (vibratorUtils.hasVibrator() && cancelCustomVibration) {
                    vibratorUtils.cancel()
                }
            }
        }
    }
}