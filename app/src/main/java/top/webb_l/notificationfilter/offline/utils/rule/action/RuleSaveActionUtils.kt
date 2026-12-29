package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.Context
import android.graphics.Bitmap
import android.os.Environment
import android.widget.Toast
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.withContext
import org.apache.commons.io.output.ByteArrayOutputStream
import org.apache.poi.ss.usermodel.ClientAnchor
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.util.IOUtils
import org.apache.poi.xssf.usermodel.XSSFClientAnchor
import org.apache.poi.xssf.usermodel.XSSFSheet
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleSaveData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleActionShareConfigViewModel
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream


class RuleSaveActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared
    private val mainScope = MainScope()

    suspend fun runAction(
        rUid: String,
        notificationId: Long,
        save: RuleSaveData?,
        output: RuleOutputData,
        notificationInfo: SimpleStatusBarNotification,
        packageName: String,
    ) {
        val config = save ?: RuleSaveData()
        val pathName = when (config.location) {
            1 -> context.getExternalFilesDir("action/save")?.absolutePath
            2 -> {
                val externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOCUMENTS
                )
                val file = File(externalStoragePublicDirectory.absolutePath + "/action/save")
                if (!file.exists())
                    file.mkdirs()
                file.absolutePath
            }
            else -> {
                val internalStorage = File(context.filesDir.absolutePath + "/action/save")
                if (!internalStorage.exists())
                    internalStorage.mkdirs()
                internalStorage.absolutePath
            }
        }

        val fileName = "$pathName/$rUid.xlsx"

        try {
            val file = File(fileName)

            val wb = if (file.exists()) {
                withContext(Dispatchers.IO) {
                    WorkbookFactory.create(FileInputStream(file))
                }
            } else {
                XSSFWorkbook()
            }

            val sheet = if (wb.sheetIterator().hasNext())
                wb.sheetIterator().next() as XSSFSheet
            else
                wb.createSheet()

            val cellStyle = wb.createCellStyle()
            cellStyle.wrapText = true

            val rowNum = if (sheet.lastRowNum < 0) 1 else sheet.lastRowNum + 1
            val firstRow = sheet.createRow(0)
            val row = sheet.createRow(rowNum)

            val configs = RuleActionShareConfigViewModel.jsonStringToList(config.config)
            configs.forEachIndexed { index, config ->
                val shareKey = config.shareKey.value.text
                val shareValue = config.shareValue.value.text
                firstRow.createCell(index).setCellValue(shareKey)
                if (shareValue.contains("\$appIcon")) {
                    val stream = ByteArrayOutputStream()
                    ApplicationUtils(context, packageName).getLogo().toBitmap()
                        .compress(Bitmap.CompressFormat.PNG, 100, stream)
                    insertImage(sheet, wb, stream.toByteArray(), rowNum, index)
                } else if (shareValue.contains("\$smallIcon")) {
                    val smallIcon =
                        notificationDataBaseDao.notificationDao.querySmallIconById(
                            notificationId
                        )
                    if (!smallIcon.isNullOrEmpty()) {
                        val inputStream =
                            FileInputStream(smallIcon)
                        insertImage(sheet, wb, IOUtils.toByteArray(inputStream), rowNum, index)
                    }
                } else if (shareValue.contains("\$largeIcon")) {
                    val largeIcon =
                        notificationDataBaseDao.notificationDao.queryLargeIconById(
                            notificationId
                        )
                    if (!largeIcon.isNullOrEmpty()) {
                        val inputStream =
                            FileInputStream(largeIcon)
                        insertImage(sheet, wb, IOUtils.toByteArray(inputStream), rowNum, index)
                    }
                } else if (shareValue.contains("\$picture")) {
                    val picture =
                        notificationDataBaseDao.notificationDao.queryPictureById(notificationId)
                    if (!picture.isNullOrEmpty()) {
                        val inputStream =
                            FileInputStream(picture)
                        insertImage(sheet, wb, IOUtils.toByteArray(inputStream), rowNum, index)
                    }
                } else {
                    val col = row.createCell(index)
                    col.cellStyle = cellStyle
                    col.setCellValue(
                        OutputMatchNotification.outputTexts(
                            notificationInfo,
                            output,
                            shareValue,
                            packageName
                        ).replace("\$index", (rowNum + 1).toString())
                    )
                }
            }
            // 保存数据
            withContext(Dispatchers.IO) {
                FileOutputStream(fileName).use { fileOut ->
                    wb.write(
                        fileOut
                    )
                }
            }
            wb.close()
        } catch (e: Exception) {
            saveErrorMessage(rUid, notificationId, RuleErrorTypeData.DANGER, e.toString())
        }

    }

    suspend fun testAction(
        save: RuleSaveData,
    ) {
        val pathName = when (save.location) {
            1 -> context.getExternalFilesDir("action/save")?.absolutePath
            2 -> {
                val externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOCUMENTS
                )
                val file = File(externalStoragePublicDirectory.absolutePath + "/action/save")
                if (!file.exists())
                    file.mkdirs()
                file.absolutePath
            }

            else -> {
                val internalStorage = File(context.filesDir.absolutePath + "/action/save")
                if (!internalStorage.exists())
                    internalStorage.mkdirs()
                internalStorage.absolutePath
            }
        }

        val fileName = "$pathName/test.xlsx"

        try {
            val file = File(fileName)

            val wb = if (file.exists()) {
                withContext(Dispatchers.IO) {
                    WorkbookFactory.create(FileInputStream(file))
                }
            } else {
                XSSFWorkbook()
            }

            val sheet = if (wb.sheetIterator().hasNext())
                wb.sheetIterator().next() as XSSFSheet
            else
                wb.createSheet()

            val cellStyle = wb.createCellStyle()
            cellStyle.wrapText = true

            val rowNum = if (sheet.lastRowNum < 0) 1 else sheet.lastRowNum + 1
            val firstRow = sheet.createRow(0)
            val row = sheet.createRow(rowNum)

            val configs = RuleActionShareConfigViewModel.jsonStringToList(save.config)
            configs.forEachIndexed { index, config ->
                val shareKey = config.shareKey.value.text
                val shareValue = config.shareValue.value.text
                firstRow.createCell(index).setCellValue(shareKey)
                val col = row.createCell(index)
                col.cellStyle = cellStyle
                col.setCellValue(
                    shareValue.replace("\$index", (rowNum + 1).toString())
                )
            }
            // 保存数据
            withContext(Dispatchers.IO) {
                FileOutputStream(fileName).use { fileOut ->
                    wb.write(
                        fileOut
                    )
                }
            }
            wb.close()
        } catch (e: Exception) {
            Toast.makeText(context, e.toString(), Toast.LENGTH_SHORT).show()
        }

    }

    private fun insertImage(
        sheet: Sheet,
        workbook: Workbook,
        picture: ByteArray,
        rowNum: Int,
        cellNum: Int
    ) {
        val drawing = sheet.createDrawingPatriarch()
        val anchor = XSSFClientAnchor()
        anchor.row1 = rowNum
        anchor.setCol1(cellNum)
        anchor.row2 = rowNum + 1
        anchor.setCol2(cellNum + 1)
        anchor.anchorType = ClientAnchor.AnchorType.MOVE_AND_RESIZE
        drawing.createPicture(
            anchor,
            workbook.addPicture(picture, Workbook.PICTURE_TYPE_PNG)
        )
    }
}
