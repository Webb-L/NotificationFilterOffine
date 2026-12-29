package top.webb_l.notificationfilter.offline.data.export_and_import

import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.extensions.toSaveString
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleBarrageActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleBroadcastActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleClickButtonActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleClickNotificationActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleCopyActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleEasyShareActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleFixedActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleOpenAppActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleOpenWidgetActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RulePopupActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleRemoveActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleRingtoneActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleSaveActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleShareActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleShareToAppActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleStartShortcutActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleTipActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleToastActionConfigModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleVibrationActionConfigModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleEasyShareActionConfigViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleOpenAppActionConfigViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleStartShortcutActionConfigViewModel


data class RuleRemoveData(
    val fixed: Boolean = false,
    val hour: Int = 0,
    val minute: Int = 0,
    val second: Int = 0,
    val repeat: Boolean = false,
    val repeatHour: Int = 0,
    val repeatMinute: Int = 0,
    val before: Boolean = false,
) {
    /**
     * RuleRemoveData To RuleRemoveActionConfigModel
     * @param rUid String
     * @return RuleRemoveActionConfigModel
     */
    fun toModel(rUid: String): RuleRemoveActionConfigModel =
        RuleRemoveActionConfigModel(
            rUid = rUid,
            hour = try {
                hour
            } catch (e: Exception) {
                0
            },
            minute = try {
                minute
            } catch (e: Exception) {
                0
            },
            second = try {
                second
            } catch (e: Exception) {
                0
            },
            isRepeat = try {
                repeat
            } catch (e: Exception) {
                false
            },
            repeatHour = try {
                repeatHour
            } catch (e: Exception) {
                0
            },
            repeatMinute = try {
                repeatMinute
            } catch (e: Exception) {
                0
            },
            isBefore = try {
                before
            } catch (e: Exception) {
                false
            },
            isFixed = try {
                fixed
            } catch (e: Exception) {
                false
            }
        )
}

data class RuleShareData(
    val title: String = MyApplication.ruleOutputTitleVariable,
    val subtitle: String = MyApplication.ruleOutputSubTitleVariable,
    val content: String = MyApplication.ruleOutputContentVariable,
    val type: Int = 1,
    val second: Int = 5,
    val followType: Int = 0,
) {
    /**
     * RuleShareData To RuleShareActionConfigModel
     * @param rUid String
     * @return RuleShareActionConfigModel
     */
    fun toModel(rUid: String): RuleShareActionConfigModel =
        RuleShareActionConfigModel(
            rUid = rUid,
            title = try {
                title.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputTitleVariable
            },
            subtitle = try {
                subtitle.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputSubTitleVariable
            },
            content = try {
                content.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputContentVariable
            },
            type = try {
                type
            } catch (e: Exception) {
                1
            },
            second = try {
                second
            } catch (e: Exception) {
                5
            },
            followType = try {
                followType
            } catch (e: Exception) {
                0
            }
        )
}

data class RuleClickData(
    val time: Int = 0,
    val tip: Boolean = false,
    val suspendedTip: Boolean = false,
    val tipText: String = "\$app",
) {
    /**
     * RuleClickData To RuleClickNotificationActionConfigModel
     * @param rUid String
     * @return RuleClickNotificationActionConfigModel
     */
    fun toModel(rUid: String): RuleClickNotificationActionConfigModel =
        RuleClickNotificationActionConfigModel(
            rUid = rUid,
            time = time,
            tip = try {
                tip
            } catch (_: Exception) {
                false
            },
            suspendedTip = try {
                suspendedTip
            } catch (_: Exception) {
                false
            },
            tipText = try {
                tipText
            } catch (_: Exception) {
                "\$app"
            }
        )
}

data class RuleFixedData(
    var title: String = MyApplication.ruleOutputTitleVariable,
    val subtitle: String = MyApplication.ruleOutputSubTitleVariable,
    var content: String = MyApplication.ruleOutputContentVariable,
    val channel: String = "fixed_default",
) {
    /**
     * RuleFixedData To RuleFixedActionConfigModel
     * @param rUid String
     * @return RuleFixedActionConfigModel
     */
    fun toModel(rUid: String): RuleFixedActionConfigModel =
        RuleFixedActionConfigModel(
            rUid = rUid,
            title = try {
                title.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputTitleVariable
            },
            subtitle = try {
                subtitle.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputSubTitleVariable
            },
            content = try {
                content.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputContentVariable
            },
            channel = try {
                channel.ifEmpty { "fixed_default" }
            } catch (e: Exception) {
                "fixed_default"
            }
        )
}

