package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.os.Bundle
import android.text.TextUtils
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.blacksquircle.ui.editorkit.model.FindParams
import com.blacksquircle.ui.editorkit.plugin.autoindent.autoIndentation
import com.blacksquircle.ui.editorkit.plugin.base.PluginSupplier
import com.blacksquircle.ui.editorkit.plugin.delimiters.highlightDelimiters
import com.blacksquircle.ui.editorkit.plugin.textscroller.textScroller
import com.blacksquircle.ui.language.json.JsonLanguage
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleInfoData
import top.webb_l.notificationfilter.offline.databinding.ActivityRuleEditorBinding
import top.webb_l.notificationfilter.offline.repository.local.RuleRepository
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity

class RuleEditorActivity : BaseActivity() {
    private val binding by lazy {
        DataBindingUtil.setContentView<ActivityRuleEditorBinding>(
            this,
            R.layout.activity_rule_editor
        )
    }

    init {
        super.isShowPageClose = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val rUid = intent.getStringExtra("rUid") ?: ""
        super.onCreate(savedInstanceState)
        binding.editor.apply {
            language = JsonLanguage()
            val pluginSupplier = PluginSupplier.create {
//                pinchZoom { // 缩放手势是否启用
//                    minTextSize = 8f
//                    maxTextSize = 25f
//                }
                highlightDelimiters() // 突出显示光标旁边的开/关括号
                autoIndentation {
                    autoIndentLines = true // 是否启用自动缩进
                    autoCloseBrackets = true // 自动关闭左括号/括号/大括号
                    autoCloseQuotes = true // 键入时自动关闭单/双引号
                }
                textScroller {
                    scroller = binding.scroller
                }
            }
            plugins(pluginSupplier)
//            addTextChangedListener {
//                Log.e("TAG", "onCreate: $it")
//            }

            if (rUid.isNotEmpty()) {
                lifecycleScope.launch {
                    val rule = ruleDataBaseDao.ruleDao.queryRuleByRUid(
                        rUid
                    )
                    if (!(rule.uuid == MyApplication.uuid || !TextUtils.isEmpty(rule.uuid) || rule.price == 0.toShort())) {
                        cancel()
                        finish()
                    }
                    val gson = GsonBuilder().setPrettyPrinting().create()
                    val ruleInfoJson = gson.toJson(
                        rule.toRuleInfoData()
                    )
                    setTextContent(ruleInfoJson)
                }
            }
        }

        binding.toolbar.apply {
            setNavigationOnClickListener { super.showPageClosingDialog() }
            setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.undo -> if (binding.editor.canUndo()) binding.editor.undo()
                    R.id.redo -> if (binding.editor.canRedo()) binding.editor.redo()
                    R.id.save -> {
                        val ruleJson = binding.editor.text.trim().toString()
                        if (ruleJson.isNotEmpty()) {
                            lifecycleScope.launch {
                                try {
                                    RuleRepository.updateRule(
                                        Gson().fromJson(
                                            ruleJson,
                                            RuleInfoData::class.java
                                        )
                                    )
                                    Snackbar.make(
                                        binding.root,
                                        getString(R.string.save_success),
                                        Snackbar.LENGTH_SHORT
                                    ).show()
                                    super.isShowPageClose = false
                                } catch (e: Exception) {
                                    Snackbar.make(
                                        binding.root,
                                        e.message.toString(),
                                        Snackbar.LENGTH_LONG
                                    ).show()
                                }
                                cancel()
                            }
                        }
                    }
                    R.id.search -> {
                        val params = FindParams(
                            query = "a",
                            regex = false,
                            matchCase = true,
                            wordsOnly = true
                        )

                        binding.editor.find(params)
                    }
                    R.id.replace -> {}
                }
                true
            }
        }
    }
}