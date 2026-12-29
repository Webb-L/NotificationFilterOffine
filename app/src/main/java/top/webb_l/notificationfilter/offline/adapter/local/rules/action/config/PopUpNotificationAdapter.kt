package top.webb_l.notificationfilter.offline.adapter.local.rules.action.config

import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.flow.MutableStateFlow
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.rule.action.ClickPendingIntent
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.PopUpEventViewModel

class PopUpNotificationAdapter : RecyclerView.Adapter<PopUpNotificationAdapter.ViewHolder>(),
    ClickPendingIntent {
    val notifications = mutableListOf<PopUpEventViewModel>()
    val popupState = MutableStateFlow(notifications.size)


    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder = ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_popup_notification, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val view = holder.itemView
        val context = view.context
        try {
            val popupViewModel = notifications[position]
            val sbn = popupViewModel.statusBarNotification
            val title = popupViewModel.title
            val subtitle = popupViewModel.subtitle
            val content = popupViewModel.content
            val applicationUtils = ApplicationUtils(context, popupViewModel.packageName)

            view.findViewById<ImageButton>(R.id.icon)
                .setImageDrawable(sbn.notification.getLargeIcon()?.loadDrawable(context)
                    ?: applicationUtils.getLogo())

            view.findViewById<TextView>(R.id.name).text = applicationUtils.getName()

            /**
             * 初始化内容。
             */
            view.findViewById<TextView>(R.id.title).apply {
                text = title
                visibility = if (TextUtils.isEmpty(title)) View.GONE else View.VISIBLE
            }
            view.findViewById<TextView>(R.id.subtitle).apply {
                text = subtitle
                visibility = if (subtitle.isEmpty()) View.GONE else View.VISIBLE
            }
            view.findViewById<TextView>(R.id.content).apply {
                text = content
                visibility = if (TextUtils.isEmpty(content)) View.GONE else View.VISIBLE
            }

            view.findViewById<ImageButton>(R.id.clear).setOnClickListener {
                removeNotification(popupViewModel, position)
            }
            view.rootView.setOnClickListener {
                try {
                    clickPendingIntent(sbn.notification)
                } catch (e: Exception) {
                    context.startActivity(
                        context.packageManager.getLaunchIntentForPackage(
                            popupViewModel.packageName
                        )
                    )
                    Log.e("PopUpNotificationAdapter", "onBindViewHolder: ")
                }
                removeNotification(popupViewModel, position)
            }

            if (sbn.notification != null && sbn.notification.actions != null) {
                for (action in sbn.notification.actions) {
                    view.findViewById<LinearLayout>(R.id.buttonGroup)
                        .addView(
                            MaterialButton(
                                view.context,
                                null,
                                R.attr.materialButtonStyle
                            ).apply {
                                layoutParams = RelativeLayout.LayoutParams(
                                    RelativeLayout.LayoutParams.WRAP_CONTENT,
                                    RelativeLayout.LayoutParams.WRAP_CONTENT
                                ).apply {
                                    setMargins(0, 0, 16, 0)
                                }
                                text = action.title
                                setOnClickListener {
                                    try {
                                        action.actionIntent.send()
                                    } catch (e: Exception) {
                                        context.startActivity(
                                            context.packageManager.getLaunchIntentForPackage(
                                                popupViewModel.packageName
                                            )
                                        )
                                    }
                                }
                            })
                }
            }
        } catch (e: Exception) {
            notifyItemRemoved(position)
        }
    }

    /**
     * 删除通知。
     * @param viewModel PopUpEventViewModel
     * @param position Int
     */
    private fun removeNotification(
        viewModel: PopUpEventViewModel,
        position: Int
    ) {
        notifications.remove(viewModel)
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, itemCount)
        popupState.value = itemCount
    }

    override fun getItemCount(): Int = notifications.size
}