data class RuleTipData(
    var title: String = MyApplication.ruleOutputTitleVariable,
    val subtitle: String = MyApplication.ruleOutputSubTitleVariable,
    var content: String = MyApplication.ruleOutputContentVariable,
    val channel: String = "tip_default",
) {
    /**
     * RuleTipData To RuleTipActionConfigModel
     * @param rUid String
     * @return RuleTipActionConfigModel
     */
    fun toModel(rUid: String): RuleTipActionConfigModel =
        RuleTipActionConfigModel(
            rUid = rUid,
            title = try {
                title.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputTitleVariable
            },
            subtitle = try {
                subtitle.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputSubTitleVariable
            },
            content = try {
                content.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputContentVariable
            },
            channel = try {
                channel.ifEmpty { "tip_default" }
            } catch (e: Exception) {
                "tip_default"
            }
        )
}

data class RuleCopyData(
    val tip: Boolean = false,
    var text: String = "\$t_all \$s_all \$c_all",
) {
    /**
     * RuleCopyData To RuleCopyActionConfigModel
     * @param rUid String
     * @return RuleCopyActionConfigModel
     */
    fun toModel(rUid: String): RuleCopyActionConfigModel =
        RuleCopyActionConfigModel(
            rUid = rUid,
            tip = try {
                tip
            } catch (e: Exception) {
                false
            },
            text = try {
                text.ifEmpty { "\$t_all \$s_all \$c_all" }
            } catch (_: Exception) {
                "\$t_all \$s_all \$c_all"
            },
        )
}

data class RuleButtonData(
    val time: Int = 0,
    val buttonGroup: List<String> = listOf(),
    val tip: Boolean = false,
    val suspendedTip: Boolean = false,
    val tipText: String = "\$button",
) {
    /**
     * RuleButtonData To RuleClickButtonActionConfigModel
     * @param rUid String
     * @return RuleClickButtonActionConfigModel
     */
    fun toModel(rUid: String): RuleClickButtonActionConfigModel =
        RuleClickButtonActionConfigModel(
            rUid = rUid,
            time = try {
                time
            } catch (e: Exception) {
                0
            },
            buttons = buttonGroup.toString().substring(1, buttonGroup.toString().length - 1),
            tip = try {
                tip
            } catch (e: Exception) {
                false
            },
            suspendedTip = try {
                suspendedTip
            } catch (e: Exception) {
                false
            },
            tipText = try {
                tipText.ifEmpty { "\$button" }
            } catch (_: Exception) {
                "\$button"
            }
        )
}

