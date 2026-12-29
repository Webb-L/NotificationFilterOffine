package top.webb_l.notificationfilter.offline.extensions

import java.io.File

/**
 * 遍历目录统计出该目录大小
 * @return Long
 */
fun File.totalSizeByTraverseDirectory(): Long {
    var size = 0L
    if (this.isDirectory) {
        for (listFile in this.listFiles()!!) {
            size += listFile.totalSizeByTraverseDirectory()
        }
    } else {
        size += this.length()
    }
    return size
}

/**
 * 遍历删除文件
 */
fun File.deleteByTraverseDirectory() {
    if (!this.exists() || !this.isDirectory) return
    for (file in this.listFiles()!!) {
        if (file.isFile) file.delete()
        else if (file.isDirectory) file.deleteByTraverseDirectory()
    }
    this.delete()
}
