package top.webb_l.notificationfilter.offline.utils

import android.os.Environment
import java.io.BufferedWriter
import java.io.File
import java.io.FileNotFoundException

object FileUtils {
    /**
     * 检查外部存储是否可用于读写
     * @return Boolean
     */
    fun isExternalStorageWritable(): Boolean {
        return Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED
    }

    /**
     * 检查外部存储是否至少可用于读取
     * @return Boolean
     */
    private fun isExternalStorageReadable(): Boolean {
        return Environment.getExternalStorageState() in
                setOf(Environment.MEDIA_MOUNTED, Environment.MEDIA_MOUNTED_READ_ONLY)
    }

    fun saveData(pathName: String, fileName: String, content: String): String {
        var filePath = ""
        return try {
            File(pathName, fileName).apply {
                val bufferedWriter = BufferedWriter(writer())
                bufferedWriter.write(content)
                bufferedWriter.flush()
                bufferedWriter.close()
                filePath = absolutePath
            }
            filePath
        } catch (e: FileNotFoundException) {
            filePath
        }
    }

    fun saveData(pathName: File, fileName: String, content: String): String {
        var filePath = ""
        return try {
            File(pathName, fileName).apply {
                val bufferedWriter = BufferedWriter(writer())
                bufferedWriter.write(content)
                bufferedWriter.flush()
                bufferedWriter.close()
                filePath = absolutePath
            }
            filePath
        } catch (e: FileNotFoundException) {
            filePath
        }
    }

    /**
     * 保存文件到外部Document目录中。
     * @param fileName 文件名
     * @param content 保存内容
     * @return 保存成功的文件路径。
     */
    fun saveDocumentDirectory(fileName: String, content: String): String {
        var filePath = ""
        if (!isExternalStorageWritable()) return fileName
        try {
            File(
                Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                ), fileName
            ).apply {
                val bufferedWriter = BufferedWriter(writer())
                bufferedWriter.write(content)
                bufferedWriter.flush()
                bufferedWriter.close()
                filePath = absolutePath
            }
            return filePath
        } catch (e: FileNotFoundException) {
            return filePath
        }
    }
}