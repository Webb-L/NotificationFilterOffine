package top.webb_l.notificationfilter.offline.ui.activity.local.notifications.channel

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.core.widget.addTextChangedListener
import androidx.databinding.DataBindingUtil
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ActivityChannelEditBinding
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity

class ChannelEditActivity : BaseActivity() {
    private var importance: Int? = null
    private var lockscreen: Int? = null
    private lateinit var notificationChannel: NotificationChannel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val binding = DataBindingUtil.setContentView<ActivityChannelEditBinding>(
            this,
            R.layout.activity_channel_edit
        )

        binding.toolbar.setNavigationOnClickListener { finish() }

        val id = intent.getStringExtra("id") ?: ""
        var channelType = intent.getStringExtra("channelType") ?: "tip"
        binding.toolbar.setTitle(
            if (id.isEmpty())
                R.string.create_notification_channel
            else
                R.string.edit_notification_channel
        )

        val lockscreenItems = arrayOf(
            getString(R.string.channel_visibility_public),
            getString(R.string.channel_visibility_private),
            getString(R.string.channel_visibility_secret),
        )
        val importanceItems = arrayOf(
            getString(R.string.urgent),
            getString(R.string.high),
            getString(R.string.middle),
            getString(R.string.low)
        )
        val importances = arrayOf(
            NotificationManager.IMPORTANCE_HIGH,
            NotificationManager.IMPORTANCE_DEFAULT,
            NotificationManager.IMPORTANCE_LOW,
            NotificationManager.IMPORTANCE_MIN,
        )
        val lockscreens = arrayOf(
            NotificationCompat.VISIBILITY_PUBLIC,
            NotificationCompat.VISIBILITY_PRIVATE,
            NotificationCompat.VISIBILITY_SECRET,
        )


        binding.name.isCheckNull()
        binding.channel.isCheckNull()
        binding.lockscreen.isCheckNull()
        binding.importance.isCheckNull()

        (binding.lockscreen.editText as? MaterialAutoCompleteTextView)?.apply {
            setSimpleItems(lockscreenItems)

            setOnItemClickListener { _, _, position, _ ->
                lockscreen = lockscreens[position]
            }
        }


        (binding.importance.editText as? MaterialAutoCompleteTextView)?.apply {
            val itemDescriptions = arrayOf(
                getString(R.string.urgent_description),
                getString(R.string.high_description),
                getString(R.string.middle_description),
                getString(R.string.low_description)
            )

            setSimpleItems(importanceItems)
            setOnItemClickListener { _, _, position, _ ->
                binding.importance.helperText = itemDescriptions[position]
                importance = importances[position]
            }
        }

        if (id.isNotEmpty()) {
            notificationChannel = notificationManager.getNotificationChannel(id)
            if (notificationChannel.id.contains("tip_")) {
                channelType = "tip"
            }
            if (notificationChannel.id.contains("fixed_")) {
                channelType = "fixed"
            }
            binding.name.editText?.setText(
                notificationChannel.name.toString()
                    .replace(" - ${getString(R.string.tip_notification)}", "")
                    .replace(" - ${getString(R.string.fixed_notification)}", "")
            )
            binding.description.editText?.setText(notificationChannel.description)
            binding.channel.apply {
                isEnabled = false
                editText?.setText(notificationChannel.id.replace("tip_", "").replace("fixed_", ""))
            }

//            val lockscreenIndex = lockscreens.indexOf(
//                notificationChannel.lockscreenVisibility
//            )
//            (binding.lockscreen.editText as? MaterialAutoCompleteTextView)?.setText(
//                if (lockscreenIndex != -1) lockscreenItems[lockscreenIndex] else ""
//            )

            val importanceIndex = importances.indexOf(
                notificationChannel.importance
            )
            (binding.importance.editText as? MaterialAutoCompleteTextView)?.setText(
                if (importanceIndex != -1) importanceItems[importanceIndex] else "", false
            )

            binding.light.isChecked = notificationChannel.shouldShowLights()
            binding.vibration.isChecked = notificationChannel.shouldVibrate()
            binding.badge.isChecked = notificationChannel.canShowBadge()
            binding.bypassDnd.isChecked = notificationChannel.canBypassDnd()
        }

        binding.save.setOnClickListener {
            binding.name.isNull()
            binding.channel.isNull()
            binding.lockscreen.isNull()
            binding.importance.isNull()

            if (
                binding.name.isErrorEnabled ||
                binding.channel.isErrorEnabled ||
                binding.lockscreen.isErrorEnabled ||
                binding.importance.isErrorEnabled
            ) return@setOnClickListener


            val channelName = "${binding.name.getContent()} - ${
                if (channelType == "tip")
                    getString(R.string.tip_notification)
                else
                    getString(R.string.fixed_notification)
            }"
            val channelId = channelType + "_${binding.channel.getContent()}"

            if (id.isEmpty()) {
                val censorName = notificationManager.notificationChannels.filter {
                    it.name == channelName
                }
                // 检查通知渠道名称是否存在。
                if (censorName.isNotEmpty()) {
                    binding.name.apply {
                        isErrorEnabled = true
                        error = getString(R.string.exist_tip)
                    }
                    return@setOnClickListener
                } else {
                    binding.name.apply {
                        isErrorEnabled = false
                        error = ""
                    }
                }

                val censorChannel = notificationManager.notificationChannels.filter {
                    it.id == channelId
                }
                // 检查通知渠道ID是否存在。
                if (censorChannel.isNotEmpty()) {
                    binding.channel.apply {
                        isErrorEnabled = true
                        error = getString(R.string.exist_tip)
                    }
                    return@setOnClickListener
                } else {
                    binding.channel.apply {
                        isErrorEnabled = false
                        error = ""
                    }
                }
            }

            try {
                notificationManager.createNotificationChannel(NotificationChannel(
                    channelId,
                    channelName,
                    importance ?: NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = binding.description.getContent()
                    lockscreenVisibility = lockscreen ?: NotificationCompat.VISIBILITY_PUBLIC
                    enableLights(binding.light.isChecked)
                    enableVibration(binding.vibration.isChecked)
                    setShowBadge(binding.badge.isChecked)
                    setBypassDnd(binding.bypassDnd.isChecked)
                })

                Snackbar.make(it, R.string.save_success, Snackbar.LENGTH_SHORT)
                    .setAnchorView(it)
                    .show()

                finish()
            } catch (e: Exception) {
                Snackbar.make(it, R.string.save_failed, Snackbar.LENGTH_SHORT)
                    .setAnchorView(it)
                    .show()
            }
        }
    }

    private fun TextInputLayout.isCheckNull() {
        editText?.addTextChangedListener {
            isErrorEnabled = if (it.toString().isEmpty()) {
                error = getString(R.string.not_null)
                true
            } else {
                error = ""
                false
            }
        }
    }

    private fun TextInputLayout.isNull() {
        isErrorEnabled = if (editText?.editableText.toString().isEmpty()) {
            error = getString(R.string.not_null)
            true
        } else {
            error = ""
            false
        }
    }

    private fun TextInputLayout.getContent(): String = editText?.editableText.toString()
}