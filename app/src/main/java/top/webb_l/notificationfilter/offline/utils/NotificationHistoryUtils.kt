package top.webb_l.notificationfilter.offline.utils

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.core.graphics.drawable.toBitmap
import java.io.IOException
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationHistoryUtils
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.math.BigInteger
import java.nio.charset.Charset
import java.security.MessageDigest

class NotificationHistoryUtils(private val context: Context) {
    private val notificationRoot: File by lazy {
        File("${context.dataDir.absolutePath}/notification")
    }

    init {
        /**
         * 检查目录是否存在。
         */
        if (!notificationRoot.exists()) {
            notificationRoot.mkdir()
        }
    }

    /**
     * 判断文件夹是否存在，如果不存在就创建。
     * @param filePath File
     * @return File
     */
    private fun isExist(filePath: File): File {
        if (!filePath.exists()) {
            filePath.mkdirs()
        }
        return filePath
    }

    /**
     * 删除文件。
     * @param filePath String
     * @return Boolean
     */
    fun delete(filePath: String): Boolean {
        val file = File("${notificationRoot.absolutePath}/$filePath")
        return try {
            file.delete()
        } catch (e: IOException) {
            false
        }
    }

    /**
     * 读取文件内容。如果文件不存在或者读取失败就返回空字符串。
     * @param filePath String
     * @return String
     */
    fun read(filePath: String): String {
        val file = File("${notificationRoot.absolutePath}/$filePath")
        file.exists()
        return try {
            val fileInputStream = FileInputStream(file)
            val content = String(fileInputStream.readBytes())
            fileInputStream.close()
            if (file.exists()) content else ""
        } catch (e: IOException) {
            ""
        }
    }

    /**
     * 保持文件。
     * @param packageName String
     * @param content String
     * @return String
     */
    fun save(packageName: String, content: String): String {
        val current = System.currentTimeMillis()
        val path = isExist(File("${notificationRoot.absolutePath}/full/$packageName"))
        path.listFiles()?.let {
            val files = it.filter { file -> file.extension.contains("json") }
            if (files.size >= 30) files[0].delete()
        }
        val file = File("${path.absolutePath}/${current}.json")
        return try {
            val fileOutputStream = FileOutputStream(file)
            fileOutputStream.write(content.toByteArray(Charset.defaultCharset()))
            fileOutputStream.close()
            if (file.exists()) "$packageName/${current}.json" else ""
        } catch (e: IOException) {
            ""
        }
    }

    fun savePath(pathName: String, fileName: String): String {
        val path = isExist(File("${notificationRoot.absolutePath}/$pathName"))
        return "${path.absolutePath}/$fileName"
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    fun saveImage(
        packageName: String,
        pathName: String,
        resId: Int,
    ): String {
        if (resId == -1) return ""
        var savePath = ""
        context.packageManager.getResourcesForApplication(packageName)
            .getDrawable(resId, context.theme)?.apply {
                val byteArrayOutputStream = ByteArrayOutputStream()
                this.toBitmap()
                    .compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
                savePath =
                    notificationHistoryUtils.savePath(
                        pathName,
                        "${printHexBinary(byteArrayOutputStream.toByteArray())}.png"
                    )
                File(savePath).writeBytes(byteArrayOutputStream.toByteArray())
            }
        return savePath
    }

    fun saveImage(pathName: String, drawable: Drawable?): String {
        var savePath = ""
        drawable?.apply {
            val byteArrayOutputStream = ByteArrayOutputStream()
            this.toBitmap()
                .compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
            savePath =
                notificationHistoryUtils.savePath(
                    pathName,
                    "${printHexBinary(byteArrayOutputStream.toByteArray())}.png"
                )
            File(savePath).writeBytes(byteArrayOutputStream.toByteArray())
        }
        return savePath
    }

    /**
     * 计算图片SHA-256。
     * @param data ByteArray
     * @return String
     */
    private fun printHexBinary(data: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        return BigInteger(1, md.digest(data)).toString(16).padStart(32, '0')
    }

    fun saveImage(pathName: String, bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val savePath =
            notificationHistoryUtils.savePath(
                pathName,
                "${printHexBinary(byteArrayOutputStream.toByteArray())}.png"
            )
        File(savePath).writeBytes(byteArrayOutputStream.toByteArray())
        return savePath
    }
}