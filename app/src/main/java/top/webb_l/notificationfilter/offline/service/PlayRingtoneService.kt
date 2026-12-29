package top.webb_l.notificationfilter.offline.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Binder
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleRingtoneData

/**
 * 播放自定义铃声。
 */
class PlayRingtoneService : Service() {
    private var mediaPlayer: MediaPlayer? = null
    private var stopPlay: Boolean = false
    private val settingConfig = MyApplication.sharedPreferenceUtils.shared
    private val audioManager by lazy {
        getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    inner class PlayRingtoneBinder : Binder() {
        fun setDataSource(ringtone: RuleRingtoneData) {
            if (ringtone.scenes.isNotEmpty()) {
                // 判断用户是否设置所有模式。
                if (ringtone.scenes.size >= 3) {
                    playRingtone(ringtone)
                }
                // 先判断用户设置铃声模式是否等于1并且获取设备模式是否勿扰模式。
                if (ringtone.scenes.contains(0) && Settings.Global.getInt(
                        contentResolver,
                        "zen_mode"
                    ) > 0
                ) {
                    playRingtone(ringtone)
                }
                // 先判断用户设置铃声模式是否等于2并且获取设备模式是否静音模式。
                if (ringtone.scenes.contains(1) && audioManager.ringerMode == AudioManager.RINGER_MODE_SILENT && Settings.Global.getInt(
                        contentResolver,
                        "zen_mode"
                    ) == 0
                ) {
                    playRingtone(ringtone)
                }
                // 先判断用户设置铃声模式是否等于3并且获取设备模式是否震动模式。
                if (ringtone.scenes.contains(2) && audioManager.ringerMode == AudioManager.RINGER_MODE_VIBRATE) {
                    playRingtone(ringtone)
                }
            }
        }

        /**
         * 播放铃声。
         * @param ringtone RuleRingtoneData
         */
        private fun playRingtone(ringtone: RuleRingtoneData) {
            var playCount = if (ringtone.playCount == 0) settingConfig.getInt(
                "custom_ringtone_play_times",
                0
            ) else ringtone.playCount

            /**
             * 获取用户设置的类型音量。
             */
            val type = when (settingConfig.getString("custom_ringtone_play_volume", "1")) {
                "0" -> AudioManager.STREAM_ACCESSIBILITY
                "1" -> AudioManager.STREAM_ALARM
                "2" -> AudioManager.STREAM_DTMF
                "3" -> AudioManager.STREAM_MUSIC
                "4" -> AudioManager.STREAM_NOTIFICATION
                "5" -> AudioManager.STREAM_RING
                "6" -> AudioManager.STREAM_SYSTEM
                "7" -> AudioManager.STREAM_VOICE_CALL
                else -> AudioManager.STREAM_SYSTEM
            }

            /**
             * 获取音量。
             */
            val volume = audioManager.getStreamVolume(type)

            stopPlay = false
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer().apply {
                    setVolume(volume.toFloat(), volume.toFloat())
                    setAudioStreamType(type)
                    setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                    setDataSource(ringtone.path)
                    prepareAsync()
                    setOnPreparedListener {
                        it.start()
                    }
                    setOnCompletionListener {
                        /**
                         * 如果播放次数大于1和stopPlay等于false就根据自定的次数播放。
                         * 如果播放次数等于0和stopPlay等于false就根据无限播放。
                         */
                        if (playCount > 1 && !stopPlay) {
                            it.start()
                            playCount--
                        } else if (playCount == 0 && !stopPlay) {
                            it.start()
                        }
                    }
                }
            } else {
                mediaPlayer?.apply {
                    stop()
                    reset()
                    release()
                }
                mediaPlayer = null
                playRingtone(ringtone)
            }
        }

        fun isPlaying(): Boolean = if (mediaPlayer != null) {
            mediaPlayer!!.isPlaying
        } else {
            false
        }

        fun stop() {
            if (mediaPlayer != null) {
                mediaPlayer!!.stop()
                stopPlay = true
            }
        }
    }

    override fun onBind(intent: Intent): IBinder {
        return PlayRingtoneBinder()
    }

    override fun onDestroy() {
        Log.e("TAG", "onServiceConnected: 自定义铃声服务结束")
        if (mediaPlayer != null) {
            if (mediaPlayer!!.isPlaying) {
                mediaPlayer!!.stop()
            }
            mediaPlayer!!.release()
        }
        super.onDestroy()
    }
}