package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.text.TextUtils
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.lingala.zip4j.ZipFile
import top.webb_l.notificationfilter.offline.BuildConfig
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleVersion
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ActivityImportExportRulesBinding
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity
import top.webb_l.notificationfilter.offline.utils.FileUtils
import top.webb_l.notificationfilter.offline.utils.ImOrExportUtils
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.util.Date

class ImportExportRulesActivity : BaseActivity() {
    private val binding: ActivityImportExportRulesBinding by lazy {
        DataBindingUtil.setContentView(
            this,
            R.layout.activity_import_export_rules
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 标题栏返回按钮
        binding.topAppBar.setNavigationOnClickListener {
            finish()
        }
        val executionDialog = MaterialAlertDialogBuilder(this)
            .setView(layoutInflater.inflate(R.layout.tip_loading_page, null).apply {
                setPadding(128, 128, 128, 128)
                findViewById<TextView>(R.id.tip).text = getString(R.string.execution)
            })
            .setCancelable(false)
            .create()

        val type = intent.getBooleanExtra("type", false)
        val packageGroupId = intent.getLongExtra("packageGroupId", 0)
        val rUIds = intent.getStringArrayExtra("rUIds") ?: arrayOf()
        val rUid = intent.getStringExtra("rUid") ?: ""
        if (intent.getBooleanExtra("type", false)) {
            binding.topAppBar.title = getString(R.string.import_rules)
        } else {
            binding.topAppBar.title = getString(R.string.export_rules)
            Snackbar.make(
                binding.root,
                getString(R.string.export_rules_tips),
                Snackbar.LENGTH_LONG
            ).setTextColor(getColor(R.color.danger)).show()
        }
        // 剪切板导入和导出
        binding.clipboard.setOnClickListener {
            var view =
                layoutInflater.inflate(R.layout.alert_text_input_layout, null)
            val textField = view.findViewById<TextInputLayout>(R.id.textField)
            val materialAlertDialogBuilder = MaterialAlertDialogBuilder(this)
                .setView(view)
                .setCancelable(false)
                .setNegativeButton(
                    android.R.string.cancel
                ) { dialog, _ ->
                    dialog.cancel()
                    dialog.dismiss()
                    view = null
                }
            // 如果等于true就执行导入规则否则导出规则。
            if (type) {
                textField.hint = getString(R.string.rule)
                materialAlertDialogBuilder
                    .setTitle(getString(R.string.import_rules))
                    .setPositiveButton(android.R.string.ok) { dialog,  _ ->
                        executionDialog.show()
                        lifecycleScope.launch {
                            val ruleJson = textField.editText?.text.toString()
                            if (ruleJson.isNotEmpty()) {
                                val importCount = ImOrExportUtils.imports(ruleJson)
                                executionDialog.findViewById<ProgressBar>(R.id.progressBar)?.visibility =
                                    View.GONE
                                executionDialog.findViewById<TextView>(R.id.tip)?.text = getString(
                                    R.string.import_success_tip,
                                    importCount[0],
                                    importCount[1],
                                    importCount[2],
                                    importCount[3],
                                )
                                executionDialog.setCancelable(true)
                                dialog.cancel()
                                dialog.dismiss()
                            }
                        }
                    }
                    .show()
            } else {
                executionDialog.show()
                lifecycleScope.launch {
                    val exportRules = if (rUid.isNotEmpty())
                        ImOrExportUtils.export(rUid)
                    else
                        ImOrExportUtils.exports()
                    textField.editText?.setText(ImOrExportUtils.toJsonString(exportRules))
                    executionDialog.dismiss()
                    materialAlertDialogBuilder
                        .setTitle(getString(R.string.export_rules))
                        .setPositiveButton(android.R.string.ok) { dialog, _ ->
                            MyApplication.clipboardUtils.setContent(
                                "export",
                                ImOrExportUtils.toJsonString(exportRules)
                            )
                            dialog.cancel()
                            dialog.dismiss()
                        }
                        .show()
                    cancel()
                }
            }
            view = null
        }

        // 文件导入和导出
        binding.file.setOnClickListener {
            // 如果等于true就执行导入规则否则导出规则。
            if (type)
                registerForActivityResult.launch(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    this.type = "application/zip"
                })
            else {
                executionDialog.show()
                lifecycleScope.launch(Dispatchers.IO) {
                    val exportRuleFileName = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS
                    ).absolutePath + "/rule_${BuildConfig.VERSION_NAME} - $ruleVersion - ${Date().time}.zip"
                    val ruleFile = File(
                        FileUtils.saveData(
                            cacheDir,
                            "export_rule.json",
                            ImOrExportUtils.toJsonString(ImOrExportUtils.exports())
                        )
                    )
                    ZipFile(
                        exportRuleFileName
                    ).apply {
                        addFile(ruleFile)
                        val audioDirectory = File("${filesDir.path}/audio")
                        if (!audioDirectory.exists()) {
                            audioDirectory.mkdir()
                        }
                        addFolder(audioDirectory)
                    }
                    withContext(Dispatchers.Main) {
                        executionDialog.dismiss()
                        resultSaveTips(
                            exportRuleFileName,
                            getString(R.string.save_failed),
                            getString(R.string.save_rules_to)
                        )
                    }
                    ruleFile.delete()
                    cancel()
                }
            }
        }
    }

    /**
     * 输出保存状态提示。
     * @param text String
     * @param failed String
     * @param success String
     */
    private fun resultSaveTips(text: String, failed: String, success: String) {
        if (TextUtils.isEmpty(text)) {
            Snackbar.make(binding.root, failed, Snackbar.LENGTH_SHORT)
                .show()
        } else {
            Snackbar.make(
                binding.root,
                "$success$text",
                Snackbar.LENGTH_LONG
            )
                .setAction(android.R.string.copy)
                {
                    val clipboardManager =
                        getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                    clipboardManager.setPrimaryClip(ClipData.newPlainText("rule", text))
                }.show()
        }
    }

    /**
     * 获取文件内容。
     * @param file File
     * @return String
     */
    private fun getFileContent(file: File): String {
        val content = StringBuilder()
        val bufferedReader = BufferedReader(FileReader(file))
        bufferedReader.use {
            bufferedReader.forEachLine {
                content.append(it)
            }
        }
        bufferedReader.close()
        return content.toString()
    }

    override fun onDestroy() {
        lifecycleScope.cancel()
        super.onDestroy()
    }

    private val registerForActivityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            it.data ?: return@registerForActivityResult
            it.data?.data ?: return@registerForActivityResult
            val executionDialog = MaterialAlertDialogBuilder(this)
                .setView(layoutInflater.inflate(R.layout.tip_loading_page, null).apply {
                    setPadding(128, 128, 128, 128)
                    findViewById<TextView>(R.id.tip).text = getString(R.string.execution)
                })
                .setCancelable(false)
                .create()
            executionDialog.show()
            it.data?.data?.let { data ->
                val exportFile = File(cacheDir.path + "/export_rule.json")
                val saveUriContent = File(cacheDir.absolutePath + "/import_rule.zip")
                saveUriContent.writeBytes(
                    contentResolver.openInputStream(data)!!.readBytes()
                )
                lifecycleScope.launch {
                    try {
                        ZipFile(saveUriContent).apply {
                            extractFile("export_rule.json", cacheDir.path)
                            extractFile("audio/", filesDir.path)
                        }
                        val importCount = ImOrExportUtils.imports(getFileContent(exportFile))
                        executionDialog.findViewById<ProgressBar>(R.id.progressBar)?.visibility =
                            View.GONE
                        executionDialog.findViewById<TextView>(R.id.tip)?.text = getString(
                            R.string.import_success_tip,
                            importCount[0],
                            importCount[1],
                            importCount[2],
                            importCount[3],
                        )
                        executionDialog.setCancelable(true)
                    } catch (e: Exception) {
                        executionDialog.dismiss()
                        Snackbar.make(
                            binding.root,
                            getString(R.string.file_read_failed),
                            Snackbar.LENGTH_SHORT
                        ).show()
                    }
                }
                saveUriContent.delete()
            }
        }
}