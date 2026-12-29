package top.webb_l.notificationfilter.offline.data

import top.webb_l.notificationfilter.offline.R

object RuleEventData {
    const val NONE: Short = -1
    const val REMOVE_NOTIFICATION: Short = 0
    const val SHARE_NOTIFICATION: Short = 1
    const val CLICKED_NOTIFICATION: Short = 2
    const val END_RULES: Short = 3
    const val FIXED_NOTIFICATION: Short = 4
    const val TIP_NOTIFICATION: Short = 5
    const val COPY_NOTIFICATION: Short = 6
    const val CLICKED_NOTIFICATION_BUTTON: Short = 7
    const val OPEN_PAGES: Short = 8
    const val BROADCAST_NOTIFICATION: Short = 9
    const val BARRAGE_NOTIFICATION: Short = 10
    const val CUSTOM_RINGTONE: Short = 11
    const val CUSTOM_VIBRATION: Short = 12
    const val SHARE_TO_APP: Short = 13
    // 编号 14 属于旧版的服务器转发动作，不能复用或调整后续动作的编号。
    const val POPUP_NOTIFICATION: Short = 15
    const val EASY_SHARE: Short = 16
    const val START_SHORTCUT: Short = 17
    const val SAVE_NOTIFICATION: Short = 18
    const val TOAST_NOTIFICATION: Short = 19
    const val PICTURE_IN_PICTURE_NOTIFICATION: Short = 20
    const val WIDGET_NOTIFICATION: Short = 21
    const val OPEN_WIDGET: Short = 22

    val eventList = listOf(
        REMOVE_NOTIFICATION,
        SHARE_NOTIFICATION,
        CLICKED_NOTIFICATION,
        END_RULES,
        FIXED_NOTIFICATION,
        TIP_NOTIFICATION,
        COPY_NOTIFICATION,
        CLICKED_NOTIFICATION_BUTTON,
        OPEN_PAGES,
        BROADCAST_NOTIFICATION,
        BARRAGE_NOTIFICATION,
        CUSTOM_RINGTONE,
        CUSTOM_VIBRATION,
        SHARE_TO_APP,
        POPUP_NOTIFICATION,
        EASY_SHARE,
        START_SHORTCUT,
        SAVE_NOTIFICATION,
        TOAST_NOTIFICATION,
//        PICTURE_IN_PICTURE_NOTIFICATION,
//        WIDGET_NOTIFICATION,
        OPEN_WIDGET,
    )
    val eventValue = eventList.toMutableList().apply {
        add(0, NONE)
    }.toList()
    fun localEvents(events: List<Short>): List<Short> =
        events.filter { it in eventList }.ifEmpty { listOf(NONE) }

    val eventIcon =
        listOf(
            R.drawable.ic_baseline_delete_outline,
            R.drawable.ic_baseline_ios_share,
            R.drawable.ic_baseline_ads_click,
            R.drawable.ic_baseline_block,
            R.drawable.ic_baseline_vertical_align_top,
            R.drawable.ic_baseline_tips_and_updates,
            R.drawable.ic_baseline_content_copy,
            R.drawable.ic_baseline_smart_button,
            R.drawable.ic_baseline_apps,
            R.drawable.ic_baseline_volume_up,
            R.drawable.ic_baseline_subtitles,
            R.drawable.ic_baseline_music_note,
            R.drawable.ic_baseline_vibration,
            R.drawable.ic_baseline_web_asset,
            R.drawable.ic_baseline_dynamic_feed,
            R.drawable.ic_baseline_mobile_screen_share,
            R.drawable.ic_baseline_app_shortcut,
            R.drawable.ic_baseline_save,
            R.drawable.ic_baseline_call_to_action,
//            R.drawable.ic_baseline_widgets,
//            R.drawable.ic_baseline_widgets,
            R.drawable.ic_baseline_widgets,
        )

    val eventKeyIcon = eventIcon.toMutableList().apply {
        add(0, R.drawable.ic_baseline_error_outline)
    }.toList()

    val eventName =
        listOf(
            R.string.remove_notification,
            R.string.share_notification,
            R.string.auto_clicked_notification,
            R.string.rules_end,
            R.string.convert_to_fixed_notification,
            R.string.convert_to_notification,
            R.string.copy_notification,
            R.string.auto_clicked_notification_button,
            R.string.open_page,
            R.string.broadcast_notification,
            R.string.barrage_notification,
            R.string.custom_ringtone,
            R.string.custom_vibration,
            R.string.share_to_app,
            R.string.popup_notification,
            R.string.easy_sharing,
            R.string.open_shortcut,
            R.string.save_notification_action,
            R.string.toast_notification_action,
//            R.string.picture_in_picture_notification_action,
//            R.string.widget_notification_action,
            R.string.open_widget_action,
        )

    val ruleBroadcastMode = setOf(
        SHARE_NOTIFICATION,
        FIXED_NOTIFICATION,
        TIP_NOTIFICATION,
        COPY_NOTIFICATION,
        BARRAGE_NOTIFICATION,
        POPUP_NOTIFICATION,
        TOAST_NOTIFICATION,
    )

    val eventKey = eventName.toMutableList().apply {
        add(0, R.string.is_null)
    }.toList()

}
