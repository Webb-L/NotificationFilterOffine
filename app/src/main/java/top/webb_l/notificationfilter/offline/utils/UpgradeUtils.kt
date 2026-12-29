package top.webb_l.notificationfilter.offline.utils

import android.annotation.SuppressLint
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.widget.TextView
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.rules.*
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.*

object UpgradeUtils {

    @SuppressLint("SetTextI18n")
    suspend fun upgradeV20(upgradeDescription: TextView) {
        // 更新应用。
        for (packageModel in packageDataBaseDao.packageDao.queryAll()) {
            upgradeDescription.text =
                "${upgradeDescription.context.getString(R.string.package_text)}${packageModel.name}"
            try {
                val packageInfo = upgradeDescription.context.packageManager.getApplicationInfo(
                    packageModel.packageName,
                    PackageManager.GET_CONFIGURATIONS
                )
                packageModel.isSystem = (packageInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            } catch (_: Exception) {
                packageModel.isSystem = false
            }
            packageDataBaseDao.packageDao.updatePackage(packageModel)
        }
        // 更新应用组。
        for (packageGroup in packageDataBaseDao.packageGroupDao.queryAll()) {
            upgradeDescription.text =
                "${upgradeDescription.context.getString(R.string.package_group_text)}${packageGroup.name}"
            for (rule in ruleDataBaseDao.ruleDao.queryListByRuIds(
                packageGroup.getRuIds().toList()
            )) {
                for (packageId in packageGroup.getPackageIds()) {
                    ruleDataBaseDao.ruleWithPackageDao.insert(
                        RuleWithPackageModel(
                            rUid = rule.rUid,
                            packageId = packageId,
                            type = packageGroup.type,
                            packageGroupId = 0
                        )
                    )
                }
                rule.isFixed = packageGroup.isFixed
                rule.isUse = true
                ruleDataBaseDao.ruleDao.update(rule)
            }
        }

    }

    @SuppressLint("SetTextI18n")
    suspend fun upgradeV30(upgradeDescription: TextView) {
        for (ruleModel in ruleDataBaseDao.ruleDao.querySimples()) {
            upgradeDescription.text =
                "${upgradeDescription.context.getString(R.string.rule)}${ruleModel.name}"
            ruleDataBaseDao.ruleSaveActionConfigDao.insert(
                RuleSaveActionConfigModel(
                    rUid = ruleModel.rUid,
                    location = 0,
                )
            )
            ruleDataBaseDao.ruleToastActionConfigDao.insert(
                RuleToastActionConfigModel(
                    rUid = ruleModel.rUid
                )
            )
        }
    }
}