data class RulePageData(
    val name: String,
    val packageName: String,
    val activity: String,
    val data: String,
    val action: String,
    val type: String,
    val flags: Set<Int>,
    val config: String,
) {
    fun toModel(rUid: String): RuleOpenAppActionConfigModel =
        RuleOpenAppActionConfigModel(
            rUid = rUid,
            name = name,
            packageName = packageName,
            activity = activity,
            data = data,
            action = action,
            type = type,
            flags = flags.toSaveString(),
            config = config
        )

    fun toViewModel(isEnabled: Boolean) = RuleOpenAppActionConfigViewModel(
        label = try {
            this@RulePageData.name.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        action = try {
            this@RulePageData.action.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        activity = try {
            this@RulePageData.activity.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        data = try {
            this@RulePageData.data.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        flags = try {
            this@RulePageData.flags.toList()
        } catch (_: Exception) {
            listOf()
        },
        packageName = try {
            this@RulePageData.packageName.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        type = try {
            this@RulePageData.type.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        config = try {
            this@RulePageData.config.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        isEnabled = isEnabled
    )
}

data class RuleBroadcastData(
    var scenes: List<Int> = listOf(0, 1, 2),
    var text: String = "\$t_all \$s_all \$c_all"
) {
    /**
     * RuleBroadcastData To RuleBroadcastActionConfigModel
     * @param rUid String
     * @return RuleBroadcastActionConfigModel
     */
    fun toModel(rUid: String): RuleBroadcastActionConfigModel =
        RuleBroadcastActionConfigModel(
            rUid = rUid,
            scenes = scenes.toString().substring(1, scenes.toString().length - 1),
            text = try {
                text.ifEmpty { "\$t_all \$s_all \$c_all" }
            } catch (e: Exception) {
                "\$t_all \$s_all \$c_all"
            }
        )
}

data class RuleBarrageData(
    val position: Int = 0,
    val speed: Int = 5,
    val time: Int = 2,
    var title: String = MyApplication.ruleOutputTitleVariable,
    val subtitle: String = MyApplication.ruleOutputSubTitleVariable,
    var content: String = MyApplication.ruleOutputContentVariable,
    var style: RuleBarrageActionConfigModel.RuleBarrageStyle = RuleBarrageActionConfigModel.RuleBarrageStyle(
        background = RuleBarrageActionConfigModel.RuleBarrageStyle.RuleBarrageBackgroundStyle()
    )
) {
    /**
     * RuleBarrageData To RuleBarrageActionConfigModel
     * @param rUid String
     * @return RuleBarrageActionConfigModel
     */
    fun toModel(rUid: String): RuleBarrageActionConfigModel =
        RuleBarrageActionConfigModel(
            rUid = rUid,
            position = try {
                position
            } catch (e: Exception) {
                0
            },
            speed = try {
                speed
            } catch (e: Exception) {
                5
            },
            time = try {
                time
            } catch (e: Exception) {
                2
            },
            title = try {
                title.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputTitleVariable
            },
            subtitle = try {
                subtitle.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputSubTitleVariable
            },
            content = try {
                content.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputContentVariable
            },
            style = Gson().toJson(style)
        )
}

data class RuleRingtoneData(
    val scenes: List<Int>,
    var path: String,
    val playCount: Int
) {
    /**
     * CustomRingtoneData To RuleRingtoneActionConfigModel
     * @param rUid String
     * @return RuleRingtoneActionConfigModel
     */
    fun toModel(rUid: String): RuleRingtoneActionConfigModel =
        RuleRingtoneActionConfigModel(
            rUid = rUid,
            scenes = scenes.toString().substring(1, scenes.toString().length - 1),
            path = try {
                path.ifEmpty { "" }
            } catch (_: Exception) {
                ""
            },
            playCount = try {
                playCount
            } catch (e: Exception) {
                1
            }
        )
}

data class RuleVibrationData(
    val scenes: List<Int>,
    val times: String = "0",
    val count: Int,
) {
    /**
     * CustomVibrationData To RuleVibrationActionConfigModel
     * @param rUid String
     * @return RuleVibrationActionConfigModel
     */
    fun toModel(rUid: String): RuleVibrationActionConfigModel =
        RuleVibrationActionConfigModel(
            rUid = rUid,
            scenes = scenes.toString().substring(1, scenes.toString().length - 1),
            times = try {
                times.ifEmpty { "" }
            } catch (_: Exception) {
                ""
            },
            count = try {
                count
            } catch (e: Exception) {
                1
            }
        )
}

data class RuleAppData(
    val packageName: String,
    val shareConfig: String,
    val uriAuthority: String,
    val sharePath: String
) {
    /**
     * RuleAppData To RuleShareToAppActionConfigModel
     * @param rUid String
     * @return RuleShareToAppActionConfigModel
     */
    fun toModel(rUid: String): RuleShareToAppActionConfigModel =
        RuleShareToAppActionConfigModel(
            rUid = rUid,
            packageName = try {
                packageName.ifEmpty { "" }
            } catch (_: Exception) {
                ""
            },
            uriAuthority = try {
                uriAuthority.ifEmpty { "" }
            } catch (_: Exception) {
                ""
            },
            sharePath = try {
                sharePath.ifEmpty { "" }
            } catch (_: Exception) {
                ""
            },
            shareConfig = shareConfig
        )
}

data class RulePopupData(
    var title: String = MyApplication.ruleOutputTitleVariable,
    val subtitle: String = MyApplication.ruleOutputSubTitleVariable,
    var content: String = MyApplication.ruleOutputContentVariable,
) {
    /**
     * RulePopupData To RulePopupActionConfigModel
     * @param rUid String
     * @return RulePopupActionConfigModel
     */
    fun toModel(rUid: String): RulePopupActionConfigModel =
        RulePopupActionConfigModel(
            rUid = rUid,
            title = try {
                title.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputTitleVariable
            },
            subtitle = try {
                subtitle.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputSubTitleVariable
            },
            content = try {
                content.ifEmpty { MyApplication.ruleOutputTitleVariable }
            } catch (e: Exception) {
                MyApplication.ruleOutputContentVariable
            },
        )
}

data class RuleEasyData(
    val label: String,
    val packageName: String,
    val activity: String,
    val text: String,
    var config: String,
) {
    fun toModel(rUid: String): RuleEasyShareActionConfigModel =
        RuleEasyShareActionConfigModel(
            rUid = rUid,
            label = label,
            packageName = packageName,
            activity = activity,
            text = text,
            config = config
        )

    suspend fun toViewModel(isEnabled: Boolean) = RuleEasyShareActionConfigViewModel(
        label = try {
            this@RuleEasyData.label.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        packageName = try {
            this@RuleEasyData.packageName.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        activity = try {
            this@RuleEasyData.activity.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        text = MutableStateFlow(this@RuleEasyData.text),
        config = try {
            this@RuleEasyData.config.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        packageModel = packageDataBaseDao.packageDao.queryPackageByPackageName(this@RuleEasyData.packageName)
            ?: PackageModel(name = "", packageName = "", channels = ""),
        isEnabled = isEnabled
    )
}


data class RuleShortcutData(
    val label: String,
    val action: String,
    val categories: Set<String>,
    val activity: String,
    val data: String,
    val flags: Set<Int>,
    val packageName: String,
    val type: String,
    var config: String
) {
    fun toModel(rUid: String): RuleStartShortcutActionConfigModel =
        RuleStartShortcutActionConfigModel(
            rUid = rUid,
            label = label,
            action = action,
            categories = categories.toSaveString(),
            activity = activity,
            data = data,
            flags = flags.toSaveString(),
            packageName = packageName,
            type = type,
            config = config
        )

    fun toViewModel(isEnabled: Boolean) = RuleStartShortcutActionConfigViewModel(
        label = try {
            this@RuleShortcutData.label.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        action = try {
            this@RuleShortcutData.action.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        categories = try {
            this@RuleShortcutData.categories
        } catch (_: Exception) {
            setOf()
        },
        activity = try {
            this@RuleShortcutData.activity.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        data = try {
            this@RuleShortcutData.data.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        flags = try {
            this@RuleShortcutData.flags.toList()
        } catch (_: Exception) {
            listOf()
        },
        packageName = try {
            this@RuleShortcutData.packageName.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        type = try {
            this@RuleShortcutData.type.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        config = try {
            this@RuleShortcutData.config.ifEmpty { "" }
        } catch (_: Exception) {
            ""
        },
        isEnabled = isEnabled
    )
}


data class RuleSaveData(
    var location: Int = 0,
    val config: String = "",
) {
    /**
     * RuleSaveData To RuleSaveActionConfigModel
     * @param rUid String
     * @return RuleSaveActionConfigModel
     */
    fun toModel(rUid: String): RuleSaveActionConfigModel =
        RuleSaveActionConfigModel(
            rUid = rUid,
            location = try {
                location
            } catch (e: Exception) {
                0
            },
            config = try {
                config.ifEmpty { "" }
            } catch (e: Exception) {
                ""
            }
        )
}


data class RuleToastData(
    var text: String = "\$t_all \$s_all \$c_all",
) {
    /**
     * RuleToastData To RuleToastActionConfigModel
     * @param rUid String
     * @return RuleToastActionConfigModel
     */
    fun toModel(rUid: String): RuleToastActionConfigModel =
        RuleToastActionConfigModel(
            rUid = rUid,
            text = try {
                text.ifEmpty { "\$t_all \$s_all \$c_all" }
            } catch (e: Exception) {
                "\$t_all \$s_all \$c_all"
            },
        )
}

data class RuleOpenWidgetData(
    var displayType: Int = 0,
    var locationType: Int = 5,
    var alpha: Int = 100,
    var width: Int = 300,
    var height: Int = 300,
    var x: Int = 0,
    var y: Int = 0,
    var widgetId: Int = 0,
    var packageName: String = "",
    var className: String = "",
) {
    /**
     * RuleOpenWidgetData To RuleOpenWidgetActionConfigModel
     * @param rUid String
     * @return RuleOpenWidgetActionConfigModel
     */
    fun toModel(rUid: String): RuleOpenWidgetActionConfigModel =
        RuleOpenWidgetActionConfigModel(
            rUid = rUid,
            displayType = try {
                this.displayType
            } catch (_: Exception) {
                0
            },
            locationType = try {
                this.locationType
            } catch (_: Exception) {
                5
            },
            alpha = try {
                this.alpha
            } catch (_: Exception) {
                100
            },
            width = try {
                this.width
            } catch (_: Exception) {
                300
            },
            height = try {
                this.height
            } catch (_: Exception) {
                300
            },
            x = try {
                this.x
            } catch (_: Exception) {
                0
            },
            y = try {
                this.y
            } catch (_: Exception) {
                0
            },
            widgetId = try {
                this.widgetId
            } catch (_: Exception) {
                0
            },
            packageName = try {
                this.packageName
            } catch (_: Exception) {
                ""
            },
            className = try {
                this.className
            } catch (_: Exception) {
                ""
            }
        )
}