package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.content.DialogInterface
import android.os.Bundle
import androidx.core.widget.addTextChangedListener
import androidx.databinding.DataBindingUtil
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.local.rules.RegexTemplateManageAdapter
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.databinding.ActivityRuleRegexTemplateManageBinding
import top.webb_l.notificationfilter.offline.regexTemplateDataStore
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity

class RuleRegexTemplateManageActivity : BaseActivity() {
    private val regexTemplateManageAdapter by lazy {
        RegexTemplateManageAdapter(regexTemplateDataStore)
    }
    private val binding: ActivityRuleRegexTemplateManageBinding by lazy {
        DataBindingUtil.setContentView(this, R.layout.activity_rule_regex_template_manage)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.recyclerView.apply {
            adapter = regexTemplateManageAdapter
            layoutManager = WrapContentLinearLayoutManager(this@RuleRegexTemplateManageActivity)
        }

        lifecycleScope.launch {
            regexTemplateDataStore.data.collect {
                regexTemplateManageAdapter.regexTemplates.apply {
                    clear()
                    addAll(it.asMap().toList())
                }
                regexTemplateManageAdapter.notifyItemRangeChanged(
                    0,
                    regexTemplateManageAdapter.itemCount
                )
            }
        }

        binding.create.setOnClickListener {
            val alertRuleRegexTemplateMangeBinding =
                layoutInflater.inflate(R.layout.alert_rule_regex_template_manage, null)

            val description =
                alertRuleRegexTemplateMangeBinding.findViewById<TextInputLayout>(R.id.description)
            description.editText?.addTextChangedListener {
                description.apply {
                    error = getString(R.string.not_null)
                    isErrorEnabled = it.toString().trim().isEmpty()
                }
            }
            val regex = alertRuleRegexTemplateMangeBinding.findViewById<TextInputLayout>(R.id.regex)
            regex.editText?.addTextChangedListener {
                regex.apply {
                    error = getString(R.string.not_null)
                    isErrorEnabled = it.toString().trim().isEmpty()
                }
            }

            val dialog = MaterialAlertDialogBuilder(this)
                .setTitle(R.string.create_regex_template)
                .setMessage(getString(R.string.tip_create_regex_template))
                .setView(alertRuleRegexTemplateMangeBinding)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null)
                .create()

            dialog.show()
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val regexDescription = description.editText?.editableText.toString().trim()
                val regexText = regex.editText?.editableText.toString().trim()
                description.apply {
                    error = getString(R.string.not_null)
                    isErrorEnabled = regexText.isEmpty()
                }
                regex.apply {
                    error = getString(R.string.not_null)
                    isErrorEnabled = regexText.isEmpty()
                }

                if (regex.isErrorEnabled || description.isErrorEnabled) return@setOnClickListener
                lifecycleScope.launch {
                    regexTemplateDataStore.edit {
                        it[stringPreferencesKey(regexText)] = regexDescription
                    }
                }
                dialog.dismiss()
            }
        }
    }
}